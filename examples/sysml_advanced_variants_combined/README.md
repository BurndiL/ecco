# Advanced SysML v2 Combined Variants

This is the non-cumulative counterpart to
[sysml_advanced_variants](../sysml_advanced_variants). It models the same distributed
observatory system, but as a three-feature product line. The `.config` file in every variant
records exactly the features in that variant. Check the variants into an ECCO repository in
variant order (`V1_core` through `V8_core_interface_behavior_analysis`) and check out any
configuration to reproduce the corresponding model.

## Model

Every variant contains `CORE`: an observatory package, platform specializations, ground stations,
and a spacecraft.

The three optional features are independent:

* **INTERFACE** adds typed data ports, an observatory-link connection definition, and flows.
* **BEHAVIOR** adds science/acquisition actions, parameters, action usages, perform relationships,
  successions, and an observatory lifecycle state machine.
* **ANALYSIS** adds telemetry payload constraints, reliability requirements, and satisfy
  relationships.

The eight variants cover every combination of the three optional features:

| Variant | `.config` | Features |
|---------|-----------|----------|
| `V1_core` | `CORE.1` | core only |
| `V2_core_interface` | `CORE.1, INTERFACE.1` | core + interface |
| `V3_core_behavior` | `CORE.1, BEHAVIOR.1` | core + behavior |
| `V4_core_analysis` | `CORE.1, ANALYSIS.1` | core + analysis |
| `V5_core_interface_behavior` | `CORE.1, INTERFACE.1, BEHAVIOR.1` | core + interface + behavior |
| `V6_core_interface_analysis` | `CORE.1, INTERFACE.1, ANALYSIS.1` | core + interface + analysis |
| `V7_core_behavior_analysis` | `CORE.1, BEHAVIOR.1, ANALYSIS.1` | core + behavior + analysis |
| `V8_core_interface_behavior_analysis` | `CORE.1, INTERFACE.1, BEHAVIOR.1, ANALYSIS.1` | all features |
