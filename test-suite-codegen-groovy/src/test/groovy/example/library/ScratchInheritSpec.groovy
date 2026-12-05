package example.library

import io.micronaut.core.beans.BeanIntrospection
import io.micronaut.security.annotation.Secured
import spock.lang.Specification
import java.nio.file.Files
import java.nio.file.Path

class ScratchInheritSpec extends Specification {
    def "observe"() {
        expect:
        def sb = new StringBuilder()
        for (n in ['Impl', 'Guarded']) {
            Class c = Class.forName('example.generated.model.' + n)
            sb.append(n).append(' type=').append(c.getAnnotation(Secured)?.value() as List).append(' | ')
            try {
                def bi = BeanIntrospection.getIntrospection(c)
                sb.append('introspectedTypeMeta=').append(bi.annotationMetadata.stringValues(Secured) as List)
                sb.append(' token=').append(bi.getRequiredProperty('token', String).annotationMetadata.stringValues(Secured) as List)
            } catch (Exception e) { sb.append('noIntrospection:').append(e.class.simpleName) }
            sb.append('\n')
        }
        Files.writeString(Path.of('/private/tmp/claude-501/-Users-donbeave-Projects-donbeave-micronaut-graphql-tools/a2ab8999-b5bc-4836-ad3f-c59bf732db84/scratchpad/result-groovy.txt'), sb.toString())
        true
    }
}
