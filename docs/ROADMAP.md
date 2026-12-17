# Roadmap: versions and loaders

The goal is one MCHeli codebase that ships for every Minecraft version people still play, on
NeoForge, Forge and Fabric, with the same content packs and the same server performance work in
every build.

## Where we are

| Version | Loader | State |
|---|---|---|
| 1.21.1 | NeoForge, Fabric | **Primary.** Feature-complete port of McHeli CE, rewritten, tested on both loaders by the game tests and on a dedicated server. API 1.1 for addons. |

Everything below is planned work, in the order of the next section.

## Next targets

1. **1.20.1 on Forge** (and Fabric). The first port after the 2.0.0 beta, because 1.20.1 is where
   most modpacks still are and Forge is their loader. The Forge jar also runs on NeoForge's 1.20.1
   fork, which loads Forge mods, so there is no separate NeoForge 1.20.1 build.
2. **26.1** on NeoForge and Fabric, for players on current Minecraft.
3. The older backports below, by player count, once people ask for them.

## How the versions share one codebase

Supporting three loaders and several Minecraft versions is only maintainable if a bug is fixed once.

1. **One branch, one source tree, a small overlay per version.** All versions live on `main`. Shared
   code never mentions a Minecraft version. Each version difference is a named class in
   `com.ivomens.mcheli.compat` (or a mixin in `mixin.compat`), written once per version in
   `src/mc1201/java` and `src/mc1211/java` with identical signatures, and a contract test stops the
   pairs from drifting. `-Pmc=1.20.1` selects the version. A fix lands once and ships in every jar.
   No long-lived version branches and no cherry-picking. The design and the measured drift are in
   [PORT_1_20_1.md](PORT_1_20_1.md).
2. **`core`** – the simulation (flight models, ballistics, guidance, radar maths): plain Java, no
   Minecraft, identical on every version.
3. **`common`** – vehicles, weapons, content parsers, HUD logic, networking payloads, written
   against vanilla Minecraft (Mojang mappings). Rendering, networking and item data reach Minecraft
   through the compat seams.
4. **Thin loader modules** – `neoforge`, `fabric`, and `forge` for 1.20.1. Each implements the
   platform services: registration, networking, events, config and mod file access, capabilities
   and transfer APIs, chunk tickets.
5. **CI builds and game-tests every version** on every push. The golden trajectories come from
   `core`, so they must match on every version: a fix that changes behaviour on one version fails
   the build before it ships.

The code already has the seams for this: `LegacyGL` isolates rendering, `StackData` item data,
packets go through one registration point, and the content system is plain Java.

### Java 17 for 1.20.1 (done)

Minecraft 1.20.1 runs on Java 17 and 1.21.1 on Java 21. Every module now compiles with
`options.release = 17` (`buildSrc/.../mcheli.java-conventions.gradle`) while building and testing on a
Java 21 toolchain, so the same sources build for both and the 1.21.1 jars run on Java 21 unchanged. javac
reads Minecraft 1.21.1 and its loaders (Java 21 class files) for a Java 17 compile without complaint;
`java.disableAutoTargetJvm()` lets Gradle hand them to it.

What changed in the code:

* `List.getFirst()`/`getLast()`/`removeLast()`/`addFirst()` (sequenced collections) became index access
  where the list is known not to be empty, and `core.math.Lists.first/last/removeLast` (same
  `NoSuchElementException`) where it might be. `Deque` calls of the same names are Java 6 and stay.
* Pattern `switch` (type patterns, `when` guards, record patterns, `case null`) became `if` chains in the
  same order, and `instanceof` patterns on a value already of that type became null checks.
* `Math.clamp` became `core.sim.math.Clamp.clamp`, the same overloads with the same results and errors
  (`ClampTest` compares it with `Math.clamp` bit for bit, `-0.0` and NaN included).
