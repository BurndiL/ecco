package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.artifact.ArtifactData;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlparts._ast.*;

import java.util.List;
import java.util.Objects;

public record ASTNodeArtifactData(String name, String data, String nodeIdentity, List<String> treePath)
        implements ArtifactData {
    private static final long serialVersionUID = -5846113510938625687L;

    public ASTNodeArtifactData(String name, String data) {
        this(name, data, identityOf(data, name), List.of());
    }

    public ASTNodeArtifactData(String name, String data, List<String> treePath) {
        this(name, data, identityOf(data, name), treePath);
    }

    public ASTNodeArtifactData {
        nodeIdentity = nodeIdentity == null ? name : nodeIdentity;
        treePath = treePath == null ? List.of() : List.copyOf(treePath);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedNodeIdentity(), normalizedTreePath());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ASTNodeArtifactData that = (ASTNodeArtifactData) o;
        return Objects.equals(normalizedNodeIdentity(), that.normalizedNodeIdentity())
                && Objects.equals(normalizedTreePath(), that.normalizedTreePath());
    }

    String treeIdentity() {
        return normalizedNodeIdentity();
    }

    private String normalizedNodeIdentity() {
        return nodeIdentity == null ? name : nodeIdentity;
    }

    private List<String> normalizedTreePath() {
        return treePath == null ? List.of() : treePath;
    }

    private static String identityOf(String data, String fallback) {
        ASTNode node = ASTSerializer.deserialize(data);
        if (node == null) {
            return fallback;
        }
        Object identity = switch (node) {
            case ASTPartDef a -> a.getName();
            case ASTPartUsage a -> a.getName();
            case ASTSysMLPackage a -> a.getName();
            case ASTAttributeDef a -> a.getName();
            case ASTAttributeUsage a -> a.isPresentName() ? a.getName() : a.toString();
            default -> fallback;
        };
        return node.getClass().getName() + ":" + identity;
    }
}
