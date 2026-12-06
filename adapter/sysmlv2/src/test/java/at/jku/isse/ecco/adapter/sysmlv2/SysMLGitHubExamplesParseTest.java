package at.jku.isse.ecco.adapter.sysmlv2;

import de.monticore.lang.sysmlv2.SysMLv2Mill;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SysMLGitHubExamplesParseTest {

	private static final Path EXAMPLES_DIR = findRepoRoot().resolve("examples").resolve("sysml_examples");
	private static final List<String> EXAMPLES = List.of(
			"sysml_github_office",
			"sysml_github_timer",
			"sysml_github_intersection",
			"sysml_github_drone",
			"sysml_github_webshop"
	);

	@BeforeAll
	static void initializeParser() {
		SysMLv2Mill.init();
	}

	@Test
	void allSysMLFilesParse() throws IOException {
		for (String example : EXAMPLES) {
			Path variant = EXAMPLES_DIR.resolve(example).resolve("V1");
			try (var files = Files.list(variant)) {
				for (Path file : files.filter(path -> path.toString().endsWith(".sysml")).toList()) {
					assertTrue(SysMLv2Mill.parser().parse(file.toString()).isPresent(),
							"SysML file should parse: " + file);
				}
			}
		}
	}

	private static Path findRepoRoot() {
		Path dir = Path.of("").toAbsolutePath();
		while (dir != null) {
			if (Files.exists(dir.resolve("settings.gradle"))) {
				return dir;
			}
			dir = dir.getParent();
		}
		throw new IllegalStateException("Could not locate repository root");
	}
}
