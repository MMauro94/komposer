@file:OptIn(ExperimentalSerializationApi::class)

package dev.mmauro.komposer

import com.xemantic.json.schema.JsonSchema
import com.xemantic.json.schema.JsonType
import com.xemantic.json.schema.Schema
import dev.mmauro.komposer.model.DockerCompose
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialKind
import kotlinx.serialization.descriptors.StructureKind
import kotlinx.serialization.descriptors.elementDescriptors
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.json.jsonPrimitive
import kotlin.io.path.Path
import kotlin.io.path.readText

/** Where the model differs from the spec on purpose, with the reason. */
private val SKIPPED = mapOf(
    "version" to "deprecated in the spec",
    "services.*.healthcheck.disable" to "same as test = NONE",
    "jobs.*.healthcheck.disable" to "same as test = NONE",
)

/** Checks that the model can write every property of the Compose spec used by the Docker Compose version in `libs.versions.toml`. */
class ComposeSpecTest : FunSpec(
    {
        val problems by lazy {
            val schema = Json.decodeFromString<JsonSchema>(Path(System.getProperty("komposer.composeSpec")).readText())
            ComposeSpecChecker(schema).check(DockerCompose.serializer().descriptor)
        }

        test("the model covers every property of the Compose spec") {
            // joined, since kotest prints only the first element of a list that should be empty
            problems.filterKeys { it !in SKIPPED }.map { [path, problem] -> "$path: $problem" }.joinToString("\n") shouldBe ""
        }

        test("skipped properties still differ from the spec") {
            (SKIPPED.keys - problems.keys).joinToString("\n") shouldBe ""
        }
    },
)

/**
 * Walks the JSON schema of the Compose spec and the serializer descriptors of the model side by side. Finds the spec
 * properties that the model can't write, keyed by their path (e.g. `services.*.volumes[].bind.recursive`).
 */
private class ComposeSpecChecker(private val root: JsonSchema) {
    private val rootDefinitions = root.defs.orEmpty()
    private val problems = sortedMapOf<String, String>()

    fun check(descriptor: SerialDescriptor): Map<String, String> {
        walk("", root, descriptor)
        return problems
    }

    private fun walk(path: String, schema: Schema, descriptor: SerialDescriptor) {
        // value classes are written as their only field
        var type = descriptor
        while (type.isInline) type = type.getElementDescriptor(0)
        val forms = schema.forms()
        when (type.kind) {
            is PrimitiveKind, SerialKind.ENUM -> walkValue(path, forms, type)
            StructureKind.LIST -> walkList(path, forms, type)
            StructureKind.MAP -> walkMap(path, forms, type)
            else -> walkObject(path, forms, type)
        }
    }

    private fun walkValue(path: String, forms: List<Form>, descriptor: SerialDescriptor) {
        if (forms.none { it.allowsValue() }) {
            problems[path] = "the model writes a value, but the spec takes an object or a list"
        }
        if (descriptor.kind == SerialKind.ENUM) {
            checkEnum(path, forms, descriptor.elementNames.toSet())
        }
    }

    private fun walkList(path: String, forms: List<Form>, descriptor: SerialDescriptor) {
        val items = forms.mapNotNull { it.itemSchema() }
        if (items.isEmpty()) {
            problems[path] = "the model writes a list, but the spec doesn't take one"
        }
        items.forEach { walk("$path[]", it, descriptor.getElementDescriptor(0)) }
    }

    private fun walkMap(path: String, forms: List<Form>, descriptor: SerialDescriptor) {
        val values = forms.flatMap { it.mapValueSchemas() }
        if (values.isEmpty()) {
            problems[path] = "the model writes a map, but the spec doesn't take one"
        }
        forms.flatMap { it.properties.keys }.forEach {
            problems[child(path, it)] = "the model writes a map, so the property can't be checked"
        }
        values.forEach { walk(child(path, "*"), it, descriptor.getElementDescriptor(1)) }
    }

    private fun walkObject(path: String, forms: List<Form>, descriptor: SerialDescriptor) {
        if (forms.none { it.allowsObject() }) {
            problems[path] = "the model writes an object, but the spec doesn't take one"
            return
        }
        val fields = descriptor.fields()
        for ([name, schema] in forms.flatMap { it.properties.entries }) {
            val field = fields[name]
            val deprecated = schema.forms().any { it.deprecated }
            if (field == null) {
                problems[child(path, name)] = if (deprecated) "deprecated in the spec, and missing from the model" else "missing"
                continue
            }
            if (deprecated != field.deprecated) {
                problems[child(path, name)] = if (deprecated) {
                    "deprecated in the spec, but not in the model"
                } else {
                    "deprecated in the model, but not in the spec"
                }
            }
            walk(child(path, name), schema, field.descriptor)
        }
        // objects with free keys (e.g. ulimits), written by a class with one field per known key
        for (value in forms.flatMap { it.patternSchemas }) {
            fields.forEach { [name, field] -> walk(child(path, name), value, field.descriptor) }
        }
        if (descriptor.kind == PolymorphicKind.SEALED) {
            val typeForms = forms.mapNotNull { it.properties["type"] }.flatMap { it.forms() }
            checkEnum(child(path, "type"), typeForms, descriptor.getElementDescriptor(1).elementNames.toSet())
        }
    }

