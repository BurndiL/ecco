package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.storage.ser.dao.SerEntityFactory;
import at.jku.isse.ecco.tree.Node;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlv2._ast.ASTSysMLModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SysMLFileWriterTest {
    @BeforeAll
    static void initialize() {
        SysMLv2Mill.init();
    }

    @Test
    void preservesConnectionAndFlowSyntaxWhenReconstructingSysML(@TempDir Path tempDir) throws Exception {
        String source = """
                package SensorSystem {
                    item def Measurement {
                        attribute value : ScalarValues::Real;
                    }
                    port def DataPort;
                    requirement def ReliableSampling;
                    constraint def ValidMeasurement {
                        value >= 0.0
                    }
                    state def SensorLifecycle {
                        state idle;
                        state sampling;
                        transition idleToSampling first idle then sampling;
                    }
                    action def SampleSensor {
                        out item result : Measurement;
                    }
                    part def SensorNode {
                        attribute sampleRate : ScalarValues::Real;
                        item latestMeasurement : Measurement;
                        port dataOut : DataPort;
                        action sample : SampleSensor;
                        satisfy ReliableSampling;
                        state lifecycle : SensorLifecycle;
                    }
                    part def Gateway {
                        port dataIn : DataPort;
                    }
                    part sensor : SensorNode;
                    part gateway : Gateway;
                    connection sensorToGateway connect sensor.dataOut to gateway.dataIn;
                    flow of Measurement from sensor.dataOut to gateway.dataIn;
                }
                """;

        Optional<ASTSysMLModel> model = SysMLv2Mill.parser().parse(new StringReader(source));
        assertTrue(model.isPresent(), "SysML source should parse before reconstruction");

        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);
        EntityFactory entityFactory = new SerEntityFactory();
        Set<Node.Op> nodes = new SysMLReader(entityFactory)
                .read(tempDir, new Path[]{Path.of("model.sysml")});
        Node root = nodes.iterator().next();

        String reconstructed = SysMLFileWriter.getSysML(root);
        assertTrue(reconstructed.contains("connection sensorToGateway"), reconstructed);
        assertTrue(reconstructed.contains("sensor.dataOut to gateway.dataIn"), reconstructed);
        assertTrue(reconstructed.contains("flow of Measurement"), reconstructed);
        Optional<ASTSysMLModel> reconstructedModel =
                SysMLv2Mill.parser().parse(new StringReader(reconstructed));
        assertTrue(reconstructedModel.isPresent(),
                () -> "Reconstructed SysML should parse again:\n" + reconstructed);
    }

    @Test
    void reconstructsV2ExampleAsParsableSysML(@TempDir Path tempDir) throws Exception {
        String source = """
                package SensorSystem {
                    item def Measurement {
                        attribute value : ScalarValues::Real;
                    }
                    part def SensorNode {
                        attribute sampleRate : ScalarValues::Real;
                        item latestMeasurement : Measurement;
                    }
                    part sensor : SensorNode;
                }
                """;
        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);
        EntityFactory entityFactory = new SerEntityFactory();
        Set<Node.Op> nodes = new SysMLReader(entityFactory)
                .read(tempDir, new Path[]{Path.of("model.sysml")});

        String reconstructed = SysMLFileWriter.getSysML(nodes.iterator().next());
        assertTrue(reconstructed.contains("item def Measurement {"), reconstructed);
        assertTrue(reconstructed.contains("item latestMeasurement:Measurement;"), reconstructed);
        assertFalse(reconstructed.contains("Measurement()"), reconstructed);
        Optional<ASTSysMLModel> reconstructedModel =
                SysMLv2Mill.parser().parse(new StringReader(reconstructed));
        assertTrue(reconstructedModel.isPresent(),
                () -> "Reconstructed V2 SysML should parse again:\n" + reconstructed);
    }
}
