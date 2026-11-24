package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.artifact.Artifact;
import at.jku.isse.ecco.tree.Node;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlconstraints._ast.ASTRequirementSatisfaction;
import de.monticore.lang.sysmlconstraints._ast.ASTRequirementVerification;
import de.monticore.lang.sysmlconstraints._visitor.SysMLConstraintsVisitor2;
import de.monticore.lang.sysmlparts._ast.*;
import de.monticore.lang.sysmlparts._visitor.SysMLPartsVisitor2;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlv2._visitor.SysMLv2Visitor2;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//TODO: determine if this class is necessary
/**
 * Resolves named SysML relationships after the visitor has built the artifact tree.
 */
public final class SysMLRelationResolver implements SysMLPartsVisitor2, SysMLConstraintsVisitor2, SysMLv2Visitor2 {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern TYPING = Pattern.compile(":\\s*([A-Za-z_][A-Za-z0-9_:]*)");
    private static final Pattern BY_RELATION = Pattern.compile(
            "(?i)(?:satisfy|verify)\\s+([A-Za-z_][A-Za-z0-9_:]*)\\s+by\\s+([A-Za-z_][A-Za-z0-9_:]*)");
    private static final Pattern CAUSALITY = Pattern.compile(
            "(?i)cause\\s+([A-Za-z_][A-Za-z0-9_:]*)\\s+causes\\s+([A-Za-z_][A-Za-z0-9_:]*)");
    private static final Pattern ALLOCATION = Pattern.compile(
            "(?i)allocate\\s+([A-Za-z_][A-Za-z0-9_:.]*)\\s+to\\s+([A-Za-z_][A-Za-z0-9_:.]*)");

    private final Map<String, List<Artifact.Op<?>>> symbols;
    private final Deque<String> containingParts = new ArrayDeque<>();
    private final Deque<String> containingUseCases = new ArrayDeque<>();

    private SysMLRelationResolver(Map<String, List<Artifact.Op<?>>> symbols) {
        this.symbols = symbols;
    }

    public static SysMLRelationResolver fromArtifactTree(Node root) {
        Map<String, List<Artifact.Op<?>>> symbols = new HashMap<>();
        index(root, new ArrayList<>(), symbols);
        return new SysMLRelationResolver(symbols);
    }

    private static void index(Node node, List<String> scope, Map<String, List<Artifact.Op<?>>> symbols) {
        List<String> childScope = scope;
        if (node.getArtifact() instanceof Artifact.Op<?> artifact
                && artifact.getData() instanceof ASTNodeArtifactData data) {
            ASTNode ast = ASTSerializer.deserialize(data.data());
            String name = astName(ast);
            if (isNamedElement(ast, name)) {
                String qualifiedName = String.join("::", append(scope, name));
                symbols.computeIfAbsent(qualifiedName, ignored -> new ArrayList<>()).add(artifact);
                symbols.computeIfAbsent(name, ignored -> new ArrayList<>()).add(artifact);
                if (isScope(ast)) {
                    childScope = append(scope, name);
                }
            }
        }
        for (Node child : node.getChildren()) {
            index(child, childScope, symbols);
        }
    }

    private static List<String> append(List<String> names, String name) {
        List<String> result = new ArrayList<>(names);
        result.add(name);
        return result;
    }

    private static boolean isNamedElement(ASTNode ast, String name) {
        if (name == null || !IDENTIFIER.matcher(name).matches()) {
            return false;
        }
        String type = ast.getClass().getSimpleName();
        return type.equals("ASTSysMLPackage") || type.endsWith("Def") || type.endsWith("Usage")
                || type.endsWith("Subject") || type.endsWith("Actor")
                || type.endsWith("Stakeholder") || type.endsWith("Objective");
    }

    private static boolean isScope(ASTNode ast) {
        String type = ast.getClass().getSimpleName();
        return type.equals("ASTSysMLPackage") || type.endsWith("Def") || type.endsWith("Usage");
    }

    private static String astName(ASTNode ast) {
        try {
            Object value = ast.getClass().getMethod("getName").invoke(ast);
            return value instanceof String name ? name : null;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            return null;
        }
    }

    private Artifact.Op<?> resolve(String reference) {
        if (reference == null || reference.isBlank()) {
            return null;
        }
        String normalized = reference.trim().replace('.', ':');
        List<Artifact.Op<?>> candidates = symbols.get(normalized);
        if (candidates == null && normalized.contains(":")) {
            candidates = symbols.get(normalized.substring(normalized.lastIndexOf(':') + 1));
        }
        if (candidates == null) {
            return null;
        }
        List<Artifact.Op<?>> distinct = candidates.stream().distinct().toList();
        return distinct.size() == 1 ? distinct.get(0) : null;
    }

