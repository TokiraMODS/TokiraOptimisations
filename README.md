# Tokira Optimisations

Draft server-heap optimizations for **Paper/Minecraft Java Edition 26.3+ on Java 25**. The active areas are shared block-state matrices, structural collision-shape/cache deduplication, and sharing immutable empty data-component patch maps.

**Validation status:** the sources compile against the local offline API stubs and the dependency-free fast-map tests pass. A real Paper dependency build, mixin application, server boot, gameplay comparison, and heap measurement have **not** been performed. This is not yet a validated production release, and no heap-saving claim is made.

## Requirements

- Paper 26.3 or a later Paper build (later versions require revalidation)
- Java 25
- MixinLoader 2.1.0, which bundles Fabric Mixin 0.17.4 and ASM 9.8

Install MixinLoader and the Tokira Optimizations JAR in the server's `plugins/` directory. Start with the MixinLoader agent, for example:

```text
java -javaagent:plugins/MixinLoader-2.1.0.jar -jar paper.jar
```

The plugin declares MixinLoader as a hard dependency so it cannot silently report success when the mixin loader is absent.

## Build and checks

```text
./gradlew build
./gradlew fastMapTest
```

The JAR is written to `build/libs/tokira-optimizations-1.0.0.jar` after a real Gradle/Paper dependency build. The fast-map check covers binary and compact indexers, complete matrices, invalid transitions, duplicate states, and property-value reconstruction.

Settings are read from `config/tokira-optimizations.properties`; the plugin creates a default file on first enable. Restart the server after changing mixin-related settings.

## Still required before release

1. Build against a genuine Paper 26.3 development bundle and inspect any generated refmap.
2. Boot Paper with MixinLoader and confirm every required mixin is applied without injection errors.
3. Compare block-state transitions, collision shapes, face support, item components, and copied/patched component maps against an unmodified server.
4. Measure retained heap under the same world/load and GC conditions, with optimizations disabled and enabled.
