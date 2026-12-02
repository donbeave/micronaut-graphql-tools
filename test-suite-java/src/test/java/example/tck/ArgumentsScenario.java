/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package example.tck;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.core.convert.ConversionContext;
import io.micronaut.core.convert.TypeConverter;
import io.micronaut.graphql.tools.annotation.GraphQLArgument;
import io.micronaut.graphql.tools.annotation.GraphQLIgnore;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.graphql.tools.input.ArgumentValue;
import jakarta.inject.Singleton;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * The fixtures of the TCK scenario {@code arguments}.
 */
public final class ArgumentsScenario {

    private ArgumentsScenario() {
    }

    @Introspected
    public enum Color {
        RED, GREEN, BLUE
    }

    @Introspected
    public enum BlockType {
        BESTSELLERS, BANNERS
    }

    @GraphQLInput
    public static class PriceSelection {
        private String country;
        private String currency;

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof PriceSelection selection
                    && java.util.Objects.equals(country, selection.country)
                    && java.util.Objects.equals(currency, selection.currency);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(country, currency);
        }
    }

    @GraphQLInput
    public static class GridInput {
        private List<BlockType> blockTypes;
        private Integer limit;
        private PriceSelection priceSelection;

        public List<BlockType> getBlockTypes() {
            return blockTypes;
        }

        public void setBlockTypes(List<BlockType> blockTypes) {
            this.blockTypes = blockTypes;
        }

        public Integer getLimit() {
            return limit;
        }

        public void setLimit(Integer limit) {
            this.limit = limit;
        }

        public PriceSelection getPriceSelection() {
            return priceSelection;
        }

        public void setPriceSelection(PriceSelection priceSelection) {
            this.priceSelection = priceSelection;
        }
    }

    @GraphQLInput
    public static class SharedInput {
        private String name;
        private Integer id;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }
    }

    @GraphQLInput
    public static class SharedArgumentInput {
        private ArgumentValue<String> name;
        private ArgumentValue<String> email;

        public ArgumentValue<String> getName() { return name; }
        public void setName(ArgumentValue<String> name) { this.name = name; }
        public ArgumentValue<String> getEmail() { return email; }
        public void setEmail(ArgumentValue<String> email) { this.email = email; }
    }

    @GraphQLInput
    public static class ExcludedInput {
        private String name;
        @GraphQLIgnore
        private String createdBy;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    }

    @GraphQLInput
    public static class LoginInput {
        private ArgumentValue<String> user;
        private String storedPassword;

        public ArgumentValue<String> getUser() {
            return user;
        }

        public void setUser(ArgumentValue<String> user) {
            this.user = user;
        }

        public void setPassword(String password) {
            this.storedPassword = password;
        }

        public boolean passwordStored() {
            return storedPassword != null;
        }

        public String getSummary() {
            throw new IllegalStateException("computed input getter must not be called");
        }
    }

    @GraphQLInput
    public static class PresenceProfile {
        private ArgumentValue<String> nickname;
        private ArgumentValue<Color> color;
        @Nullable
        private List<String> tags = List.of("unset");
        private ArgumentValue<WriteOnlyAddressInput> address;

        public ArgumentValue<String> getNickname() {
            return nickname;
        }

        public void setNickname(ArgumentValue<String> nickname) {
            this.nickname = nickname;
        }

        public ArgumentValue<Color> getColor() {
            return color;
        }

        public void setColor(ArgumentValue<Color> color) {
            this.color = color;
        }

        @Nullable
        public List<String> getTags() {
            return tags;
        }

        public void setTags(@Nullable List<String> tags) {
            this.tags = tags;
        }

        public ArgumentValue<WriteOnlyAddressInput> getAddress() {
            return address;
        }

        public void setAddress(ArgumentValue<WriteOnlyAddressInput> address) {
            this.address = address;
        }
    }

    @GraphQLInput
    public static class WriteOnlyProfileInput {
        private ArgumentValue<String> storedNickname;
        private WriteOnlyAddressInput storedAddress;

        public void setNickname(ArgumentValue<String> nickname) {
            this.storedNickname = nickname;
        }

        public void setAddress(@Nullable WriteOnlyAddressInput address) {
            this.storedAddress = address;
        }

        public String nicknameState() {
            return "nickname=" + describeArgumentValue(storedNickname);
        }

        public String addressState() {
            return storedAddress == null ? "address=null" : storedAddress.cityState() + " zip=" + storedAddress.getZip();
        }
    }

    @GraphQLInput
    public static class WriteOnlyAddressInput {
        private ArgumentValue<String> storedCity;
        @Nullable
        private String zip;

        public void setCity(ArgumentValue<String> city) {
            this.storedCity = city;
        }

        @Nullable
        public String getZip() {
            return zip;
        }

        public void setZip(@Nullable String zip) {
            this.zip = zip;
        }

        public String cityState() {
            return "city=" + describeArgumentValue(storedCity);
        }
    }

    @GraphQLInput
    public static class GraphNode {
        private String name;
        private List<GraphEdge> edges;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<GraphEdge> getEdges() {
            return edges;
        }

        public void setEdges(List<GraphEdge> edges) {
            this.edges = edges;
        }
    }

    @GraphQLInput
    public static class GraphEdge {
        private int weight;
        private GraphNode target;

        public int getWeight() {
            return weight;
        }

        public void setWeight(int weight) {
            this.weight = weight;
        }

        public GraphNode getTarget() {
            return target;
        }

        public void setTarget(GraphNode target) {
            this.target = target;
        }
    }

    @GraphQLInput
    public static class ReverseNode {
        private String name;
        private List<ReverseEdge> edges;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<ReverseEdge> getEdges() { return edges; }
        public void setEdges(List<ReverseEdge> edges) { this.edges = edges; }
    }

    @GraphQLInput
    public static class ReverseEdge {
        private int weight;
        private ReverseNode target;

        public int getWeight() { return weight; }
        public void setWeight(int weight) { this.weight = weight; }
        public ReverseNode getTarget() { return target; }
        public void setTarget(ReverseNode target) { this.target = target; }
    }

    @GraphQLInput
    public static class TreeInput {
        private int value;
        private List<TreeInput> children;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public List<TreeInput> getChildren() {
            return children;
        }

        public void setChildren(List<TreeInput> children) {
            this.children = children;
        }
    }

    @GraphQLInput
    public static class WeightInput {
        private String name;
        private float grams;
        private Double ratio;
        private int count;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public float getGrams() { return grams; }
        public void setGrams(float grams) { this.grams = grams; }
        public Double getRatio() { return ratio; }
        public void setRatio(Double ratio) { this.ratio = ratio; }
        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }
    }

    @GraphQLInput
    public static class MixedInput {
        private final String label;
        private final int size;
        private String note;
        private final ArgumentValue<String> tag;

        public MixedInput(String label, int size, ArgumentValue<String> tag) {
            this.label = label;
            this.size = size;
            this.tag = tag;
        }

        public String getLabel() { return label; }
        public int getSize() { return size; }
        public String getNote() { return note; }
        public ArgumentValue<String> getTag() { return tag; }
        public void setNote(String note) { this.note = note; }

        public String describe() {
            return label + " " + size + " note=" + note + " tag=" + describeArgumentValue(tag);
        }
    }

    @GraphQLInput
    public static class ScaledPoint {
        private final double x;
        private final double y;

        public ScaledPoint(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public double getX() { return x; }
        public double getY() { return y; }
    }

    @GraphQLType
    public static class Shop {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public interface RenamedArguments {
        String renamed(@GraphQLArgument("long") Integer length, @GraphQLArgument("short") Integer width);
    }

    @GraphQLInput
    public static class Point {
        private int x;
        private int y;

        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }

        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }
    }

    @GraphQLInput
    public static class Shape {
        private String name;
        private Color color;
        private List<Point> points;
        private String note = "unset";

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Color getColor() {
            return color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        public List<Point> getPoints() {
            return points;
        }

        public void setPoints(List<Point> points) {
            this.points = points;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }

    // tag::constructor-input[]
    @GraphQLInput
    public record Stock(String sku, int quantity, Float weight, List<String> tags, Set<Color> colors,
                        ArgumentValue<String> comment) {
    }
    // end::constructor-input[]

    // tag::nested-constructor-input[]
    @GraphQLInput
    public record Dimensions(int width, ArgumentValue<String> unit) {
    }

    @GraphQLInput
    public record Part(String name, ArgumentValue<String> note) {
    }

    @GraphQLInput
    public record Crate(String label, Dimensions dimensions, List<Part> parts, ArgumentValue<String> memo) {
    }
    // end::nested-constructor-input[]

    @GraphQLInput
    public record PlainInput(String name, int count, Integer limit) {
    }

    @GraphQLInput
    public record NestedPartsInput(Part first, List<Part> parts, ArgumentValue<String> memo) {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class Queries implements RenamedArguments {

        public String scalars(String text, int number, double ratio, boolean flag, String id) {
            return "text=" + text + " number=" + number + " ratio=" + ratio + " flag=" + flag + " id=" + id;
        }

        public String defaults(@Nullable String text, @Nullable Integer count, @Nullable Color color) {
            return "text=" + text + " count=" + count + " color=" + color;
        }

        public String presence(ArgumentValue<String> text) {
            if (text.isOmitted()) {
                return "omitted";
            }
            return text.isNull() ? "null" : "present:" + text.getRequired();
        }

        public int total(List<Integer> numbers) {
            return numbers.stream().mapToInt(Integer::intValue).sum();
        }

        public int grid(List<List<Integer>> rows) {
            return rows.stream().flatMap(List::stream).mapToInt(Integer::intValue).sum();
        }

        public String stock(Stock stock) {
            return "sku=" + stock.sku() + " quantity=" + stock.quantity() + " weight=" + stock.weight() + " tags="
                    + stock.tags() + " colors=" + stock.colors() + " comment=" + presence(stock.comment());
        }

        public String crate(Crate crate) {
            String parts = crate.parts().stream().map(part -> part.name() + ":" + presence(part.note()))
                    .collect(Collectors.joining(", ", "[", "]"));
            return "label=" + crate.label() + " dimensions=" + crate.dimensions().width() + " unit="
                    + presence(crate.dimensions().unit()) + " parts=" + parts + " memo=" + presence(crate.memo());
        }

        public String plain(PlainInput input) {
            return input.name() + " " + input.count() + " " + input.limit();
        }

        public String nestedParts(NestedPartsInput input) {
            String parts = input.parts().stream().map(part -> part.name() + ":" + presence(part.note()))
                    .collect(Collectors.joining(", ", "[", "]"));
            return "first=" + input.first().name() + ":" + presence(input.first().note()) + " parts=" + parts
                    + " memo=" + presence(input.memo());
        }

        // tag::by-name[]
        public String window(@GraphQLArgument("in") String scope, int offset, int first) {
            return "first=" + first + " offset=" + offset + " in=" + scope;
        }
        // end::by-name[]

        @Override
        public String renamed(Integer length, Integer width) {
            return "long=" + length + " short=" + width;
        }

        public String shape(Shape shape) {
            String points = shape.getPoints().stream().map(point -> point.getX() + "," + point.getY()).collect(Collectors.joining(";"));
            return "name=" + shape.getName() + " color=" + shape.getColor() + " points=" + points + " note=" + shape.getNote();
        }

        public String selections(List<PriceSelection> selections) {
            return selections.stream().map(ArgumentsScenario::describe).collect(Collectors.joining(" "));
        }

        public String matrix(List<List<PriceSelection>> rows) {
            return rows.stream().map(row -> "[" + row.stream().map(ArgumentsScenario::describe).collect(Collectors.joining(", ")) + "]")
                    .collect(Collectors.joining(" "));
        }

        public String colors(List<Color> colors) {
            return colors.stream().map(color -> "Color." + color.name()).collect(Collectors.joining(" "));
        }

        public String uniqueSelections(Set<PriceSelection> selections) {
            return "Set of " + selections.size() + " " + selections.iterator().next().getClass().getSimpleName();
        }

        public String collectionSelections(Collection<PriceSelection> selections) {
            return selections.getClass().getSimpleName() + ":" + selections.stream().map(PriceSelection::getCountry).collect(Collectors.joining(" "));
        }

        public String extendsSelections(List<? extends PriceSelection> selections) {
            return describe(selections.get(0));
        }

        public String superSelections(List<? super PriceSelection> selections) {
            return describe((PriceSelection) selections.get(0));
        }

        public String typedGrid(GridInput input) {
            return "GridInput blockTypes=" + input.getBlockTypes() + " (" + input.getBlockTypes().get(0).getClass().getSimpleName()
                    + ") limit=" + input.getLimit()
                    + " priceSelection=" + describe(input.getPriceSelection());
        }

        public String login(LoginInput input) {
            return "user=" + describeArgumentValue(input.getUser()) + " password stored=" + input.passwordStored();
        }

        public String profile(ArgumentValue<PresenceProfile> profile, ArgumentValue<Color> color, ArgumentValue<Integer> limit) {
            return "profile=" + describePresenceProfile(profile)
                    + " color=" + describeArgumentValue(color) + " limit=" + describeArgumentValue(limit);
        }

        public String writeOnly(WriteOnlyProfileInput input) {
            return input.nicknameState();
        }

        public String writeOnlyNested(WriteOnlyProfileInput input) {
            return input.addressState();
        }

        public String collections(List<String> tags, Set<String> unique) {
            tags.add("added");
            return tags.getClass().getSimpleName() + " " + tags + " " + unique.getClass().getSimpleName() + " " + unique;
        }

        public String weigh(WeightInput item, Float extra, float exact) {
            return item.getName() + " " + item.getGrams() + " " + className(item.getGrams()) + " " + item.getRatio() + " "
                    + className(item.getRatio()) + " " + item.getCount() + " | " + extra + " " + className(extra)
                    + " | " + exact + " " + Float.class.getSimpleName();
        }

        public String mixedConstructor(MixedInput input) {
            return input.describe();
        }

        public double distance(ScaledPoint point) {
            return Math.sqrt(point.getX() * point.getX() + point.getY() * point.getY());
        }

        public String tree(TreeInput root) {
            return showTree(root);
        }

        public Shop shop() {
            Shop shop = new Shop();
            shop.setName("Main");
            return shop;
        }

        public String graphNodeFirst(GraphNode root, GraphEdge edge) {
            return show(root) + " | " + show(edge);
        }

        public String graphEdgeFirst(ReverseEdge edge, ReverseNode root) {
            return show(root) + " | " + show(edge);
        }
    }

    @Singleton
    @GraphQLTypeResolver(Shop.class)
    @Requires(property = "tck.scenario", value = "arguments")
    public static class ShopResolvers {
        public String prices(Shop shop,
                             @GraphQLArgument("second") List<PriceSelection> second,
                             @GraphQLArgument("first") List<PriceSelection> first,
                             DataFetchingEnvironment environment) {
            return shop.getName() + ": first=" + first.stream().map(ArgumentsScenario::describe).collect(Collectors.joining(" "))
                    + " second=" + second.stream().map(ArgumentsScenario::describe).collect(Collectors.joining(" "))
                    + ":" + environment.getFieldDefinition().getName();
        }
    }

    @Singleton
    @Requires(property = "tck.scenario", value = "arguments")
    public static class ScaledPointConverter implements TypeConverter<Map<String, Object>, ScaledPoint> {
        @Override
        public Optional<ScaledPoint> convert(Map<String, Object> values, Class<ScaledPoint> targetType, ConversionContext context) {
            Number x = (Number) values.get("x");
            Number y = (Number) values.get("y");
            return Optional.of(new ScaledPoint(x.doubleValue() * 10, y.doubleValue() * 10));
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class Mutations {

        private final AtomicInteger total = new AtomicInteger();

        public int add(int amount) {
            return total.addAndGet(amount);
        }

        public String createShared(SharedInput input) {
            return input.getName();
        }

        public String createSharedWithPresence(SharedArgumentInput input) {
            return describeSharedInput(input);
        }

        public String renameShared(SharedInput input) {
            return input.getId() + ":" + input.getName();
        }

        public String renameSharedWithPresence(SharedArgumentInput input) {
            return describeSharedInput(input);
        }

        public String createExcluded(ExcludedInput input) {
            return input.getName();
        }
    }

    // tag::optional-helpers[]
    public static String describePresence(ArgumentValue<String> text) {
        return text.asOptional().map(value -> "present:" + value).orElse("absent");
    }

    public static void rememberIfPresent(ArgumentValue<String> text, List<String> seen) {
        text.ifPresent(seen::add);
    }
    // end::optional-helpers[]

    private static String describe(PriceSelection selection) {
        return selection.getClass().getSimpleName() + ":" + selection.getCountry()
                + (selection.getCurrency() == null ? "" : "/" + selection.getCurrency());
    }

    private static String describeSharedInput(SharedArgumentInput input) {
        return "name=" + describeArgumentValue(input.getName()) + " email=" + describeArgumentValue(input.getEmail());
    }

    private static String describePresenceProfile(ArgumentValue<PresenceProfile> value) {
        if (value == null) {
            return "unset";
        }
        if (value.isOmitted()) {
            return "omitted";
        }
        if (value.isNull()) {
            return "null";
        }
        PresenceProfile profile = value.getRequired();
        return "value({nickname=" + describeArgumentValue(profile.getNickname())
                + " color=" + describeArgumentValue(profile.getColor())
                + " tags=" + profile.getTags()
                + " address=" + describeArgumentValue(profile.getAddress()) + "})";
    }

    private static String describeArgumentValue(ArgumentValue<?> value) {
        if (value == null) {
            return "unset";
        }
        if (value.isOmitted()) {
            return "omitted";
        }
        if (value.isNull()) {
            return "null";
        }
        Object inner = value.getRequired();
        if (inner instanceof Enum<?> enumValue) {
            return "value(" + enumValue.name() + " " + enumValue.getDeclaringClass().getSimpleName() + ")";
        }
        if (inner instanceof WriteOnlyAddressInput address) {
            return "value({" + address.cityState() + " zip=" + address.getZip() + "})";
        }
        return "value(" + inner + ")";
    }

    private static String className(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName();
    }

    private static String showTree(TreeInput node) {
        if (node.getChildren() == null || node.getChildren().isEmpty()) {
            return Integer.toString(node.getValue());
        }
        return node.getValue() + "(" + node.getChildren().stream().map(ArgumentsScenario::showTree).collect(Collectors.joining(",")) + ")";
    }

    private static String show(GraphNode node) {
        if (node == null) {
            return "null";
        }
        if (node.getEdges() == null || node.getEdges().isEmpty()) {
            return node.getName();
        }
        return node.getName() + "[" + node.getEdges().stream().map(ArgumentsScenario::show).collect(Collectors.joining(",")) + "]";
    }

    private static String show(GraphEdge edge) {
        if (edge == null) {
            return "null";
        }
        return edge.getTarget() == null ? Integer.toString(edge.getWeight())
                : edge.getWeight() + "->" + show(edge.getTarget());
    }

    private static String show(ReverseNode node) {
        if (node == null) {
            return "null";
        }
        if (node.getEdges() == null || node.getEdges().isEmpty()) {
            return node.getName();
        }
        return node.getName() + "[" + node.getEdges().stream().map(ArgumentsScenario::show).collect(Collectors.joining(",")) + "]";
    }

    private static String show(ReverseEdge edge) {
        if (edge == null) {
            return "null";
        }
        return edge.getTarget() == null ? Integer.toString(edge.getWeight())
                : edge.getWeight() + "->" + show(edge.getTarget());
    }

}
