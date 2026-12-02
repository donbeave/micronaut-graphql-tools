package example

import io.micronaut.core.annotation.Introspected

@Introspected
class TextSection implements Section {
    String id = '1'
    String title = 'title'
    String text = 'text'
}
