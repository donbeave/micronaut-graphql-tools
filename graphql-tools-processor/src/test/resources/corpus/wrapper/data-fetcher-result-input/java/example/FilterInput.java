package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public class FilterInput {

    private String term;

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

}
