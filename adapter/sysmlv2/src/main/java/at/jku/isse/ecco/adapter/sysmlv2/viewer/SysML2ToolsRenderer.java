package at.jku.isse.ecco.adapter.sysmlv2.viewer;

import at.jku.isse.ecco.EccoException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Renders SysML through the standalone DEMA Consulting SysML2Tools CLI.
 */
public final class SysML2ToolsRenderer {
    private static final long PROCESS_TIMEOUT_MINUTES = 2;
    private static final String COMMAND_PROPERTY = "ecco.sysml2tools.command";
    private static final String COMMAND_ENVIRONMENT_VARIABLE = "SYSML2TOOLS_COMMAND";
    private static final String VIEW_PROPERTY = "ecco.sysml2tools.view";
    private static final String VIEW_ENVIRONMENT_VARIABLE = "SYSML2TOOLS_VIEW";

    private SysML2ToolsRenderer() {
    }

    public static String getSVG(String sysMLText) {
        return getSVG(sysMLText, commandPrefix(), configuredView());
    }

    static String getSVG(String sysMLText, List<String> commandPrefix) {
        return getSVG(sysMLText, commandPrefix, null);
    }

    static String getSVG(String sysMLText, List<String> commandPrefix, String viewName) {
        if (sysMLText == null || sysMLText.isBlank()) {
            throw new IllegalArgumentException("SysML model text must not be empty");
        }
        if (commandPrefix == null || commandPrefix.isEmpty()) {
            throw new IllegalArgumentException("SysML2Tools command must not be empty");
        }

        try (TemporaryDirectory temporaryDirectory = new TemporaryDirectory()) {
            Path modelFile = temporaryDirectory.path.resolve("model.sysml");
            Path outputDirectory = Files.createDirectory(temporaryDirectory.path.resolve("rendered"));
            Path stdout = temporaryDirectory.path.resolve("sysml2tools.out");
            Path stderr = temporaryDirectory.path.resolve("sysml2tools.err");
            Files.writeString(modelFile, sysMLText);

            List<String> command = new ArrayList<>(commandPrefix);
            command.add("render");
            if (viewName == null || viewName.isBlank()) {
                command.add("--auto");
            } else {
                command.add("--view");
                command.add(viewName);
            }
            command.add("--format");
            command.add("svg");
            command.add("--output");
            command.add(outputDirectory.toString());
            command.add(modelFile.toString());

            Process process = new ProcessBuilder(command)
                    .directory(temporaryDirectory.path.toFile())
                    .redirectOutput(stdout.toFile())
                    .redirectError(stderr.toFile())
                    .start();

            boolean completed;
            try {
                completed = process.waitFor(PROCESS_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                process.destroyForcibly();
                process.waitFor();
                throw e;
            }
            if (!completed) {
                process.destroyForcibly();
                process.waitFor();
                throw new EccoException("SysML2Tools rendering timed out after "
                        + PROCESS_TIMEOUT_MINUTES + " minutes");
            }

            String standardOutput = readIfPresent(stdout);
            String errorOutput = readIfPresent(stderr);
            if (process.exitValue() != 0) {
                throw new EccoException("SysML2Tools CLI failed with exit code " + process.exitValue()
                        + formatOutput(standardOutput, errorOutput));
            }

            List<Path> svgFiles;
            try (var files = Files.walk(outputDirectory)) {
                svgFiles = files.filter(Files::isRegularFile)
                        .filter(file -> file.getFileName().toString().toLowerCase().endsWith(".svg"))
                        .sorted()
                        .collect(Collectors.toList());
            }
            if (svgFiles.isEmpty()) {
                throw new EccoException("SysML2Tools produced no SVG diagram"
                        + formatOutput(standardOutput, errorOutput));
            }
            if (svgFiles.size() > 1) {
                String diagrams = svgFiles.stream()
                        .map(file -> file.getFileName().toString())
                        .collect(Collectors.joining(", "));
                throw new EccoException("SysML2Tools produced multiple diagrams (" + diagrams + "). "
                        + "Select one with SYSML2TOOLS_VIEW or -D" + VIEW_PROPERTY + ".");
            }

            String svg = Files.readString(svgFiles.get(0));
            if (!svg.contains("<svg") || !svg.contains("</svg>")) {
                throw new EccoException("SysML2Tools output is not a valid SVG document"
                        + formatOutput(standardOutput, errorOutput));
            }
            return svg;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EccoException("Interrupted while waiting for SysML2Tools", e);
        } catch (IOException e) {
            throw new EccoException("Could not run SysML2Tools CLI: " + e.getMessage(), e);
        }
    }

    private static List<String> commandPrefix() {
        String command = System.getProperty(COMMAND_PROPERTY);
        if (command == null || command.isBlank()) {
            command = System.getenv(COMMAND_ENVIRONMENT_VARIABLE);
        }
        if (command == null || command.isBlank()) {
            command = isWindows() ? "sysml2tools.exe" : "sysml2tools";
        }

        Path configuredPath = Path.of(command);
        if (configuredPath.isAbsolute() || command.contains("\\") || command.contains("/")) {
            configuredPath = configuredPath.toAbsolutePath().normalize();
            if (!Files.isRegularFile(configuredPath)) {
                throw new EccoException("SysML2Tools executable does not exist: " + configuredPath);
            }
            command = configuredPath.toString();
        }
        return List.of(command);
    }

    private static String configuredView() {
        String view = System.getProperty(VIEW_PROPERTY);
        if (view == null || view.isBlank()) {
            view = System.getenv(VIEW_ENVIRONMENT_VARIABLE);
        }
        return view == null || view.isBlank() ? null : view.trim();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    private static String readIfPresent(Path file) throws IOException {
        return Files.exists(file) ? Files.readString(file).trim() : "";
    }

    private static String formatOutput(String standardOutput, String errorOutput) {
        String output = (standardOutput + System.lineSeparator() + errorOutput).trim();
        if (output.isEmpty()) {
            return "";
        }
        int maxLength = 8_000;
        if (output.length() > maxLength) {
            output = output.substring(output.length() - maxLength);
        }
        return System.lineSeparator() + output;
    }

    private static final class TemporaryDirectory implements AutoCloseable {
        private final Path path;

        private TemporaryDirectory() throws IOException {
            path = Files.createTempDirectory("ecco-sysml2tools-");
        }

        @Override
        public void close() throws IOException {
            try (var files = Files.walk(path)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(file);
                }
            }
        }
    }
}
