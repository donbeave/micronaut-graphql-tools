package example

import io.micronaut.core.annotation.Introspected

@Introspected
class BoxedAndBagged : Boxed, Bagged {
    override val label: String = "both"
}
