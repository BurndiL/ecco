package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.service.EccoService;
import de.monticore.ast.ASTNode;
import de.monticore.lang.sysmlv2.SysMLv2Mill;
import de.monticore.lang.sysmlv2._ast.ASTSysMLModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SysMLCombinedVariantsCommitCheckoutTest {

	private static final Path EXAMPLES_DIR = findRepoRoot()
			.resolve("examples").resolve("sysml_examples").resolve("sysml_advanced_variants_combined");
	private static final List<String> VARIANTS = List.of(
			"V1_core",
			"V2_core_interface",
			"V3_core_behavior",
			"V4_core_analysis",
			"V5_core_interface_behavior",
			"V6_core_interface_analysis",
			"V7_core_behavior_analysis",
			"V8_core_interface_behavior_analysis"
	);
	private static final List<String> CONFIGURATIONS = List.of(
			"CORE.1",
			"CORE.1, INTERFACE.1",
			"CORE.1, BEHAVIOR.1",
			"CORE.1, ANALYSIS.1",
			"CORE.1, INTERFACE.1, BEHAVIOR.1",
			"CORE.1, INTERFACE.1, ANALYSIS.1",
			"CORE.1, BEHAVIOR.1, ANALYSIS.1",
			"CORE.1, INTERFACE.1, BEHAVIOR.1, ANALYSIS.1"
	);

	@BeforeAll
	static void initializeParser() {
		SysMLv2Mill.init();
	}

	@Test
	@Timeout(120)
	void commitAllVariants_thenCheckoutEach_preservesSelectedFeatures() throws IOException {
		Path repositoryDir = Files.createTempDirectory("sysml-combined-repo").resolve(".ecco");
		try (EccoService service = new EccoService()) {
			service.setRepositoryDir(repositoryDir);
			service.init();
			List<String> semanticDifferences = new ArrayList<>();

			for (String variant : VARIANTS) {
				service.setBaseDir(EXAMPLES_DIR.resolve(variant));
				service.commit(variant);
				Path initialCheckout = Files.createTempDirectory("sysml-core-checkout");
				service.setBaseDir(initialCheckout);
				service.checkout(CONFIGURATIONS.get(0));
				String initialModel = Files.readString(initialCheckout.resolve("model.sysml"), StandardCharsets.UTF_8);
				assertTrue(initialModel.contains("part def Platform"),
						"CORE.1 checkout became empty after committing " + variant);
			}

			for (int i = 0; i < VARIANTS.size(); i++) {
				String configuration = CONFIGURATIONS.get(i);
				Path checkoutDir = Files.createTempDirectory("sysml-combined-checkout");
				service.setBaseDir(checkoutDir);
				service.checkout(configuration);

				String model = Files.readString(checkoutDir.resolve("model.sysml"), StandardCharsets.UTF_8);
				assertFalse(model.isBlank(), "empty model for " + configuration);
				assertTrue(model.contains("part def Platform"), "missing common core for " + configuration);
				assertFeature(model, configuration, "INTERFACE", "connection def ObservatoryLink");
				assertFeature(model, configuration, "BEHAVIOR", "action def AcquireScience");
				assertFeature(model, configuration, "ANALYSIS", "constraint def ValidTelemetry");
				String expected = canonicalModel(EXAMPLES_DIR.resolve(VARIANTS.get(i)).resolve("model.sysml"));
				String actual = canonicalModel(checkoutDir.resolve("model.sysml"));
				if (!expected.equals(actual)) {
					semanticDifferences.add(describeDifference(expected, actual, configuration));
				}
			}
			assertTrue(semanticDifferences.isEmpty(),
					() -> "Semantic SysML round-trip differences:\n" + String.join("\n", semanticDifferences));
		}
	}

	private static String canonicalModel(Path path) throws IOException {
		Optional<ASTSysMLModel> model = SysMLv2Mill.parser().parse(path.toString());
		assertTrue(model.isPresent(), "SysML model should parse: " + path);
		sortMembers(model.get());
		return SysMLv2Mill.prettyPrint(model.get(), true).trim();
	}

	private static void sortMembers(ASTNode node) {
		try {
			Method getter = node.getClass().getMethod("getSysMLElementList");
			List<?> members = (List<?>) getter.invoke(node);
			for (Object member : members) {
				if (member instanceof ASTNode child) {
					sortMembers(child);
				}
			}
			List<Object> sorted = new ArrayList<>(members);
			sorted.sort(Comparator.comparing(member ->
					SysMLv2Mill.prettyPrint((ASTNode) member, true).trim()));
			node.getClass().getMethod("setSysMLElementList", List.class).invoke(node, sorted);
		} catch (NoSuchMethodException ignored) {
			// This AST node has no unordered SysML element list.
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not normalize SysML element order", e);
		}
	}

	private static String describeDifference(String expected, String actual, String configuration) {
		int difference = 0;
		while (difference < expected.length() && difference < actual.length()
				&& expected.charAt(difference) == actual.charAt(difference)) {
			difference++;
		}
		int start = Math.max(0, difference - 40);
		int expectedEnd = Math.min(expected.length(), difference + 100);
		int actualEnd = Math.min(actual.length(), difference + 100);
		return "semantic SysML mismatch for " + configuration + " near position " + difference
				+ "; expected: " + expected.substring(start, expectedEnd)
				+ "; actual: " + actual.substring(start, actualEnd);
	}

	private static void assertFeature(String model, String configuration, String feature, String marker) {
		boolean selected = configuration.contains(feature + ".1");
		assertTrue(model.contains(marker) == selected,
				() -> (selected ? "missing " : "unexpected ") + marker + " in " + configuration);
	}

	private static Path findRepoRoot() {
		Path dir = Path.of("").toAbsolutePath();
		while (dir != null) {
			if (Files.exists(dir.resolve("settings.gradle"))) {
				return dir;
			}
			dir = dir.getParent();
		}
		throw new IllegalStateException("Could not locate repository root (no settings.gradle found in any ancestor directory).");
	}
}
