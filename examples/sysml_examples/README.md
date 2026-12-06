# SysML v2 Examples

These examples use ECCO's variant layout: each variant has a `.config` file and
its SysML source files. Check variants into an ECCO repository in order and use
the configuration in each `.config` file to select a variant.

## Feature and language examples

- [sysml_variants](sysml_variants/README.md): ten vehicle configurations with
  optional seating, powertrain, battery, and safety features.
- [sysml_features](sysml_features/README.md): five cumulative sensor-system
  variants demonstrating structural, interaction, behavior, and analysis
  constructs.
- [sysml_advanced_variants](sysml_advanced_variants/README.md): six cumulative
  observatory variants with advanced SysML concepts.
- [sysml_advanced_variants_combined](sysml_advanced_variants_combined/README.md):
  eight observatory configurations covering combinations of interface,
  behavior, and analysis features.
- [sysml_variant_keyword](sysml_variant_keyword/README.md): four vehicle
  variants demonstrating `variation` and alternative `variant` usages.

## Complete SysML models

The following complete models are adapted from the `sysml-examples-from-github`
source collection in this directory. Each is stored as a single `V1` variant
because the source model is a complete example rather than a feature history.
All `.sysml` files are kept separate so their package and view definitions are
preserved.

- [sysml_github_office](sysml_github_office/V1/): a compact office workplace.
- [sysml_github_timer](sysml_github_timer/V1/): a kitchen timer with structure,
  behavior, requirements, and views.
- [sysml_github_intersection](sysml_github_intersection/V1/): a traffic-light
  intersection model.
- [sysml_github_drone](sysml_github_drone/V1/): a multi-subsystem surveillance
  drone model.
- [sysml_github_webshop](sysml_github_webshop/V1/): a software webshop model.

The upstream collection's MIT license is retained at
[`sysml-examples-from-github/LICENSE`](sysml-examples-from-github/LICENSE).
