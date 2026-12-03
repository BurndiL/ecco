package at.jku.isse.ecco.adapter.sysmlv2;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ASTNodeArtifactDataTest {
    @Test
    void nodesAreEqualByNameAndTreePath() {
        ASTNodeArtifactData first = new ASTNodeArtifactData("part Engine", "first version", "part Engine",
                List.of("file.sysml", "package Vehicle"));
        ASTNodeArtifactData updated = new ASTNodeArtifactData("part Engine", "updated version", "part Engine",
                List.of("file.sysml", "package Vehicle"));
        ASTNodeArtifactData inOtherPackage = new ASTNodeArtifactData("part Engine", "first version", "part Engine",
                List.of("file.sysml", "package Aircraft"));
        ASTNodeArtifactData inOtherFile = new ASTNodeArtifactData("part Engine", "first version", "part Engine",
                List.of("other.sysml", "package Vehicle"));

        assertEquals(first, updated);
        assertEquals(first.hashCode(), updated.hashCode());
        assertNotEquals(first, inOtherPackage);
        assertNotEquals(first, inOtherFile);
    }

    @Test
    void twoArgumentConstructorUsesAnEmptyTreePath() {
        ASTNodeArtifactData first = new ASTNodeArtifactData("part Engine", null);
        ASTNodeArtifactData updated = new ASTNodeArtifactData("part Engine", null);

        assertEquals(first, updated);
        assertEquals(first.hashCode(), updated.hashCode());
    }
}
