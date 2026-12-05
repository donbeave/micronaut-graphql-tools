package example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

public final class Results {

    private Results() {
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = Other.class)
    @JsonSubTypes(@JsonSubTypes.Type(value = BookHit.class, name = "Book"))
    public abstract static class Hit {
    }

    public static class BookHit extends Hit {
        private String title;
        private int pages;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public int getPages() {
            return pages;
        }

        public void setPages(int pages) {
            this.pages = pages;
        }
    }

    public static class Other extends Hit {
    }
}
