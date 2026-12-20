# hybrid-cpvp-base

A bare-bones Fabric mod scaffold for Minecraft **1.21.4** (Java 21) that runs
two ways from one codebase:

1. **Standalone** — when Meteor Client is not installed, it registers its own
   client tick loop and a keybind that opens a minimal on/off module screen.
2. **Meteor Client addon** — when Meteor Client *is* installed, it registers a
   category and wraps every module for Meteor's own systems to drive, and
   never starts its own tick loop or keybind.

This repo is the **plumbing only**: a `Module` base class, a registry, JSON
config persistence, and the two entrypoints that make dual-mode safe. It
ships with zero actual gameplay modules — add your own on top (see below).

## Why this is safe without Meteor installed

`HybridMeteorAddon` is loaded **only** through the custom `"meteor"`
entrypoint declared in `fabric.mod.json`. That entrypoint type is queried
exclusively by Meteor Client's own addon loader — Fabric Loader itself never
touches it. Java doesn't classload a class nobody references, so on a game
without Meteor installed, `HybridMeteorAddon` (and every `meteordevelopment.*`
type it imports) is never loaded at all.

That's also why `meteor-client` is a **`modCompileOnly`** dependency in
`build.gradle`: it only needs to exist at *compile* time so
`HybridMeteorAddon.java` can be written against the real API. It is never
bundled into the output jar and never required on the runtime classpath.

## Avoiding a duplicate tick loop

`HybridMod.onInitializeClient()` always registers modules and loads config,
then checks `FabricLoader.getInstance().isModLoaded("meteor-client")`:

- **Not loaded** → it registers its own `ClientTickEvents.END_CLIENT_TICK`
  listener and keybind.
- **Loaded** → it returns immediately. `HybridMeteorAddon` (via its
  `HybridMeteorModule` adapter) ticks the same `Module` instances through
  Meteor's own event bus instead.

Either path ticks each enabled module exactly once per client tick — never
zero, never twice.

## Project layout

```
build.gradle
gradle.properties
settings.gradle
src/main/resources/fabric.mod.json
src/main/java/com/hybridcpvp/base/
├── HybridMod.java              # standalone entrypoint ("client")
├── HybridMeteorAddon.java      # Meteor addon entrypoint ("meteor")
├── core/
│   ├── Module.java             # shared base class
│   ├── ModuleManager.java      # registry + standalone tick loop
│   └── ConfigManager.java      # JSON load/save of enabled state
└── gui/
    └── CompactScreen.java      # minimal standalone on/off menu
```

## Adding a module

Write it once against `com.hybridcpvp.base.core.Module`:

```java
public class ExampleModule extends Module {
    public ExampleModule() {
        super("example", "Example", "Does nothing yet.");
    }

    @Override
    protected void onEnable() { /* ... */ }

    @Override
    protected void onDisable() { /* ... */ }

    @Override
    public void tick() { /* runs every tick while enabled, either mode */ }
}
```

Register it in `HybridMod.registerModules()`:

```java
private void registerModules() {
    ModuleManager.get().register(new ExampleModule());
}
```

That's it — the same instance is picked up automatically by
`HybridMeteorAddon.onInitialize()` and wrapped for Meteor when Meteor is
present, with no other changes needed.

## Building locally

No Gradle Wrapper jar is committed to this scaffold (it's a binary file this
generator can't produce offline). With a local Gradle 8.12+ install:

```sh
gradle build
```

The jar lands in `build/libs/`. If you'd rather use `./gradlew`, run
`gradle wrapper` once locally, commit the generated `gradlew`, `gradlew.bat`
and `gradle/wrapper/` files, and update `.github/workflows/build.yml` to call
`./gradlew build` instead of provisioning Gradle via
`gradle/actions/setup-gradle`.

## Pushing to GitHub

This scaffold was generated in a sandboxed, network-isolated environment, so
it was not pushed anywhere for you. To publish it yourself:

```sh
cd hybrid-cpvp-base
git init
git add .
git commit -m "Initial commit: dual-mode Fabric/Meteor scaffold"
git branch -M main
git remote add origin git@github.com:<you>/hybrid-cpvp-base.git
git push -u origin main
```

## Compatibility notes

- **Don't run the same feature twice.** If you ever load this mod as a
  standalone jar *and* as a Meteor addon at the same time (e.g. two builds,
  or a misconfigured mods folder), you'd get genuinely duplicate modules
  competing for the same inputs. The entrypoint split above prevents this in
  the normal case; don't work around it by force-loading the Meteor
  entrypoint manually.
- **Meteor's internal API drifts between builds.** `HybridMeteorAddon`
  pins against one Meteor Client snapshot (`meteor_version` in
  `gradle.properties`). If you bump that version, diff `Module`'s
  constructor and `TickEvent`'s package against the new
  `meteor-client` source before assuming the wrapper still compiles cleanly.
- **Config format is additive.** `ConfigManager` only ever reads keys it
  knows about, so adding new per-module settings later won't break old
  config files — they'll just load with defaults for anything missing.
