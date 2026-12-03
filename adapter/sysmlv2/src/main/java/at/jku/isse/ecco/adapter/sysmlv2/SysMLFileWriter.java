package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.EccoException;
import at.jku.isse.ecco.adapter.ArtifactWriter;
import at.jku.isse.ecco.adapter.WriteListener;
import at.jku.isse.ecco.adapter.dispatch.PluginArtifactData;
import at.jku.isse.ecco.tree.Node;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlactions._ast.ASTSysMLSuccession;
import de.monticore.lang.sysmlparts._ast.ASTAttributeUsage;
import de.monticore.lang.sysmlparts._ast.ASTSysMLAlias;
import de.monticore.lang.sysmlparts._ast.ASTSysMLImportStatement;
import de.monticore.lang.sysmlparts._ast.ASTSysMLPackage;
import de.monticore.lang.sysmlstates._ast.ASTSysMLTransition;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static at.jku.isse.ecco.adapter.sysmlv2.ASTSerializer.deserialize;

public class SysMLFileWriter implements ArtifactWriter<Set<Node>, Path> {
    private static final Pattern QUALIFIED_NAME = Pattern.compile(
            "(\\b(?:import|for)\\s+|:\\s*)([A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)+(?:\\.\\*)?)");
    private final Collection<WriteListener> listeners = new ArrayList<>();

    @Override
    public String getPluginId() {
        return SysMLPlugin.class.getName();
    }

    @Override
    public Path[] write(Set<Node> input) {
        return write(Paths.get("."), input);
    }

    @Override
    public Path[] write(Path base, Set<Node> input) {
        List<Path> output = new ArrayList<>();
        for (Node node : input) {
            if (node.getArtifact() == null
                    || !(node.getArtifact().getData() instanceof PluginArtifactData pluginArtifact)) {
                throw new EccoException("Expected plugin artifact data for SysML file.");
            }

            Path outputPath = base.resolve(pluginArtifact.getPath());
            try {
                Path parent = outputPath.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(outputPath, getSysML(node));
            } catch (IOException e) {
                throw new EccoException("Could not write file: " + outputPath, e);
            }

            output.add(outputPath);
            for (WriteListener listener : listeners) {
                listener.fileWriteEvent(outputPath, this);
            }
        }
        return output.toArray(new Path[0]);
    }

    @Override
    public void addListener(WriteListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(WriteListener listener) {
        listeners.remove(listener);
    }


    public static String getSysML(Node node) {
        return flattenTree(node, 0);
    }

    private static String flattenTree(Node node, int depth) {
        StringBuilder sysML = new StringBuilder();
        String lastPrinted = "";

        for (Node child : node.getChildren()) {
            String indent = "    ".repeat(Math.max(0, depth));
            ASTNode astNode = getAstNode(child);

            if (astNode == null || astNode.getClass().getSimpleName().contains("SysMLModel")) {
                sysML.append(flattenTree(child, depth));
                continue;
            }

            boolean hasTreeChildren = hasTreeChildren(child, astNode);
            String printed = formatNode(astNode, hasTreeChildren);

            if (printed.isEmpty() || printed.equals(lastPrinted)) {
                sysML.append(flattenTree(child, depth));
                continue;
            }

            lastPrinted = printed;
            appendNode(sysML, child, astNode, printed, indent, depth, hasTreeChildren);
        }

        return sysML.toString();
    }

    private static ASTNode getAstNode(Node node) {
        return node.getArtifact() != null
                && node.getArtifact().getData() instanceof ASTNodeArtifactData nodeData
                ? deserialize(nodeData.data()) : null;
    }

    private static boolean hasTreeChildren(Node node, ASTNode astNode) {
        return !node.getChildren().isEmpty()
                && !(astNode instanceof ASTAttributeUsage
                || astNode instanceof ASTSysMLAlias
                || astNode instanceof ASTSysMLImportStatement);
    }

    private static String formatNode(ASTNode astNode, boolean hasTreeChildren) {
        String printed = SysMLv2Mill.prettyPrint(astNode, true).trim();

        if (!hasTreeChildren && isLeafUsage(astNode)) {
            printed = printed.replaceAll("\\s*\\{\\s*}$", "");
        }
        if (hasTreeChildren && !(astNode instanceof ASTSysMLPackage)) {
            int bodyStart = printed.indexOf('{');
            if (bodyStart >= 0) {
                printed = printed.substring(0, bodyStart).trim();
            } else {
                printed = printed.split("\\r?\\n")[0].trim();
            }
        }
        printed = printed.replaceAll("\\(\\)(?=\\s*(?:\\{|$))", "");

        if (astNode instanceof ASTSysMLTransition) {
            printed = printed.replaceAll("(?<=\\w)then(?=\\s)", " then");
        }
        if (astNode instanceof ASTSysMLPackage sysMLPackage) {
            printed = "package " + quotePackageName(sysMLPackage.getName());
        }

        printed = printed.replaceAll("\\b(public|private|protected)[+-](?=import\\b)", "$1 ");
        printed = printed.replaceAll("\\b(satisfy|verify)\\s+(\\S+)by(?=\\s)", "$1 $2 by");
        printed = restoreQualifiedNameSeparators(printed);
        return addMissingEndpointKeywordSpacing(printed);
    }

    private static boolean isLeafUsage(ASTNode astNode) {
        return astNode instanceof ASTAttributeUsage
                || astNode instanceof ASTSysMLAlias
                || astNode instanceof ASTSysMLImportStatement;
    }

    private static void appendNode(
            StringBuilder sysML,
            Node node,
            ASTNode astNode,
            String printed,
            String indent,
            int depth,
            boolean hasTreeChildren) {
        if (astNode instanceof ASTSysMLSuccession succession) {
            sysML.append(indent).append(formatSuccession(succession, printed)).append(";\n");
        } else if (hasTreeChildren) {
            printed = printed.replaceAll("[{;]+\\s*$", "").trim();
            sysML.append(indent).append(printed).append(" {\n");
            sysML.append(flattenTree(node, depth + 1));
            sysML.append(indent).append("}\n");
        } else if (printed.contains("{")) {
            sysML.append(indent).append(printed).append('\n');
        } else {
            printed = printed.replaceAll("[{;]+\\s*$", "").trim();
            sysML.append(indent).append(printed).append(";\n");
        }
    }

    private static String restoreQualifiedNameSeparators(String printed) {
        Matcher matcher = QUALIFIED_NAME.matcher(printed);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String replacement = matcher.group(1) + matcher.group(2).replace(".", "::");
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String formatSuccession(ASTSysMLSuccession succession, String printed) {
        int firstBody = printed.indexOf('{');
        String header = firstBody >= 0 ? printed.substring(0, firstBody).trim() : printed;

        String then = SysMLv2Mill.prettyPrint(succession.getSuccessionThen(), true).trim();
        int thenBody = then.indexOf('{');
        if (thenBody >= 0) {
            then = then.substring(0, thenBody).trim();
        }
        then = then.replaceAll("[;{}]+\\s*$", "").trim();

        return header + " then " + then;
    }

    private static String addMissingEndpointKeywordSpacing(String printed) {
        return printed.replaceAll(
                "(\\b[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)+)to(?=\\s)",
                "$1 to");
    }

    private static String quotePackageName(String name) {
        return name.matches("[A-Za-z_][A-Za-z0-9_]*") ? name : "'" + name + "'";
    }
}
