# Development

## Field order

Classes annotated with `@AutoDsl` order their constructor fields like this:

1. `key`, if the class is `Keyed`.
2. Fields without a default value.
3. Fields declared by the class itself, sorted alphabetically.
4. Fields overridden from an interface, grouped by interface (e.g. `Workload`), each group sorted alphabetically.

Within step 2, the same split applies: the class's own fields first, then overridden fields, each sorted alphabetically.

Sorting ignores case (`cpuset` comes before `cpuShares`).

Interfaces (e.g. `Workload`) list non-null properties first, then the rest, each sorted alphabetically.

### Exceptions

- Classes that have a Compose string form (e.g. `CdiDevice`, `PortBinding`, `DeviceBinding`, `ImageReference`) keep the order of the
  parts in that string (e.g. `vendor/class=name`). This holds even when the class is serialized in another form (e.g. `PortBinding`,
  written in the long syntax). Fields that don't appear in the string come after, sorted alphabetically.
- Classes without `@AutoDsl`, meant to be constructed directly (e.g. `PortRange`, `Ulimits.Limit`, `User`), keep their natural order.
