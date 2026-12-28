# komposer

[![GitHub License](https://img.shields.io/github/license/MMauro94/komposer)](https://github.com/MMauro94/komposer/blob/main/LICENSE)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2FMMauro94%2Fkomposer%2Frefs%2Fheads%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions.kotlin&logo=kotlin&label=Kotlin)](https://kotlinlang.org)
[![Maven Central Version](https://img.shields.io/maven-central/v/dev.mmauro/komposer)](https://central.sonatype.com/artifact/dev.mmauro/komposer)
[![Docker Compose](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2FMMauro94%2Fkomposer%2Frefs%2Fheads%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions.docker-compose&logo=docker&label=Docker%20compose)](https://github.com/docker/compose/releases)

Komposer is a library that lets you define a [Docker Compose](https://docs.docker.com/compose/) file directly in Kotlin
in a type-safe manner.

- **Typos don't compile**: unknown fields and invalid enum values are caught by the compiler, and your IDE autocompletes
  the rest.
- **References, not strings**: `dependsOn(db)` and `dataVolume.mount { }` point to the actual service and volume, so
  renaming one can't leave a dangling name behind.
- **Invalid values fail early**: things like port `0` or a ulimit with soft > hard are rejected when building the
  model, not when deploying.
- **It's just Kotlin**: use loops, functions and conditions to generate services and share configuration between them.
- **Complete and tested**: the model is checked in CI against the Compose spec JSON schema, and generated files are
  validated with `docker compose config`.

Great for homelabs and self-hosted servers, generating a Compose file per environment, or keeping many similar services
in sync without copy-pasting YAML.

## Setup

Add to your dependencies:

```kotlin
dependencies {
    implementation("dev.mmauro:komposer:<version>")
}
```

See latest version in badge above or look directly
at [Maven Central page](https://central.sonatype.com/artifact/dev.mmauro/komposer).

<details>

<summary>Using the SNAPSHOT build</summary>

![Maven Central Snapshot Version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fcentral.sonatype.com%2Frepository%2Fmaven-snapshots%2Fdev%2Fmmauro%2Fkomposer%2Fmaven-metadata.xml&strategy=latestProperty&label=maven-central-snapshot)

Snapshot builds are published on every commit in `main`.

To use, add in your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven("https://central.sonatype.com/repository/maven-snapshots")
    }
}
```

Then add to your dependencies:

```kotlin
dependencies {
    implementation("dev.mmauro:komposer:<version>")
}
```

See latest version in badge above or look
at [maven-metadata.xml](https://central.sonatype.com/repository/maven-snapshots/dev/mmauro/komposer/maven-metadata.xml).

</details>

## Usage

To start defining the model, use the `dockerCompose` DSL function.

The DSL functions are generated from the model using [AutoDSL](https://github.com/F43nd1r/autodsl), and the model is written based on the compose spec, so names should be very familiar to what you're used to in Docker Compose files.

Wherever possible, strong types are used (e.g. `Path` rather than a plain `String`).
Furthermore, sealed interfaces exist where appropriate (e.g. for the various mount types).

One small example:

```kotlin
val compose = dockerCompose {
    val db = service("db") {
        image {
            name = "postgres"
            tag = "18"
        }
        restart = UnlessStopped
        environment("POSTGRES_PASSWORD", "secret")

        bindMount(source = Path("/path/on/host"), target = Path("/path/in/container"))
    }

    val dataVolume = volume("data") { name = "app_data" }
    service("app") {
        imageName = "nginx"

        dependsOn(db) {
            condition = HEALTHY
        }
        envFile(Path("my.env"))

        dataVolume.mount {
            target = Path("/data")
        }
    }
}
```

The function will return an instance of `DockerCompose`, which can be serialized in memory or to a file by calling `serialize`:

```kotlin
compose.serialize(Path("path/to/docker-compose.yml"))
```

You will notice that the generated file is a JSON file: the reason is that there is no built-in support for YAML in kotlinx-serialization. However, since [YAML is a superset of JSON](https://yamlscript.org/blog/2025-07-29/is-json-really-a-subset-of-yaml/), Docker Compose will happily work with it.