* `Thread.threadId()` became `getId()`, the same number.
* The two virtual-thread executors (`RadarContactSync`, `OnDemandModels`) became pools from
  `util.BackgroundWorkers`: a `ForkJoinPool` set up like Java 21's scheduler under virtual threads (as many
  threads as processors, first in first out, started on demand, ended after 30 s idle, daemon threads that
  keep the game's context class loader). The radar pool belongs to its server and is shut down with it.

What keeps it so: `--release 17` makes any Java 18+ API or syntax a compile error in every module, and
`Java17ApiTest` (architecture, see ARCHITECTURE_RULES.md) checks the compiled classes against the Java 17 API
as well.

## Forward ports

| Target | Java | Loaders | Main work |
|---|---|---|---|
| 26.1 | 25 | NeoForge, Fabric, (Forge if maintained) | New rendering backend (GPU device / render pipeline API introduced in 1.21.5+): `LegacyGL`, model baking and HUD drawing move to render pipelines. Unobfuscated game jars simplify tooling. Item, entity and data-component changes since 1.21.1. |
| 26.2 | 25 | same | Incremental API drift. |
| 26.3 | 25 | same | Incremental API drift. |

Going straight from 1.21.1 to 26.1 is the big step; 26.2 and 26.3 should be small once 26.1 exists.

## Backports

| Target | Java | Loaders | Main work |
|---|---|---|---|
| 1.20.1 | 17 | Forge, Fabric (the Forge jar also runs on NeoForge's 1.20.1 fork) | Item NBT instead of data components (only `StackData` changes), `FriendlyByteBuf` channels instead of payloads, older `GuiGraphics`. **Highest value backport**: the biggest modpack population. |
| 1.19.2 / 1.19.4 | 17 | Forge, Fabric | No `GuiGraphics` (PoseStack-based screens), older damage source API, older registry access. |
| 1.18.2 | 17 | Forge, Fabric | World height and chunk API differences, older render types. |
| 1.17.1 | 16 | Forge, Fabric | First version with the modern shader-based renderer; otherwise close to 1.18. |
| 1.16.5 | 8 | Forge, Fabric | Fixed-function GL is still available: `LegacyGL` maps back onto `RenderSystem`/GL immediate mode. Java 8 means no records, switch expressions or `var` in `common`. |
| 1.15.2 | 8 | Forge, Fabric | Like 1.16.5 with older world APIs. |
| 1.14.4 | 8 | Forge, Fabric | Oldest target; Mojang mappings exist from here on, which is why it is the floor. |

Suggested order: **1.20.1 → 26.1 → 1.19.2 → 1.18.2 → 1.16.5 → 26.2/26.3 → 1.17.1 → 1.15.2 →
1.14.4**, i.e. by player count, with the forward ports slotted in as those versions mature. Only
1.20.1 and 26.1 are committed; the rest depend on demand.

## Things that need a decision

* **Java language level of `common`.** Backporting to 1.14–1.16 forces Java 8 syntax on the shared
  code (no records, `var`, switch expressions, text blocks, pattern matching). Options: keep
  `common` at Java 17 and maintain a separate Java 8 branch for 1.14–1.16, or downgrade with a tool
  such as Jabel. Recommendation: separate legacy branch, because the 1.14–1.16 renderer is
  different enough to need its own code anyway.
* **Forge on 26.x.** NeoForge and Fabric are the active loaders on modern versions; Forge builds for
  26.x only make sense if Forge keeps shipping for those versions.
* **Bundled libraries.** SnakeYAML is jar-in-jar on NeoForge/Forge and `include`d on Fabric. HUD
  formulas no longer need a bundled engine: the mod compiles them itself.

## Known issues to carry along

* Terrain streaming to far-away UAV operators was not ported to 1.21 (the client discards chunks
  outside the player's own view square). The UAV camera shows what the operator's client has
  loaded. A clean solution needs client and server mixins and is best designed once, in `common`.
* Every version needs the same performance guarantees: no unconditional chunk loading, tracking
  capped by view distance, culling-friendly render bounds. The game tests in `common/src/gametest`
  and the benchmark gate run for every version so regressions show up in CI.
