# Advanced SysML v2 Variants

This example presents an evolution history for a distributed observatory system. It
demonstrates more SysML v2 constructs than the other SysML examples and deliberately
keeps all variants cumulative.

| Variant | `.config` | Added capabilities |
|---------|-----------|--------------------|
| `V1` | `CORE.1` | packages, part definitions/usages, attributes, and specialization |
| `V2` | `CORE.1, PAYLOADS.1` | item definitions/usages, imports, aliases, and redefinitions |
| `V3` | `CORE.1, PAYLOADS.1, INTERFACE.1` | port/connection definitions, typed ends, connections, and flows |
| `V4` | `CORE.1, PAYLOADS.1, INTERFACE.1, BEHAVIOR.1` | action definitions/usages, parameters, perform, and succession |
| `V5` | `CORE.1, PAYLOADS.1, INTERFACE.1, BEHAVIOR.1, ANALYSIS.1` | states, transitions, constraints, requirements, and satisfy |
| `V6` | `CORE.1, PAYLOADS.1, INTERFACE.1, BEHAVIOR.1, ANALYSIS.1, OPERATIONS.1` | a complete redundant ground-and-space observatory configuration |

The model exercises structural, behavioral, interaction, and verification views:

* specialization and redefinition using `:>` and `:>>`;
* item payloads and typed attributes;
* port and connection definitions and usages;
* direct connections and typed item flows;
* action parameters, perform relationships, and successions;
* state lifecycles and transition relations;
* bare constraint expressions;
* requirement definitions/usages and satisfy relationships.
