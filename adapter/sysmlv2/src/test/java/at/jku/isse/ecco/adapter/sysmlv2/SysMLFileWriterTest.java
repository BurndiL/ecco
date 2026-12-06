package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.adapter.ArtifactExporter;
import at.jku.isse.ecco.adapter.ExportListener;
import at.jku.isse.ecco.storage.ser.dao.SerEntityFactory;
import at.jku.isse.ecco.tree.Node;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlv2._ast.ASTSysMLModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SysMLFileWriterTest {
    @BeforeAll
    static void initialize() {
        SysMLv2Mill.init();
    }

    @TestFactory
    Stream<DynamicTest> reconstructsEachSysMLComponentIndividually(@TempDir Path tempDir) {
        List<SysMLComponent> components = List.of(
                new SysMLComponent("package",
                        "package 'Package examples' { part def ComponentPart; }", "package 'Package examples'"),
                new SysMLComponent("public import", "public import VehicleParts;", "public import"),
                new SysMLComponent("private import", "private import SI::*;", "private import"),
                new SysMLComponent("alias", "alias MV for ISQ::MassValue;", "alias MV for ISQ::MassValue"),
                new SysMLComponent("part definition", "part def Engine;", "part def Engine"),
                new SysMLComponent("part definition with attributes",
                        "part def Vehicle { attribute mass : MassValue; attribute wheels : Integer; }",
                        "attribute wheels:Integer"),
                new SysMLComponent("part definition specialization",
                        "part def SportsCar :> Vehicle { :>> wheels = 4; }", "part def SportsCar:>Vehicle"),
                new SysMLComponent("part usage with specialization",
                        "part vehicle : Vehicle { :>> mass = 1500 [kg]; part engine : Engine; }",
                        "part engine:Engine"),
                new SysMLComponent("item definition and specialized attribute",
                        "item def Fuel { attribute fuelMass :> ISQ::mass; }", "attribute fuelMass:>ISQ.mass"),
                new SysMLComponent("connection definition",
                        "connection def DeviceConn { end part hub : Hub; end part device : Device; attribute bandwidth : Real; }",
                        "connection def DeviceConn"),
                new SysMLComponent("connection usage",
                        "item mainSwitch : MainSwitch; item sensorFeed : SensorFeed; "
                                + "connection conn : DeviceConn { end part hub ::> mainSwitch; end part device ::> sensorFeed; }",
                        "connection conn:DeviceConn"),
                new SysMLComponent("port definition with directed usages",
                        "port def FuelingPort { attribute flowRate : Real; out fuelOut : Fuel; in fuelIn : Fuel; }",
                        "port def FuelingPort"),
                new SysMLComponent("port usage", "port fuelTankPort : FuelingPort;", "port fuelTankPort"),
                new SysMLComponent("action definition with input and output",
                        "action def StartEngine { in ignitionSignal : Boolean; out status : EngineStatus; }",
                        "action def StartEngine"),
                new SysMLComponent("composite action and succession",
                        "action def Drive { action accelerate : Accelerate; first start then accelerate; }",
                        "then accelerate"),
                new SysMLComponent("action usage", "action driveVehicle : Drive;", "action driveVehicle"),
                new SysMLComponent("inline action with perform usage",
                        "action pressGas { perform driveVehicle; }", "perform action driveVehicle"),
                new SysMLComponent("state definition with state usages",
                        "state def EngineStates { state Off; state Running; }", "state Running"),
                new SysMLComponent("constraint definition with parameter and expression",
                        "constraint def IsFull { in tank : FuelTank; tank.fuelLevel == tank.maxFuelLevel }",
                        "tank.fuelLevel==tank.maxFuelLevel"),
                new SysMLComponent("constraint usage with parameter binding",
                        "part def VehicleWithConstraint { part fuelTank : FuelTank; "
                                + "constraint tankIsFull : IsFull { in tank = fuelTank; } }",
                        "constraint tankIsFull:IsFull"),
                new SysMLComponent("requirement definition with subject, attributes, and constraint",
                        "requirement def MassRequirement { subject vehicle : Vehicle; "
                                + "attribute massActual : ISQ::MassValue; attribute massLimit : ISQ::MassValue; "
                                + "require constraint { massActual <= massLimit } }",
                        "requirement def MassRequirement"),
                new SysMLComponent("requirement usage with redefined attributes",
                        "requirement <R1> vehicleMass : MassRequirement { "
                                + "attribute :>> massActual = vehicle.mass; attribute :>> massLimit = 1800 [kg]; }",
                        "vehicleMass:MassRequirement"),
                new SysMLComponent("requirement satisfaction", "satisfy R1 by vehicle;", "satisfy R1 by vehicle")
        );

        return IntStream.range(0, components.size())
                .mapToObj(index -> {
                    SysMLComponent component = components.get(index);
                    return DynamicTest.dynamicTest("reconstructs " + component.name(), () -> {
                        String source = "package ComponentTest {\n    " + component.source() + "\n}\n";
                        Optional<ASTSysMLModel> sourceModel =
                                SysMLv2Mill.parser().parse(new StringReader(source));
                        assertTrue(sourceModel.isPresent(),
                                () -> "SysML source for " + component.name() + " should parse:\n" + source);
                        Path modelFile = tempDir.resolve("component-" + index + ".sysml");
                        Files.writeString(modelFile, source);
                        Set<Node.Op> nodes = new SysMLReader(new SerEntityFactory())
                                .read(tempDir, new Path[]{modelFile.getFileName()});

                        String reconstructed = SysMLFileWriter.getSysML(nodes.iterator().next());
                        assertTrue(reconstructed.contains(component.expectedText()), reconstructed);
                        if (component.name().equals("composite action and succession")) {
                            assertTrue(reconstructed.contains("first start")
                                    && reconstructed.contains("then accelerate;"), reconstructed);
                            Optional<ASTSysMLModel> reconstructedModel =
                                    SysMLv2Mill.parser().parse(new StringReader(reconstructed));
                            assertTrue(reconstructedModel.isPresent(),
                                    () -> "Reconstructed SysML should parse again:\n" + reconstructed);
                        }
                    });
                });
    }

    @Test
    void preservesQualifiedNamesWhenReconstructingPayloads(@TempDir Path tempDir) throws Exception {
        String source = """
                package ObservatoryMission {
                    public import ScalarValues::*;
                    alias AngleValue for ScalarValues::Real;
                    item def Telemetry {
                        attribute timestamp : ScalarValues::String;
                        attribute confidence : ScalarValues::Real;
                    }
                }
                """;
        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);
        Set<Node.Op> nodes = new SysMLReader(new SerEntityFactory())
                .read(tempDir, new Path[]{modelFile.getFileName()});

        String reconstructed = SysMLFileWriter.getSysML(nodes.iterator().next());
        assertTrue(reconstructed.contains("public import ScalarValues::*;"), reconstructed);
        assertTrue(reconstructed.contains("alias AngleValue for ScalarValues::Real;"), reconstructed);
        assertTrue(reconstructed.contains("attribute timestamp:ScalarValues::String"), reconstructed);
        assertTrue(reconstructed.contains("attribute confidence:ScalarValues::Real"), reconstructed);

        Optional<ASTSysMLModel> reconstructedModel =
                SysMLv2Mill.parser().parse(new StringReader(reconstructed));
        assertTrue(reconstructedModel.isPresent(),
                () -> "Reconstructed payload model should parse again:\n" + reconstructed);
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
    }

    @Test
    void readsRepeatedEquivalentPartsInOneBody(@TempDir Path tempDir) throws Exception {
        String source = """
                part def Sensor {
                    part engine;
                    part engine;
                }
                """;
        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);

        Node root = new SysMLReader(new SerEntityFactory())
                .read(tempDir, new Path[]{Path.of("model.sysml")}).iterator().next();

        Node sensorNode = root.getChildren().iterator().next();
        assertTrue(sensorNode.getArtifact().isOrdered());
        assertEquals(2, sensorNode.getChildren().size());
        assertEquals(sensorNode.getChildren().get(0).getArtifact().getData(),
                sensorNode.getChildren().get(1).getArtifact().getData());
    }

    @Test
    void matchesConnectionEndPartsBetweenDefinitionAndUsage(@TempDir Path tempDir) throws Exception {
        String source = """
                package Model {
                    part def Platform;
                    connection def Link {
                        end part sender : Platform;
                    }
                    part spacecraft : Platform;
                    connection downlink : Link {
                        end part sender ::> spacecraft;
                    }
                }
                """;
        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);
        Node root = new SysMLReader(new SerEntityFactory())
                .read(tempDir, new Path[]{Path.of("model.sysml")}).iterator().next();
        List<ASTNodeArtifactData> senderParts = new java.util.ArrayList<>();
        collectNamedAstData(root, "part sender", senderParts);

        assertEquals(2, senderParts.size());
        assertTrue(senderParts.get(0).treePath().contains("package Model"));
        assertTrue(senderParts.get(0).treePath().contains("connection def Link"));
        assertEquals(senderParts.get(0), senderParts.get(1),
                () -> senderParts.get(0).treePath() + " != " + senderParts.get(1).treePath());
        assertEquals(senderParts.get(0).hashCode(), senderParts.get(1).hashCode());
    }

    private static void collectNamedAstData(Node node, String name, List<ASTNodeArtifactData> found) {
        if (node.getArtifact() != null
                && node.getArtifact().getData() instanceof ASTNodeArtifactData astData
                && name.equals(astData.name())) {
            found.add(astData);
        }
        for (Node child : node.getChildren()) {
            collectNamedAstData(child, name, found);
        }
    }

    @Test
    void reconstructsV2Example(@TempDir Path tempDir) throws Exception {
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
        assertTrue(reconstructed.contains("item latestMeasurement:Measurement"), reconstructed);
        assertTrue(reconstructed.contains("attribute sampleRate:ScalarValues::Real"), reconstructed);
        assertFalse(reconstructed.contains("Measurement()"), reconstructed);
    }

    @Test
    void writesAndExportsSysMLFiles(@TempDir Path tempDir) throws Exception {
        String source = "package SensorSystem { part def SensorNode; }";
        Path modelFile = tempDir.resolve("model.sysml");
        Files.writeString(modelFile, source);
        Set<Node> nodes = new HashSet<>(new SysMLReader(new SerEntityFactory())
                .read(tempDir, new Path[]{modelFile.getFileName()}));

        assertEquals(SysMLPlugin.class.getName(), new SysMLFileWriter().getPluginId());
        Path writeBase = Files.createDirectory(tempDir.resolve("write"));
        Path[] written = new SysMLFileWriter().write(writeBase, nodes);
        assertArrayEquals(new Path[]{writeBase.resolve("model.sysml")}, written);
        assertTrue(Files.readString(written[0]).contains("package SensorSystem"));

        assertEquals(SysMLPlugin.class.getName(), new SysMLExporter().getPluginId());
        Path exportBase = Files.createDirectory(tempDir.resolve("export"));
        SysMLExporter exporter = new SysMLExporter();
        List<Path> exportedEvents = new java.util.ArrayList<>();
        exporter.addListener(new ExportListener() {
            @Override
            public void fileExportEvent(Path path, ArtifactExporter ignored) {
                exportedEvents.add(path);
            }
        });
        Path[] exported = exporter.export(exportBase, nodes);
        assertArrayEquals(new Path[]{exportBase.resolve("model.sysml")}, exported);
        assertEquals(List.of(exported[0]), exportedEvents);
        assertTrue(Files.readString(exported[0]).contains("package SensorSystem"));
    }

    private record SysMLComponent(String name, String source, String expectedText) {
    }
}
