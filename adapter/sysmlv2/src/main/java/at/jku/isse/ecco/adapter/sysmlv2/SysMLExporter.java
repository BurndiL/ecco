package at.jku.isse.ecco.adapter.sysmlv2;

import at.jku.isse.ecco.adapter.ArtifactExporter;
import at.jku.isse.ecco.adapter.ExportListener;
import at.jku.isse.ecco.tree.Node;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

public class SysMLExporter implements ArtifactExporter<Set<Node>, Path> {
    @Override
    public String getPluginId() {
        return SysMLPlugin.class.getName();
    }

    @Override
    public Path[] export(Path base, Set<Node> input) {
        Path[] output = new SysMLFileWriter().write(base, input);
        for (Path path : output) {
            for (ExportListener listener : listeners) {
                listener.fileExportEvent(path, this);
            }
        }
        return output;
    }

    @Override
    public Path[] export(Set<Node> input) {
        return export(Paths.get("."), input);
    }

    private final Collection<ExportListener> listeners = new ArrayList<>();

    @Override
    public void addListener(ExportListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(ExportListener listener) {
        listeners.remove(listener);
    }
}
