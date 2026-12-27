# Go!Agnostic

A library to make it easy to support multiple Minecraft versions with a single mod.

***This is designed for utility mods, not content mods. The likes of indepth TEs, fluid control and transfer APIs will likely never be supported.***

This is still very much work in progress.


# Version Support

<details>
<summary><strong>Forge</strong></summary>

| Version | Full Feature Support | Partial Support | Planned Support | Unplanned | Notes |
|---|:---:|:---:|:---:|:---:|---|
| 1.21+ | ⬜ | ⬜ | ⬜ | ❌ | Unless something changes my mind, 1.21+ Forge is unsupported. |
| 1.20.6 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.5 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.3 | ⬜ | ✅ | ⬜ | ⬜ | Command execution currently fails silently. |
| 1.20.2 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.20.1 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.20 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.19.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19.3 | ⬜ | ⬜ | ⬜ | ❌ | |
| 1.19.2 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.19.1 | ⬜ | ⬜ | ⬜ | ❌ | |
| 1.19 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.18.2 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.18 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.16.5 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.12.2 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.7.10 | ✅ | ⬜ | ⬜ | ⬜ | |

Forge 1.20, 1.20.1 and 1.20.2 share the `FORGE_1_20` target. All three report `MCVersion.v1_20` rather than the exact patch version.

Forge 1.19 and 1.19.2 use separate templates due to changes to Minecraft's chat API. The generated mod metadata allows `[1.19,1.19.2)` for `FORGE_1_19` and `[1.19.2,1.20)` for `FORGE_1_19_2`. These ranges aren't a guarantee of support for other patch versions.

</details>

<details>
<summary><strong>Fabric</strong></summary>

| Version | Full Feature Support | Partial Support | Planned Support | Unplanned | Notes |
|---|:---:|:---:|:---:|:---:|---|
| 1.21.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.3 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.2 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.1 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.6 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.5 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.3 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.2 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.1 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19.3 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19.2 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19.1 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.19 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.18.2 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.18 | ✅ | ⬜ | ⬜ | ⬜ | |

</details>

<details>
<summary><strong>NeoForge</strong></summary>

| Version | Full Feature Support | Partial Support | Planned Support | Unplanned | Notes |
|---|:---:|:---:|:---:|:---:|---|
| 1.21.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.3 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.2 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.21.1 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.21 | ✅ | ⬜ | ⬜ | ⬜ | |
| 1.20.6 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.5 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.4 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.3 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.2 | ⬜ | ⬜ | ✅ | ⬜ | |
| 1.20.1 | ⬜ | ⬜ | ✅ | ⬜ | |

NeoForge 1.21 and 1.21.1 share the `NEO_1_21` target. Both report `MCVersion.v1_21` rather than the exact patch version.

</details>

<details>
<summary><strong>Spigot</strong></summary>

| Version | Full Feature Support | Partial Support | Planned Support | Unplanned | Notes |
|---|:---:|:---:|:---:|:---:|---|
| 1.21.4 | ⬜ | ⬜ | ✅ | ⬜ | Spigot is server only. Networking will be compatible with clients on other versions. |
| 1.21.3 | ⬜ | ⬜ | ✅ | ⬜ | Spigot is server only. Networking will be compatible with clients on other versions. |
| 1.21.2 | ⬜ | ⬜ | ✅ | ⬜ | Spigot is server only. Networking will be compatible with clients on other versions. |
| 1.21.1 | ⬜ | ⬜ | ✅ | ⬜ | Spigot is server only. Networking will be compatible with clients on other versions. |
| 1.21 | ⬜ | ⬜ | ✅ | ⬜ | Spigot is server only. Networking will be compatible with clients on other versions. |

</details>

# Usage and Features

`tests` contains a test mod demonstrating many of Go!Agnostic's features, though it doesn't cover everything yet.

Currently supported features:
- Server starting, started and stopping events, and server tick events
- Player join / leave events and playerlist
- Basic player interaction, including usernames, UUIDs, block coordinates, crouching state, permission levels and sending messages directly to players
- Server interaction, including checking if the server is dedicated or integrated, and accessing the current world's directory
- Commands, including permission checks, typed arguments and nested subcommands
- Interacting with command sources, including checking whether they're a player, checking their permission level and sending them messages
- Running server commands and retrieving their output and reported success
- Chat interaction, including listening to and blocking chat messages, and sending system messages (editing existing chat messages isn't supported)
- Chat colours and formatting
- Access to the current build target, including Minecraft version and modloader
- Logging via the target's logging system
- String parsing utilities for custom parsing

Build features:
- Declare mod metadata and select individual build targets, all targets, or all targets for a modloader via the `@Mod` annotation
- Automatically generate a separate mod jar for each selected target, including the necessary modloader metadata and implementation
- Bundle and relocate Go!Agnostic's API in each mod jar to avoid conflicts with other mods using it
- Gradle Shadow plugin support

Planned features: 
- Basic networking
- Deeper server interaction (such as access to the mod list)
- Toasts (1.12+)
- Basic client-side events
- Basic GUI API
- Possibly an extension system

Got a request for a version or feature to support? Let me know!

More extensive documentation to come!

# Building Go!Agnostic

The `Build Go!Agnostic` GitHub Actions workflow can be run manually from the Actions tab. This is for building Go!Agnostic itself, not mods using it.

- `build-only` - Build the templates and API, and upload the resulting jars as workflow artefacts without publishing. Specify a version.
- `bleedingedge` - Publish `BLEEDINGEDGE-SNAPSHOT` to the [snapshot Maven repository](https://maven.heather.computer/public-snapshot). Only runs on `dev` and ignores the supplied version.
- `release` - Publish to the [release Maven repository](https://maven.heather.computer/public). Only runs on `master` and requires a version that doesn't end in `-SNAPSHOT`.

Publishing requires the `MAVEN_USERNAME` and `MAVEN_PASSWORD` secrets. The workflow builds the templates before the API so their compiled bytecode can be bundled into it.

The Forge 1.19, 1.19.2 and 1.20 templates are built using Java 17. If building Go!Agnostic locally, build the templates you need before building `api`.

# Mods using Go!Agnostic

- [Polychat3](https://github.com/ModdedMinecraftClub/polychat3)

I'll link Advanced Backups, Server Started! and ModpackInfo here when they use Go!Agnostic.
