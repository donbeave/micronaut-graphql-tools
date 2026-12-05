package example.library;

import io.micronaut.core.beans.BeanIntrospection;
import io.micronaut.security.annotation.Secured;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;

class ScratchInheritTest {
    @Test
    void observe() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (String n : List.of("Impl", "Plain", "Guarded")) {
            Class<?> c = Class.forName("example.generated.model." + n);
            sb.append(n).append(" type=").append(Arrays.toString(c.getAnnotationsByType(Secured.class).length == 0 ? new String[0] : c.getAnnotation(Secured.class).value())).append(" | ");
            try {
                BeanIntrospection<?> bi = BeanIntrospection.getIntrospection(c);
                sb.append("introspectedTypeMeta=").append(Arrays.toString(bi.getAnnotationMetadata().stringValues(Secured.class)));
                sb.append(" token=").append(Arrays.toString(bi.getRequiredProperty("token", String.class).getAnnotationMetadata().stringValues(Secured.class)));
            } catch (Exception e) { sb.append("noIntrospection:").append(e.getClass().getSimpleName()); }
            sb.append('\n');
        }
        Files.writeString(Path.of("/private/tmp/claude-501/-Users-donbeave-Projects-donbeave-micronaut-graphql-tools/a2ab8999-b5bc-4836-ad3f-c59bf732db84/scratchpad/result-java-bean.txt"), sb.toString());
    }
}
