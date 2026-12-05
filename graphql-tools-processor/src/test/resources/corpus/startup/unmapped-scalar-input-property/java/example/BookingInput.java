package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

import java.time.LocalDate;

@GraphQLInput
public class BookingInput {

    private LocalDate day;

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

}
