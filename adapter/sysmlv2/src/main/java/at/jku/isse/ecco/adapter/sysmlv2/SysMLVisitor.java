package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.artifact.Artifact;
import at.jku.isse.ecco.artifact.ArtifactData;
import at.jku.isse.ecco.dao.EntityFactory;
import at.jku.isse.ecco.tree.Node;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlconstraints._ast.*;
import de.monticore.lang.sysmlconstraints._symboltable.*;
import de.monticore.lang.sysmlconstraints._visitor.SysMLConstraintsVisitor2;
import de.monticore.lang.sysmlparts._ast.*;
import de.monticore.lang.sysmlparts._symboltable.*;
import de.monticore.lang.sysmlparts._visitor.SysMLPartsVisitor2;
import de.monticore.symboltable.IScope;
import de.monticore.symboltable.IScopeSpanningSymbol;
import de.monticore.symboltable.ISymbol;

import static at.jku.isse.ecco.adapter.sysmlv2.ASTSerializer.serialize;

/**
 * This Visitor traverses the AST provided by the SysMLv2 Parser.
 * It's Depth First.
 **/
public class SysMLVisitor implements SysMLPartsVisitor2, SysMLConstraintsVisitor2 {

    private Node.Op curNode;
    private final EntityFactory entityFactory;

    public SysMLVisitor(Node.Op head, EntityFactory entityFactory) {
        this.curNode = head;
        this.entityFactory = entityFactory;
    }

    private void enterScope(final Artifact.Op<ArtifactData> artifact) {
        Node.Op childNode = entityFactory.createNode(artifact);
        curNode.addChild(childNode);
        curNode = childNode;
    }

    private void leaveScope() {
        curNode = curNode.getParent();
    }

    //region Parts
    @Override
    public void visit(ASTPartDef node) {
        // Detects: "part def Car;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("part def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTPartDef node) {
        curNode = curNode.getParent();
    }

    @Override
    public void visit(ASTPartUsage node) {
        // Detects: "part myCar : Car;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("part " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTPartUsage node) {
        curNode = curNode.getParent();
    }
    //endregion

    //region Packages
    @Override
    public void visit(ASTSysMLPackage node) {
        // Detects: "package VehicleModel"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("package " + node.getName(), serialize(node)));
        
        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLPackage node) {
        curNode = curNode.getParent();
    }
    //endregion

    //region Attributes
    @Override
    public void visit(ASTAttributeDef node) {
        // Detects: "attribute def Point3D"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("attribute def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAttributeDef node) {
        curNode = curNode.getParent();
    }

    @Override
    public void visit(ASTAttributeUsage node) {
        // Detects: "attribute batteryCapacity : ScalarValues::Real;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("attribute " + node.getName(), serialize(node)));
        
        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAttributeUsage node) {
        curNode = curNode.getParent();
    }
    //endregion

    //region Constraints

    @Override
    public void visit(ASTConstraintDef node) {
        // Detects: "constraint def ValidMeasurement { inv valueIsNonNegative { value >= 0.0 } }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("constraint def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConstraintDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTConstraintUsage node) {
        // Detects: "constraint validMeasurement : ValidMeasurement;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("constraint " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConstraintUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTConstraintReference node) {
        // Detects: a constraint reference such as "ValidMeasurement"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("constraint reference " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConstraintReference node) {
        leaveScope();
    }

    @Override
    public void visit(ASTSysMLConstraintsNode node) {
        // Detects: a constraint expression such as "value >= 0.0"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("constraint expression " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLConstraintsNode node) {
        leaveScope();
    }

    //endregion

    //region Requirements

    @Override
    public void visit(ASTRequirementDef node) {
        // Detects: "requirement def ReliableSampling { doc /* The sensor shall sample. */ }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("requirement def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementUsage node) {
        // Detects: "requirement samplingRequirement : ReliableSampling;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("requirement " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementSubject node) {
        // Detects: "subject sensor : SensorNode;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("subject " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementSubject node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementActor node) {
        // Detects: "actor operator : Person;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("actor " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementActor node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementStakeholder node) {
        // Detects: "stakeholder customer : Person;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("stakeholder " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementStakeholder node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementSatisfaction node) {
        // Detects: "satisfy ReliableSampling by sensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("satisfy " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementSatisfaction node) {
        leaveScope();
    }

    @Override
    public void visit(ASTRequirementVerification node) {
        // Detects: "verify ReliableSampling by samplingTest;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("verify " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRequirementVerification node) {
        leaveScope();
    }

    //endregion

    //region Concern

