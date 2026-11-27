package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.artifact.Artifact;
import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.storage.ser.dao.SerEntityFactory;
import at.jku.isse.ecco.tree.Node;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlv2._ast.ASTSysMLModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SysMLRelationResolverTest {
    @BeforeAll
    static void initialize() {
        SysMLv2Mill.init();
    }

    @Test
    void resolvesTypingAndImplicitSatisfactionInSecondPass() throws Exception {
        String source = """
                package VehicleModel {
                    requirement def SafetyRequirement;
                    part def Engine;
                    part def Sensor;
                    part def Gateway;
                    port def DataPort;
                    part def Vehicle {
                        part engine : Engine;
                        satisfy SafetyRequirement;
                    }
                    part sensor : Sensor;
                    part gateway : Gateway;
                    port dataOut : DataPort;
                    port dataIn : DataPort;
                    connection sensorToGateway connect sensor.dataOut to gateway.dataIn;
                    flow of Measurement from sensor.dataOut to gateway.dataIn;
                }
                """;

        Optional<ASTSysMLModel> model = SysMLv2Mill.parser().parse(new StringReader(source));
        assertTrue(model.isPresent(), "SysML source should parse");

        EntityFactory entityFactory = new SerEntityFactory();
        Node.Op root = entityFactory.createNode();
        new SysMLReader(entityFactory).generateEccoTree(model.orElseThrow(), root);

        Artifact.Op<?> engineUsage = findArtifact(root, "part engine").orElseThrow();
        Artifact.Op<?> engineDefinition = findArtifact(root, "part def Engine").orElseThrow();
        Artifact.Op<?> vehicleDefinition = findArtifact(root, "part def Vehicle").orElseThrow();
        Artifact.Op<?> requirementDefinition = findArtifact(root, "SafetyRequirement").orElseThrow();
        Artifact.Op<?> dataOut = findArtifact(root, "port dataOut").orElseThrow();
        Artifact.Op<?> dataIn = findArtifact(root, "port dataIn").orElseThrow();

        assertHasReference(engineUsage, engineDefinition, "sysml:typing");
        assertHasReference(vehicleDefinition, requirementDefinition, "sysml:satisfy");
        assertHasReference(dataOut, dataIn, "sysml:connection");
        assertHasReference(dataOut, dataIn, "sysml:flow");
    }

    @Test
    void parsesInvariantExpression() throws Exception {
        String source = """
                package SensorSystem {
                    constraint def ValidMeasurement {
                        value >= 0.0
                    }
                }
                """;

        Optional<ASTSysMLModel> model = SysMLv2Mill.parser().parse(new StringReader(source));
        assertTrue(model.isPresent(), "SysML invariant should parse");
    }

    @Test
    void visitsUnnamedFlowPayloadWithoutReadingItsEmptyName() throws Exception {
        String source = """
                package SensorSystem {
                    item def Measurement;
                    port def DataPort;
                    part def SensorNode {
                        port dataOut : DataPort;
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
        assertTrue(model.isPresent(), "SysML source should parse");

        EntityFactory entityFactory = new SerEntityFactory();
        Node.Op root = entityFactory.createNode();
        new SysMLReader(entityFactory).generateEccoTree(model.orElseThrow(), root);

        assertTrue(findArtifact(root, "flow usage").isPresent(),
                "unnamed flow usage should produce an artifact");
        assertTrue(findArtifact(root, "flow payload").isPresent(),
                "unnamed flow payload should produce an artifact");
    }

    private static Optional<Artifact.Op<?>> findArtifact(Node node, String name) {
        if (node.getArtifact() instanceof Artifact.Op<?> artifact
                && artifact.getData() instanceof ASTNodeArtifactData data
                && data.name().trim().equals(name)) {
            return Optional.of(artifact);
        }
        for (Node child : node.getChildren()) {
            Optional<Artifact.Op<?>> found = findArtifact(child, name);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static void assertHasReference(Artifact.Op<?> source, Artifact.Op<?> target, String type) {
        assertTrue(source.getUses().stream()
                .anyMatch(reference -> reference.getTarget() == target && reference.getType().equals(type)),
                () -> source + " should reference " + target + " as " + type);
    }
}
