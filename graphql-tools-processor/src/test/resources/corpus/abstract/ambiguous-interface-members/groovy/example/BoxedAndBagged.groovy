package example

import groovy.transform.CompileStatic
import io.micronaut.core.annotation.Introspected

@CompileStatic
@Introspected
class BoxedAndBagged implements Boxed, Bagged {
    String label = 'both'
}
