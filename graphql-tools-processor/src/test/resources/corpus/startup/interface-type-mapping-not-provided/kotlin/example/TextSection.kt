package example

import io.micronaut.core.annotation.Introspected

@Introspected
data class TextSection(override val id: String = "1", val text: String = "text") : Section
