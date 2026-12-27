import dev.mmauro.komposer.build.DownloadFile
import dev.mmauro.komposer.build.SystemPropertyFile

// Downloads the Compose spec JSON schema used by Docker Compose, and passes it to the tests

val dockerComposeVersion = extensions.getByType<VersionCatalogsExtension>()
    .named("libs")
    .findVersion("docker-compose")
    .get()
    .requiredVersion

val downloadDockerComposeGoMod = tasks.register<DownloadFile>("downloadDockerComposeGoMod") {
    description = "Downloads the go.mod of Docker Compose, which names the compose-go version it uses."
    url = "https://raw.githubusercontent.com/docker/compose/v$dockerComposeVersion/go.mod"
    destination = layout.buildDirectory.file("compose-spec/docker-compose-$dockerComposeVersion.go.mod")
}

val composeGoVersion = downloadDockerComposeGoMod.flatMap { it.destination }.map { goMod ->
    val version = Regex("""^\s*github\.com/compose-spec/compose-go/v2 (\S+)""", RegexOption.MULTILINE)
        .find(goMod.asFile.readText())
    checkNotNull(version) { "compose-go not found in ${goMod.asFile}" }.groupValues[1]
}

val downloadComposeSpec = tasks.register<DownloadFile>("downloadComposeSpec") {
    description = "Downloads the Compose spec JSON schema."
    url = composeGoVersion.map { "https://raw.githubusercontent.com/compose-spec/compose-go/$it/schema/compose-spec.json" }
    destination = layout.buildDirectory.file("compose-spec/docker-compose-$dockerComposeVersion.json")
}

pluginManager.withPlugin("java") {
    tasks.named<Test>("test") {
        jvmArgumentProviders.add(SystemPropertyFile("komposer.composeSpec", downloadComposeSpec.flatMap { it.destination }))
    }
}
