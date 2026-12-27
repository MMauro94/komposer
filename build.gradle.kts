import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import kotlin.io.path.Path
import kotlin.io.path.div

plugins {
    // Kotlin stuff
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinx.serialization)
    id("komposer.compose-spec")

    // Code quality
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)

    // Versioning, documentation, publishing
    alias(libs.plugins.gitver)
    alias(libs.plugins.dokka)
    alias(libs.plugins.dokka.versioning.gitver)
    alias(libs.plugins.mavenPublish)
}

group = "dev.mmauro"
version = gitver.currentVersion.get()

repositories {
    mavenCentral()
    google()
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        allWarningsAsErrors = true
    }
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
    explicitApi()
}

ktlint {
    version.set("2.0.0")
}

dependencies {
    // Serialization
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)

    // Other Kotlinx libs
    implementation(libs.kotlinx.datetime)
    dokkaHtmlPlugin(libs.dokka.versioning)

    // AutoDSL
    implementation(libs.autodsl.annotations)
    ksp(libs.autodsl.processor)

    api(libs.bytesize)
    api(libs.cidre)

    testImplementation(libs.kotest.assertions)
    testImplementation(libs.kotest.framework)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotest.runner.junit6)
    testImplementation(libs.xemantic.json.schema)
}

detekt {
    config.setFrom(rootDir.toPath() / "detekt.yml")
    buildUponDefaultConfig = true
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(project.group.toString(), project.name, project.version.toString())

    pom {
        name = "komposer"
        description = "Type-safe Kotlin DSL for writing Docker Compose files."
        inceptionYear = "2026"
        url = "https://github.com/MMauro94/komposer/"
        licenses {
            license {
                name = "GNU General Public License v3.0"
                url = "https://www.gnu.org/licenses/gpl-3.0.html"
                distribution = "https://www.gnu.org/licenses/gpl-3.0.html"
            }
        }
        developers {
            developer {
                id = "MMauro94"
                name = "Mauro Molin"
                email = "molin.mauro@gmail.com"
                url = "https://github.com/MMauro94"
                organization = "Mauro94"
                organizationUrl = "https://github.com/Mauro94"
            }
        }
        scm {
            url = "https://github.com/MMauro94/komposer"
            connection = "scm:git:git://github.com/MMauro94/komposer.git"
            developerConnection = "scm:git:ssh://github.com:MMauro94/komposer.git"
        }
    }
}

tasks.withType<Detekt> {
    exclude {
        // Exclude auto generated files
        it.file.toPath().contains(Path("build"))
    }
}

tasks.register("detektAll") {
    group = "verification"
    description = "Runs full Detekt analysis across all source sets"

    dependsOn(
        tasks.matching {
            it is Detekt &&
                it.name != "detekt" && // avoid main "detekt" task, as it runs without type resolution
                !it.name.endsWith("SourceSet") && // SourceSet tasks run without type resolution
                it.name != name // must not be this task, avoid dependency on itself
        },
    )
}
