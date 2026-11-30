package com.example.caller;

import com.example.model.Genre;
import com.example.model.LibraryCreateBookMutation;
import com.example.model.LibraryNodeQuery;

public final class LegacyCaller {

    private LegacyCaller() {
    }

    public static String describe(LibraryCreateBookMutation.Data data) {
        var created = data.createBook();
        if (created.error() instanceof LibraryCreateBookMutation.AsValidationError invalid) {
            StringBuilder text = new StringBuilder("invalid " + invalid.validationErrorCode().rawValue() + " " + invalid.message());
            for (var field : invalid.fields()) {
                text.append(' ').append(field.field()).append('=').append(field.message());
            }
            return text.toString();
        } else if (created.error() instanceof LibraryCreateBookMutation.AsBookNotFound missing) {
            return "missing " + missing.id();
        } else if (created.error() != null) {
            return "other " + created.error().__typename();
        }
        return "created " + created.data().title() + " " + created.data().genre().rawValue();
    }

    public static String node(LibraryNodeQuery.Data data) {
        if (data.node() instanceof LibraryNodeQuery.AsBook book) {
            return "book " + book.title() + " " + book.id();
        } else if (data.node() instanceof LibraryNodeQuery.AsAuthor author) {
            return "author " + author.name();
        } else if (data.node() instanceof LibraryNodeQuery.AsNode other) {
            return "node " + other.id() + " " + other.__typename();
        }
        return "none";
    }

    public static Genre genre(String raw) {
        return Genre.safeValueOf(raw);
    }
}
