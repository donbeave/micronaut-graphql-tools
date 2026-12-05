package example

import io.micronaut.core.annotation.Introspected

@Introspected
data class UntitledSection(override val id: String = "1", val url: String = "url") : IdentifiedSection
