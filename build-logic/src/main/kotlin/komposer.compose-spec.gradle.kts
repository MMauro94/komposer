import dev.mmauro.komposer.build.DownloadFile
import dev.mmauro.komposer.build.SystemPropertyFile

// Downloads the Compose spec JSON schema used by Docker Compose, and passes it to the tests

val composeSpecVersion = extensions.getByType<VersionCatalogsExtension>()
    .named("libs")
    .findVersion("compose-spec")
    .get()
    .requiredVersion

val downloadComposeSpec = tasks.register<DownloadFile>("downloadComposeSpec") {
    description = "Downloads the Compose spec JSON schema."
    url = "https://raw.githubusercontent.com/compose-spec/compose-go/v$composeSpecVersion/schema/compose-spec.json"
    destination = layout.buildDirectory.file("compose-spec/compose-spec-$composeSpecVersion.json")
}

pluginManager.withPlugin("java") {
    tasks.named<Test>("test") {
        jvmArgumentProviders.add(SystemPropertyFile("komposer.composeSpec", downloadComposeSpec.flatMap { it.destination }))
    }
}
