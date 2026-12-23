# Example Addon (an MCHeli: Revived addon template)

A starting point for a mod that builds on [MCHeli: Revived](https://github.com/IVomens/MCHeli-Revived) through
its public API, for Minecraft 1.21.1 on NeoForge and Fabric (Java 21) and Minecraft 1.20.1 on Forge and Fabric
(Java 17; the Forge jar also runs on NeoForge's 1.20.1 fork). The code is written once, in `common/`, for every
version and loader. Out of the box it

* ships a content pack inside its jar (one sample weapon, `exampleaddon_cannon`), found by MCHeli through a
  `ContentPackProvider`;
* listens to MCHeli's events (`AddonEvents`: logs vehicles that spawn, counts shots of the sample weapon);
* has a game test that checks the pack loaded, on a NeoForge, Forge and Fabric game test server;
* has two GitHub workflows: `build.yml` builds the jars of both Minecraft versions, `content.yml` checks the pack's
  YAML files against MCHeli's JSON Schemas.

The full walkthrough is MCHeli's
[docs/ADDON_TEMPLATE.md](https://github.com/IVomens/MCHeli-Revived/blob/main/docs/ADDON_TEMPLATE.md); the API
itself is described in [docs/API.md](https://github.com/IVomens/MCHeli-Revived/blob/main/docs/API.md).

## Start your addon

1. Click **Use this template → Create a new repository** on GitHub, and clone the new repository. (Or copy
   this folder from the MCHeli repository's `templates/addon-template`.)
2. Give it your own mod id, Java package and name, once:

   ```
   ./gradlew renameTemplate -PmodId=myaddon -Ppackage=com.yourname.myaddon -PmodName="My Addon"
   ```

   On Windows use `gradlew.bat` in place of `./gradlew`. The mod id is 2 to 64 characters of `a-z`, `0-9`
   and `_`. The task rewrites the sources, resources, metadata, `gradle.properties` and `settings.gradle`
   and moves the package folders; it refuses to run a second time.
3. Pick a license: replace `LICENSE` with its text and set `mod_license` in `gradle.properties`. Fill in
   `mod_authors` and `mod_description` there too, and rewrite this README.
4. Build and try it:

   ```
   ./gradlew build                      # Minecraft 1.21.1: neoforge/build/1.21.1/libs, fabric/build/1.21.1/libs
   ./gradlew -Pmc=1.20.1 build          # Minecraft 1.20.1: forge/build/1.20.1/libs, fabric/build/1.20.1/libs
   ./gradlew :neoforge:runClient        # or :fabric:runClient, -Pmc=1.20.1 :forge:runClient
   ./gradlew :neoforge:runGameTestServer :fabric:runGameTestServer
   ./gradlew -Pmc=1.20.1 :forge:runGameTestServer :fabric:runGameTestServer
   ```

   The first build of each version downloads Minecraft, the loaders and MCHeli, which takes a few minutes.
   `-Ploader=fabric` builds one loader of the version alone. To work on 1.20.1 in the IDE, set `mc=1.20.1` in
   `gradle.properties`.

## Layout

| Folder | What is in it |
|---|---|
| `common/` | Code and resources for every loader and version, against vanilla Minecraft and the MCHeli API only: `AddonCommon` (setup), `AddonEvents` (listeners), `AddonPacks` (the content pack), `gametest/AddonGameTests`, and `src/main/resources/mcheli_pack/` (the pack). |
| `neoforge/` | Minecraft 1.21.1: `AddonNeoForge` (`@Mod`), the game test registration and `neoforge.mods.toml`. |
| `forge/` | Minecraft 1.20.1: `AddonForge` (`@Mod`), the game test registration, `mods.toml` and `pack.mcmeta`. |
| `fabric/` | Both versions: `AddonFabric` (`main` entrypoint), the game test registration and `fabric.mod.json`. |
| `versions/` | One file per Minecraft version: its loaders, their versions, Java, and MCHeli's file names for it. |

Each loader module compiles `common`'s sources into its own jar. Your addon's and MCHeli's versions are in
`gradle.properties`, with `mc`, the Minecraft version a build is for; Minecraft's and the loaders' are in
`versions/<mc>.properties`. Where 1.20.1 and 1.21.1 differ for code in `common/`, use what both have (MCHeli's
[example addon](https://github.com/IVomens/MCHeli-Revived/tree/main/examples/example-addon) shows a few cases) or
move that piece into the loader modules.

## Where MCHeli comes from

* The API jar, `com.ivomens.mcheli:mcheli-revived-api` (Minecraft 1.21.1) or `mcheli-revived-api-1.20.1`, from
  MCHeli's public Maven repository (`https://ivomens.github.io/MCHeli-Revived/maven/`). It is `compileOnly`: never
  put it in your jar.
* The MCHeli mod jar for the development runs, `com.ivomens.mcheli:mcheli-revived:<version>` with the classifier
  `neoforge` or `fabric` (1.21.1), `1.20.1-forge` or `1.20.1-fabric` (1.20.1), from the assets of MCHeli's GitHub
  releases.

To build against an MCHeli that is not released yet, run `./gradlew publishToMavenLocal` in an MCHeli checkout
(`./gradlew -Pmc=1.20.1 publishToMavenLocal` for 1.20.1) and build this project with `-Pmcheli_repo=local` (or set
`mcheli_repo=local` in `gradle.properties`), with
`mcheli_api_version` and `mcheli_version` set to the checkout's `api_version` and `mod_version`.

To move to a newer MCHeli, change `mcheli_api_version`, `mcheli_version` and the two version ranges in
`gradle.properties`.
