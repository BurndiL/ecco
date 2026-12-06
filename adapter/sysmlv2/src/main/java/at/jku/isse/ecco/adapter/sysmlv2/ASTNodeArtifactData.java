package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.artifact.ArtifactData;

import java.util.List;
import java.util.Objects;

public record ASTNodeArtifactData(String name, String data, List<String> treePath) implements ArtifactData {
    private static final long serialVersionUID = -5846113510938625687L;

    public ASTNodeArtifactData(String name, String data) {
        this(name, data, List.of());
    }

    public ASTNodeArtifactData {
        name = name.replaceAll("\\{\\s*}", "");
        treePath = treePath == null ? List.of() : List.copyOf(treePath);
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, treePath);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ASTNodeArtifactData that = (ASTNodeArtifactData) o;
        return Objects.equals(name, that.name) && Objects.equals(treePath, that.treePath);
    }

    String treeIdentity() {
        return name;
    }
}
