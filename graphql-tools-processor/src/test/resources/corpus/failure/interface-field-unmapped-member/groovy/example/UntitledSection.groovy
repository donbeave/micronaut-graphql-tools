package example

import io.micronaut.core.annotation.Introspected

@Introspected
class UntitledSection implements IdentifiedSection {
    String id = '1'
    String url = 'url'
}
