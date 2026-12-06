# SysML v2 diagram rendering

The adapter still uses MontiCore to read SysML v2 models. The SysML diagram
viewer delegates SVG generation to the standalone
[SysML2Tools](https://github.com/demaconsulting/SysML2Tools) CLI, which supports
nested diagrams and compartments.

Install the published .NET tool (requires the .NET 10 SDK):

```powershell
dotnet tool install --global DemaConsulting.SysML2Tools.Tool --version 0.3.0-beta.6
```

On Linux and macOS, run the same command in a terminal. Add the global tools
directory to `PATH` so the viewer can find `sysml2tools`:

```sh
export PATH="$PATH:$HOME/.dotnet/tools"
```

To keep this change after restarting the terminal, add the `export` line to
your shell's startup file (for example, `~/.bashrc` on Linux or `~/.zshrc` on
macOS).

The viewer runs `sysml2tools render --auto --format svg` for each model.
Configure the executable if it is not on `PATH`:

- `SYSML2TOOLS_COMMAND` or `-Decco.sysml2tools.command=<path-to-sysml2tools>`

When a model declares multiple views, choose one for the viewer with:

- `SYSML2TOOLS_VIEW` or `-Decco.sysml2tools.view=<view-name>`

Without a selected view, the viewer reports an error if the CLI produces more
than one SVG. Rendering is limited to two minutes per request.

## AST artifact identity

`ASTNodeArtifactData` uses the AST node's `name` and `treePath` to determine
equality. The path records the names of its ancestors from the root to its
parent, so matching names are considered equal only when they occur in the
same tree location. For example, nodes named `part` in different packages or
different containing bodies are distinct, while same-named nodes under the
same parents have the same identity.


# TODO
- Figure out how to connect "variants" with Ecco and propose something 
- Find proper test data
- Make multi file models possible (imports etc)