    @Override
    public void visit(ASTConcernDef node) {
        // Detects: "concern def SafetyConcern { doc /* Safety concern. */ }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("concern def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConcernDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTConcernUsage node) {
        // Detects: "concern safety : SafetyConcern;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("concern " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConcernUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTConcernReference node) {
        // Detects: a concern reference such as "SafetyConcern"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("concern reference " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConcernReference node) {
        leaveScope();
    }
    //endregion

    //region Causality

    @Override
    public void visit(ASTSysMLCausality node) {
        // Detects: "cause sensorFailure causes alarm;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("cause " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLCausality node) {
        leaveScope();
    }

    //endregion

    //region Enums

    @Override
    public void visit(ASTEnumDef node) {
        // Detects: "enum def Priority { enum low; enum high; }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("enum def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTEnumDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTEnumUsage node) {
        // Detects: "enum priority : Priority;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("enum " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTEnumUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAnonEnumUsage node) {
        // Detects: "enum { low; high; }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("anonymous enum " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAnonEnumUsage node) {
        leaveScope();
    }

    //endregion

    //region Ports
    @Override
    public void visit(ASTPortDef node) {
        // Detects: "port def DataPort;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("port def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTPortDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTPortUsage node) {
        // Detects: "port dataOut : DataPort;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("port " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTPortUsage node) {
        leaveScope();
    }

    //endregion

    //region Connections
    @Override
    public void visit(ASTConnectionUsage node) {
        // Detects: "connection sensorToGateway connect sensor.dataOut to gateway.dataIn;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("connection " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConnectionUsage node) {
        leaveScope();
    }
    @Override
    public void visit(ASTConnectionDef node) {
        // Detects: "connection def Connection;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("connection def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConnectionDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTConnectionUsageProper node) {
        // Detects: "connection sensorToGateway : Connection;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("connection " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTConnectionUsageProper node) {
        leaveScope();
    }
    //endregion

    //region Flows
    @Override
    public void visit(ASTFlowPayload node) {
        // Detects: "flow of Measurement from sensor.dataOut to gateway.dataIn;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("flow payload", serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTFlowPayload node) {
        leaveScope();
    }

    @Override
    public void visit(ASTFlowUsage node) {
        // Detects: "flow measurementFlow : MeasurementFlow;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData(
                        node.isPresentName() ? "flow " + node.getName() : "flow usage",
                        serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTFlowUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTFlowDef node) {
        // Detects: "flow def MeasurementFlow;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("flow def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTFlowDef node) {
        leaveScope();
    }
    //endregion

    //region Bind
    @Override
    public void visit(ASTBind node) {
        // Detects: "bind sensor.dataOut = gateway.dataIn;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("bind " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTBind node) {
        leaveScope();
    }
    //endregion

    //region Message
    @Override
    public void visit(ASTMessageUsage node) {
        // Detects: "message message1 : Message;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("message " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTMessageUsage node) {
        leaveScope();
    }
    //endregion

    //region Interfaces
    @Override
    public void visit(ASTInterfaceDef node) {
        // Detects: "interface def SensorInterface;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("interface def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTInterfaceDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTInterfaceUsage node) {
        // Detects: "interface sensorInterface : SensorInterface;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("interface " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTInterfaceUsage node) {
        leaveScope();
    }
    //endregion

    //region Allocations

    @Override
    public void visit(ASTAllocationDef node) {
        // Detects: "allocation def SensorAllocation;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("allocation def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAllocationDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAllocationUsage node) {
        // Detects: "allocation sensorAllocation : SensorAllocation;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("allocation " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAllocationUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAllocationUsageTo node) {
        // Detects: "allocate sensor to gateway;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("allocate " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAllocationUsageTo node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAllocationUsageParam node) {
        // Detects: "allocation sensorAllocation { source sensor; target gateway; }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("allocation parameter " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAllocationUsageParam node) {
        leaveScope();
    }

    //endregion

    //region Occurrences
    @Override
    public void visit(ASTOccurrenceDef node) {
        // Detects: "occurrence def Mission;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("occurrence def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTOccurrenceDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTInlineOccurrenceUsage node) {
        // Detects: "occurrence mission : Mission { occurrence launch; }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("occurrence " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTInlineOccurrenceUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTOccurrenceUsage node) {
        // Detects: "occurrence mission : Mission;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("occurrence " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTOccurrenceUsage node) {
        leaveScope();
    }
    //endregion

    //region Individuals

    @Override
    public void visit(ASTIndividualDef node) {
        // Detects: "individual def Sensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("individual def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTIndividualDef node) {
        leaveScope();
    }
    //endregion

