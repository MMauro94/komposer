package dev.mmauro.komposer.build

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

/** Downloads [url] to [destination]. The url must point to content that never changes, like a file at a git tag. */
@CacheableTask
abstract class DownloadFile : DefaultTask() {

    @get:Input
    abstract val url: Property<String>

    @get:OutputFile
    abstract val destination: RegularFileProperty

    @TaskAction
    fun download() {
        val request = HttpRequest.newBuilder(URI(url.get())).build()
        val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofFile(destination.get().asFile.toPath()))
        check(response.statusCode() == 200) { "Downloading ${url.get()} failed with HTTP ${response.statusCode()}" }
    }
}
