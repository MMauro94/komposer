package dev.mmauro.komposer.build

import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.process.CommandLineArgumentProvider

/** Passes [file] to a JVM as the system property [name], and makes it an input of the task that runs the JVM. */
class SystemPropertyFile(
    @get:Input
    val name: String,
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    val file: Provider<RegularFile>,
) : CommandLineArgumentProvider {

    override fun asArguments(): List<String> = listOf("-D$name=${file.get().asFile.absolutePath}")
}