    //region Items
    @Override
    public void visit(ASTItemDef node) {
        // Detects: "item def Measurement;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("item def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTItemDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTItemUsage node) {
        // Detects: "item latestMeasurement : Measurement;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("item " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTItemUsage node) {
        leaveScope();
    }
    //endregion

    //region Analysis
    @Override
    public void visit(ASTAnalysisDef node) {
        // Detects: "analysis def SensorAnalysis;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("analysis def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAnalysisDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAnalysisObjective node) {
        // Detects: "objective performanceObjective;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("objective " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAnalysisObjective node) {
        leaveScope();
    }

    @Override
    public void visit(ASTAnalysisUsage node) {
        // Detects: "analysis sensorAnalysis : SensorAnalysis;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("analysis " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTAnalysisUsage node) {
        leaveScope();
    }

    //endregion

    //region Verification
    @Override
    public void visit(ASTVerificationDef node) {
        // Detects: "verification def SamplingTest;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("verification def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTVerificationDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTVerificationUsage node) {
        // Detects: "verification samplingTest : SamplingTest;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("verification " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTVerificationUsage node) {
        leaveScope();
    }
    //endregion

    //region UseCases
    @Override
    public void visit(ASTUseCaseDef node) {
        // Detects: "use case def OperateSensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("use case def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTUseCaseDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTInlineUseCaseUsage node) {
        // Detects: "use case operateSensor : OperateSensor { include calibrateSensor; }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("use case " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTInlineUseCaseUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTUseCaseUsage node) {
        // Detects: "use case operateSensor : OperateSensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("use case " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTUseCaseUsage node) {
        leaveScope();
    }

    @Override
    public void visit(ASTIncludedUseCaseUsage node) {
        // Detects: "include calibrateSensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("include " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTIncludedUseCaseUsage node) {
        leaveScope();
    }
    //endregion

    //region Cases
    @Override
    public void visit(ASTCaseDef node) {
        // Detects: "case def SensorCase;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("case def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTCaseDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTCaseUsage node) {
        // Detects: "case sensorCase : SensorCase;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("case " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTCaseUsage node) {
        leaveScope();
    }
    //endregion

    //region ImportStatement
    @Override
    public void visit(ASTSysMLImportStatement node) {
        // Detects: "import SensorLibrary::*;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("import " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLImportStatement node) {
        leaveScope();
    }
    //endregion

    //region Alias
    @Override
    public void visit(ASTSysMLAlias node) {
        // Detects: "alias Sensor = SensorNode;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("alias " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLAlias node) {
        leaveScope();
    }
    //endregion

    //region Filters
    @Override
    public void visit(ASTFilterCondition node) {
        // Detects: "filter sensorFilter { sensor.status == active }"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("filter " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTFilterCondition node) {
        leaveScope();
    }
    //endregion

    //region MetaData
    @Override
    public void visit(ASTSysMLMetaDataDefinition node) {
        // Detects: "metadata def SourceInfo;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("metadata def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLMetaDataDefinition node) {
        leaveScope();
    }

    @Override
    public void visit(ASTSysMLMetaDataUsage node) {
        // Detects: "metadata sourceInfo : SourceInfo;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("metadata " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTSysMLMetaDataUsage node) {
        leaveScope();
    }
    //endregion

    //region Viewpoints
    @Override
    public void visit(ASTViewpointDef node) {
        // Detects: "viewpoint def StakeholderView;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("viewpoint def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTViewpointDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTViewpointUsage node) {
        // Detects: "viewpoint stakeholderView : StakeholderView;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("viewpoint " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTViewpointUsage node) {
        leaveScope();
    }
    //endregion

    //region Views

    @Override
    public void visit(ASTViewDef node) {
        // Detects: "view def SensorView;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("view def " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTViewDef node) {
        leaveScope();
    }

    @Override
    public void visit(ASTViewUsage node) {
        // Detects: "view sensorView : SensorView;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("view " + node.getName(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTViewUsage node) {
        leaveScope();
    }
    //endregion

    //region Rendering
    @Override
    public void visit(ASTRenderingReference node) {
        // Detects: "rendering sensorView;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("rendering " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTRenderingReference node) {
        leaveScope();
    }

    //endregion

    //region Expose
    @Override
    public void visit(ASTExpose node) {
        // Detects: "expose sensor;"
        Artifact.Op<ArtifactData> artifact = entityFactory.createArtifact(
                new ASTNodeArtifactData("expose " + node.toString(), serialize(node)));

        enterScope(artifact);
    }

    @Override
    public void endVisit(ASTExpose node) {
        leaveScope();
    }
    //endregion

}
