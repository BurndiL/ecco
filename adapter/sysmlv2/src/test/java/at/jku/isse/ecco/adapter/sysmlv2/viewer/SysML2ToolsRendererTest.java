package at.jku.isse.ecco.adapter.sysmlv2.viewer;

import at.jku.isse.ecco.EccoException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class SysML2ToolsRendererTest {
    @Test
    void invokesCliAndReadsItsSvgFile() throws Exception {
        String svg = SysML2ToolsRenderer.getSVG("package Example {}", fakeCommand());

        assertTrue(svg.contains("<svg"));
        assertTrue(svg.contains("FakeDiagram"));
    }

    @Test
    void reportsCliFailureOutput() throws Exception {
        EccoException exception = assertThrows(EccoException.class,
                () -> SysML2ToolsRenderer.getSVG("FAIL", fakeCommand()));

        assertTrue(exception.getMessage().contains("failed with exit code 2"));
        assertTrue(exception.getMessage().contains("fake renderer failure"));
    }

    @Test
    void rejectsAmbiguousMultipleDiagrams() throws Exception {
        EccoException exception = assertThrows(EccoException.class,
                () -> SysML2ToolsRenderer.getSVG("MULTI", fakeCommand()));

        assertTrue(exception.getMessage().contains("produced multiple diagrams"));
    }

    @Test
    void rendersWithInstalledCliWhenConfigured() {
        assumeTrue(System.getenv("SYSML2TOOLS_COMMAND") != null,
                "Set SYSML2TOOLS_COMMAND to run the real CLI integration test");

        String svg = SysML2ToolsRenderer.getSVG("""
                package VehicleModel {
                    part def Vehicle {
                        attribute modelYear : Integer;
                    }
                    part myVehicle : Vehicle;
                }
                """);

        assertTrue(svg.contains("<svg"));
        assertTrue(svg.contains("Vehicle"));
        assertTrue(svg.contains("modelYear"));
    }

    private List<String> fakeCommand() throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin",
                System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java").toString();
        URI testClassesUri = FakeSysML2ToolsCli.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        String testClasses = Path.of(testClassesUri).toString();
        return List.of(java, "-cp", testClasses, FakeSysML2ToolsCli.class.getName());
    }

    public static class FakeSysML2ToolsCli {
        public static void main(String[] args) throws IOException {
            Path outputDirectory = null;
            Path model = null;
            for (int i = 0; i < args.length; i++) {
                if (args[i].equals("--output")) {
                    outputDirectory = Path.of(args[++i]);
                } else if (args[i].endsWith(".sysml")) {
                    model = Path.of(args[i]);
                }
            }
            if (outputDirectory == null || model == null) {
                System.err.println("missing fake CLI arguments");
                System.exit(3);
            }
            String source = Files.readString(model);
            if (source.equals("FAIL")) {
                System.err.println("fake renderer failure");
                System.exit(2);
            }
            Files.createDirectories(outputDirectory);
            Files.writeString(outputDirectory.resolve("FakeDiagram.svg"),
                    "<svg xmlns=\"http://www.w3.org/2000/svg\"><text>FakeDiagram</text></svg>");
            if (source.equals("MULTI")) {
                Files.writeString(outputDirectory.resolve("SecondDiagram.svg"),
                        "<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>");
            }
            System.out.println("fake CLI completed");
        }
    }
}