    private fun checkEnum(path: String, forms: List<Form>, values: Set<String>) {
        val missing = forms.flatMap { it.enumValues }.filter { it !in values }
        if (missing.isNotEmpty()) {
            problems[path] = "missing values $missing"
        }
    }

    /** The fields of [this@fields] by JSON name. For sealed classes, the fields of every subclass, plus `type`. */
    private fun SerialDescriptor.fields(): Map<String, Field> = when (kind) {
        PolymorphicKind.SEALED -> getElementDescriptor(1).elementDescriptors
            .fold(mapOf("type" to Field(getElementDescriptor(0), deprecated = false))) { result, subclass -> result + subclass.fields() }
        else -> (0 until elementsCount).associate { index ->
            val name = JsonNamingStrategy.SnakeCase.serialNameForJson(this, index, getElementName(index))
            val deprecated = getElementAnnotations(index).any { it is DeprecatedInSpec }
            name to Field(getElementDescriptor(index), deprecated)
        }
    }

    /** The forms [this] can take: one for each choice of `oneOf`/`anyOf`. The `false` schema takes none. */
    private fun Schema.forms(): List<Form> {
        if (this == Schema.False) return emptyList()

        val parts = parts()
        return parts
            .firstNotNullOfOrNull { it.oneOf ?: it.anyOf }
            ?.flatMap { choice -> choice.forms().map { Form(parts + it.parts) } }
            ?: listOf(Form(parts))
    }

    /** [this], with the definition named by its `$ref` before it and its `allOf` schemas after it, recursively. */
    private fun Schema.parts(): List<JsonSchema> = when (this) {
        is JsonSchema -> {
            val definition = ref?.let { rootDefinitions.getValue(it.substringAfterLast('/')).parts() }.orEmpty()
            definition + this + allOf.orEmpty().flatMap { it.parts() }
        }
        else -> emptyList()
    }
}

/** A field of the model: its [descriptor], and whether it's marked with [DeprecatedInSpec]. */
private class Field(val descriptor: SerialDescriptor, val deprecated: Boolean)

/**
 * One form a schema can take, made of [parts] that all apply. `properties` and `patternProperties` are joined; for
 * other keywords, the last part that sets them wins.
 */
private class Form(val parts: List<JsonSchema>) {
    val types: Set<JsonType> = parts.lastOrNull { it.type != null }?.type.orEmpty()
    val properties: Map<String, Schema> = parts.fold(emptyMap()) { result, part -> result + part.properties.orEmpty() }
    val items: Schema? = parts.lastOrNull { it.items != null }?.items
    val enumValues: List<String> = parts.flatMap { part -> part.enum.orEmpty().map { it.jsonPrimitive.content } }
    val deprecated: Boolean = parts.any { it.deprecated == true }

    /** The schemas of free keys, leaving out `x-` extensions. */
    val patternSchemas: List<Schema> = parts.flatMap { part ->
        part.patternProperties.orEmpty().filterKeys { it != "^x-" }.values + listOfNotNull(part.additionalProperties as? JsonSchema)
    }

    /** Forms without a type, properties or items take anything. */
    private val isUntyped = types.isEmpty() && properties.isEmpty() && patternSchemas.isEmpty() && items == null

    fun allowsValue() = isUntyped || types.any { it in VALUE_TYPES }

    fun allowsObject() = isUntyped || JsonType.Object in types || properties.isNotEmpty() || patternSchemas.isNotEmpty()

    /** The schema of list items, or the `true` schema for lists of anything. */
    fun itemSchema(): Schema? = items ?: if (JsonType.Array in types || isUntyped) Schema.True else null

    /** The schemas of map values. Objects without properties take any value. */
    fun mapValueSchemas(): List<Schema> = patternSchemas.ifEmpty {
        if (allowsObject() && properties.isEmpty()) listOf(Schema.True) else emptyList()
    }

    private companion object {
        val VALUE_TYPES = setOf(JsonType.String, JsonType.Number, JsonType.Integer, JsonType.Boolean)
    }
}

private fun child(path: String, name: String) = if (path.isEmpty()) name else "$path.$name"
