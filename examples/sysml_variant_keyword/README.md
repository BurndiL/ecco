# SysML v2 Variant Keyword Example

A small, cumulative vehicle-model history demonstrating SysML v2 `variation` usages and
alternative `variant` parts. Each version adds another independent choice to the vehicle:

| Variant | `.config` | Added alternatives |
|---------|-----------|--------------------|
| `V1` | `CORE.1, POWERTRAIN.1` | electric motor or combustion engine |
| `V2` | `CORE.1, POWERTRAIN.1, BODY.1` | hatchback or sedan body |
| `V3` | `CORE.1, POWERTRAIN.1, BODY.1, SEATING.1` | two-seat or five-seat cabin |
| `V4` | `CORE.1, POWERTRAIN.1, BODY.1, SEATING.1, DRIVE.1` | front-wheel or all-wheel drive |

Each folder contains the complete model at that point in the history and its ECCO `.config`.
