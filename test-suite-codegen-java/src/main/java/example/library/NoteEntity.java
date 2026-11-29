package example.library;

import example.generated.model.Note;
import io.micronaut.core.annotation.Introspected;

@Introspected
public record NoteEntity(String id, String text) implements Note {
}
