package dev.mmauro.komposer

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialInfo

/**
 * Marks a field that the Compose spec deprecates, so tests can find it in the serializer descriptor. Use it together
 * with [Deprecated], which the descriptor doesn't keep.
 */
@OptIn(ExperimentalSerializationApi::class)
@SerialInfo
@Target(AnnotationTarget.PROPERTY)
internal annotation class DeprecatedInSpec
