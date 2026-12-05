package example.library

import io.micronaut.core.beans.BeanIntrospection
import io.micronaut.security.annotation.Secured
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path

class ScratchInheritTest {
    @Test
    fun observe() {
        val sb = StringBuilder()
        for (n in listOf("Impl", "Guarded")) {
            val c = Class.forName("example.generated.model.$n")
            sb.append(n).append(" type=").append(c.getAnnotation(Secured::class.java)?.value?.toList()).append(" | ")
            try {
                val bi = BeanIntrospection.getIntrospection(c)
                sb.append("introspectedTypeMeta=").append(bi.annotationMetadata.stringValues(Secured::class.java).toList())
                sb.append(" token=").append(bi.getRequiredProperty("token", String::class.java).annotationMetadata.stringValues(Secured::class.java).toList())
            } catch (e: Exception) { sb.append("noIntrospection:").append(e.javaClass.simpleName) }
            sb.append('\n')
        }
        Files.writeString(Path.of("/private/tmp/claude-501/-Users-donbeave-Projects-donbeave-micronaut-graphql-tools/a2ab8999-b5bc-4836-ad3f-c59bf732db84/scratchpad/result-kotlin.txt"), sb.toString())
    }
}