    private void relate(String sourceName, String targetName, String type) {
        Artifact.Op<?> source = resolve(sourceName);
        Artifact.Op<?> target = resolve(targetName);
        if (source == null || target == null || source == target) {
            return;
        }
        boolean alreadyLinked = source.getUses().stream()
                .anyMatch(reference -> reference.getTarget() == target && reference.getType().equals(type));
        if (!alreadyLinked) {
            source.addUses(target, type);
        }
    }

    private String text(ASTNode node) {
        return SysMLv2Mill.prettyPrint(node, true);
    }

    private String endpoint(ASTNode node) {
        if (node == null) {
            return null;
        }
        String value = text(node).trim().replaceAll("[\\[\\]{};].*$", "");
        return value.isBlank() ? null : value;
    }

    private void relateEndpoints(ASTNode source, ASTNode target, String type) {
        relate(endpoint(source), endpoint(target), type);
    }

    private void relateTyping(ASTNode node) {
        Matcher matcher = TYPING.matcher(text(node).split("\\r?\\n", 2)[0]);
        if (matcher.find()) {
            String source = astName(node);
            if (source != null) {
                relate(source, matcher.group(1), "sysml:typing");
            }
        }
    }

    @Override
    public void visit(ASTPartDef node) {
        containingParts.push(node.getName());
    }

    @Override
    public void endVisit(ASTPartDef node) {
        containingParts.pop();
    }

    @Override
    public void visit(ASTPartUsage node) {
        containingParts.push(node.getName());
        relateTyping(node);
    }

    @Override
    public void endVisit(ASTPartUsage node) {
        containingParts.pop();
    }

    @Override
    public void visit(ASTAttributeUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTPortUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTInterfaceUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTConnectionUsageProper node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTAllocationUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTOccurrenceUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTItemUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTAnalysisUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTVerificationUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTUseCaseDef node) {
        containingUseCases.push(node.getName());
    }

    @Override
    public void endVisit(ASTUseCaseDef node) {
        containingUseCases.pop();
    }

    @Override
    public void visit(ASTInlineUseCaseUsage node) {
        containingUseCases.push(node.getName());
        relateTyping(node);
    }

    @Override
    public void endVisit(ASTInlineUseCaseUsage node) {
        containingUseCases.pop();
    }

    @Override
    public void visit(ASTUseCaseUsage node) {
        containingUseCases.push(node.getName());
        relateTyping(node);
    }

    @Override
    public void endVisit(ASTUseCaseUsage node) {
        containingUseCases.pop();
    }

    @Override
    public void visit(ASTIncludedUseCaseUsage node) {
        if (!containingUseCases.isEmpty()) {
            relate(containingUseCases.peek(), node.getName(), "sysml:includes");
        }
    }

    @Override
    public void visit(ASTCaseUsage node) {
        relateTyping(node);
    }

    @Override
    public void visit(ASTConnectionUsage node) {
        relateEndpoints(node.getSrc(), node.getTgt(), "sysml:connection");
    }

    @Override
    public void visit(ASTFlowUsage node) {
        relateEndpoints(node.getSource(), node.getTarget(), "sysml:flow");
        relateTyping(node);
    }

    @Override
    public void visit(ASTBind node) {
        relateEndpoints(node.getSource(), node.getTarget(), "sysml:bind");
    }

    @Override
    public void visit(ASTRequirementSatisfaction node) {
        Matcher matcher = BY_RELATION.matcher(text(node));
        if (matcher.find()) {
            relate(matcher.group(2), matcher.group(1), "sysml:satisfy");
        } else {
            Matcher requirement = Pattern.compile("(?i)satisfy\\s+([A-Za-z_][A-Za-z0-9_:]*)").matcher(text(node));
            if (requirement.find() && !containingParts.isEmpty()) {
                relate(containingParts.peek(), requirement.group(1), "sysml:satisfy");
            }
        }
    }

    @Override
    public void visit(ASTRequirementVerification node) {
        Matcher matcher = BY_RELATION.matcher(text(node));
        if (matcher.find()) {
            relate(matcher.group(2), matcher.group(1), "sysml:verify");
        } else {
            Matcher requirement = Pattern.compile("(?i)verify\\s+([A-Za-z_][A-Za-z0-9_:]*)").matcher(text(node));
            if (requirement.find() && !containingParts.isEmpty()) {
                relate(containingParts.peek(), requirement.group(1), "sysml:verify");
            }
        }
    }

    @Override
    public void visit(ASTSysMLCausality node) {
        Matcher matcher = CAUSALITY.matcher(text(node));
        if (matcher.find()) {
            relate(matcher.group(1), matcher.group(2), "sysml:causality");
        }
    }

    @Override
    public void visit(ASTAllocationUsageTo node) {
        Matcher matcher = ALLOCATION.matcher(text(node));
        if (matcher.find()) {
            relate(matcher.group(1), matcher.group(2), "sysml:allocation");
        }
    }
}
