package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.adapter.ArtifactWriter;
import at.jku.isse.ecco.adapter.WriteListener;
import at.jku.isse.ecco.tree.Node;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlv2.SysMLv2Mill;

import java.nio.file.Path;
import java.util.Set;

import static at.jku.isse.ecco.adapter.sysmlv2.ASTSerializer.deserialize;

public class SysMLFileWriter implements ArtifactWriter<Set<Node>, Path> {
    @Override
    public String getPluginId() {
        return "";
    }

    @Override
    public Path[] write(Path base, Set<Node> input) {
        return new Path[0];
    }

    @Override
    public Path[] write(Set<Node> input) {
        return new Path[0];
    }

    @Override
    public void addListener(WriteListener listener) {

    }

    @Override
    public void removeListener(WriteListener listener) {

    }


    public static String getSysML(Node node) {
        return flattenTree(node, 0);
    }

    private static String flattenTree(Node node, int depth) {
        StringBuilder sysML = new StringBuilder();
        String lastPrinted = "";
        for (Node child : node.getChildren()) {
            String indent = "    ".repeat(Math.max(0, depth));
            ASTNode astNode = child.getArtifact() != null
                    && child.getArtifact().getData() instanceof ASTNodeArtifactData nodeData
                    ? deserialize(nodeData.data()) : null;

            if (astNode == null || astNode.getClass().getSimpleName().contains("SysMLModel")) {
                sysML.append(flattenTree(child, depth));
                continue;
            }

            String printed = SysMLv2Mill.prettyPrint(astNode, true).trim();
            printed = printed.split("\\r?\\n")[0].trim();
            printed = printed.replaceAll("[{;]+\\s*$", "").trim();
            printed = printed.replaceAll("\\(\\)(?=\\s*$)", "");
            printed = addMissingEndpointKeywordSpacing(printed);

            if (printed.isEmpty() || printed.equals(lastPrinted)) {
                sysML.append(flattenTree(child, depth));
                continue;
            }

            lastPrinted = printed;
            if (!child.getChildren().isEmpty()) {
                sysML.append(indent).append(printed).append(" {\n");
                sysML.append(flattenTree(child, depth + 1));
                sysML.append(indent).append("}\n");
            } else {
                sysML.append(indent).append(printed).append(";\n");
            }
        }
        return sysML.toString();
    }

    private static String addMissingEndpointKeywordSpacing(String printed) {
        return printed.replaceAll(
                "(\\b[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)+)to(?=\\s)",
                "$1 to");
    }
}
