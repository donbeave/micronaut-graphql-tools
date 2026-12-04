package example;

import io.micronaut.graphql.tools.annotation.GraphQLInput;

@GraphQLInput
public class RepeatInput {

    private long times;

    public long getTimes() {
        return times;
    }

    public void setTimes(long times) {
        this.times = times;
    }

}
