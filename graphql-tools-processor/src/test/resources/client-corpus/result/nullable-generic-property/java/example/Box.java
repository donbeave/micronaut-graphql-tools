package example;

import io.micronaut.core.annotation.Nullable;

public record Box<T>(@Nullable T value) {
}
