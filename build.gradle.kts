import kotlin.io.path.div

plugins {
    // Kotlin stuff
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinx.serialization)

    // Code quality
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)

    // Versioning, documentation
    alias(libs.plugins.gitver)
    alias(libs.plugins.dokka)
    alias(libs.plugins.dokka.versioning.gitver)
}

group = "dev.mmauro"
version = gitver.currentVersion.get()

repositories {
    mavenCentral()
    google()
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors = true
    }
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
}

detekt {
    config.setFrom(rootDir.toPath() / "detekt.yml")
    buildUponDefaultConfig = true
}

tasks.test {
    useJUnitPlatform()
}
