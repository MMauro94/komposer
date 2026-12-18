package dev.mmauro.komposer.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.serializer

interface Keyed {
    val key: String

    open class Serializer<T : Keyed>(
        valueSerializer: KSerializer<T>,
    ) : JsonTransformingSerializer<List<T>>(ListSerializer(valueSerializer)) {

        override fun transformSerialize(element: JsonElement): JsonElement {
            val items = element.jsonArray

            return JsonObject(
                items.associate { item ->
                    val obj = item.jsonObject
                    val key = obj["key"]?.jsonPrimitive?.content ?: error("Missing key property")

                    key to JsonObject(obj - "key")
                },
            )
        }
    }
}

inline fun <reified T : Keyed> keyedListSerializer(): KSerializer<List<T>> = Keyed.Serializer(serializer<T>())
