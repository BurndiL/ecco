# SysML v2 diagram rendering

The adapter still uses MontiCore to read SysML v2 models. The SysML diagram
viewer delegates SVG generation to the standalone
[SysML2Tools](https://github.com/demaconsulting/SysML2Tools) CLI, which supports
nested diagrams and compartments.

Install the published .NET tool (requires the .NET 10 runtime):

```powershell
dotnet tool install --global DemaConsulting.SysML2Tools.Tool --version 0.3.0-beta.6
```

The viewer runs `sysml2tools render --auto --format svg` for each model.
Configure the executable if it is not on `PATH`:

- `SYSML2TOOLS_COMMAND` or `-Decco.sysml2tools.command=<path-to-sysml2tools>`

When a model declares multiple views, choose one for the viewer with:

- `SYSML2TOOLS_VIEW` or `-Decco.sysml2tools.view=<view-name>`

Without a selected view, the viewer reports an error if the CLI produces more
than one SVG. Rendering is limited to two minutes per request.


# TODO

- Properly implement Equals() and hashCode() on ASTNodeArtifactData. 
  - Maybe it helps taking the relations into account here too
- Finish up SysMLVisitor
- Figure out how to connect "variants" with Ecco and propose something 
- Find proper test data
- Expand Tests ⇒ one Test for each SysML Symbol