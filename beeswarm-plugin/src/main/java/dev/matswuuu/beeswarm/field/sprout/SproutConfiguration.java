package dev.matswuuu.beeswarm.field.sprout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.TopologicalOrderIterator;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@ConfigurationProperties("sprout")
@Configuration
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SproutConfiguration {

    ProbabilityMap<String> sproutChances;
    Duration fadeTime;
    Duration randomSpawnTime;

    public void setSproutChances(Map<String, Double> sproutChances) {
        this.sproutChances = new ProbabilityMap<>(sproutChances);
    }

    private JsonObject withDefaultDrop(JsonObject json) {
        var itemDrop = json.getAsJsonArray("itemDrop");
        if (itemDrop == null || itemDrop.isEmpty()) return json;

        for (var field : json.getAsJsonArray("fields")) {
            var fieldDrop = field.getAsJsonObject().getAsJsonArray("itemDrop");
            for (var e : itemDrop) {
                var itemName = e.getAsJsonObject().get("itemName").getAsString();
                var copy = fieldDrop.asList().stream()
                        .noneMatch(v -> v.getAsJsonObject().get("itemName").getAsString().equals(itemName));

                if (copy) fieldDrop.add(e);
            }
        }

        return json;
    }

    // Можем спокойно игнорировать производительность, т.к. это
    // происходит только при старте
    private void mergeDrop(JsonArray parent, JsonArray child) {
        var childList = child.asList();

        for (var item : parent) {
            var itemName = item.getAsJsonObject().get("itemName").getAsString();
            var copy = childList.stream()
                    .noneMatch(v -> v.getAsJsonObject().get("itemName").getAsString().equals(itemName));

            if (copy) child.add(item);
        }
    }

    private void mergeJson(JsonObject parent, JsonObject child) {
        var parentFields = withDefaultDrop(parent).getAsJsonArray("fields");
        var childFields = withDefaultDrop(child).getAsJsonArray("fields").asList();

        for (var field : parentFields) {
            var obj = field.getAsJsonObject();
            var fieldName = obj.get("name").getAsString();
            var itemDrop = obj.getAsJsonArray("itemDrop");

            childFields.stream()
                    .filter(v -> v.getAsJsonObject().get("name").getAsString().equals(fieldName))
                    .findFirst()
                    .ifPresentOrElse(
                            childField -> {
                                var childItemDrop = childField.getAsJsonObject().getAsJsonArray("itemDrop");
                                mergeDrop(itemDrop, childItemDrop);
                            },
                            () -> childFields.add(field)
                    );
        }
    }

    private void setDrop(JsonObject json) {
        var fields = json.getAsJsonArray("fields");
        var out = new JsonObject();

        for (var field : fields) {
            var obj = field.getAsJsonObject();
            var fieldName = obj.get("name").getAsString();
            out.add(fieldName, obj.get("itemDrop"));
        }

        json.add("reward", out);
    }

    private String getParent(JsonElement json) {
        val jsonObject = json.getAsJsonObject();
        return jsonObject.has("parent") ? jsonObject.get("parent").getAsString() : null;
    }

    @Bean
    public Map<String, JsonObject> sproutsJson(PropertiesReader propertiesReader) {
        var sprouts = propertiesReader.getJsonObject("sprout", "type");
        var graph = new DefaultDirectedGraph<>(DefaultEdge.class);

        sprouts.keySet().forEach(graph::addVertex);
        for (var e : sprouts.entrySet()) {
            var value = getParent(e.getValue());
            if (value != null) graph.addEdge(e.getKey(), value);
        }

        var iterator = new TopologicalOrderIterator<>(graph);
        var list = new ArrayList<String>();
        while (iterator.hasNext()) {
            list.add((String) iterator.next());
        }

        for (var sproutName : list.reversed()) {
            var jsonObject = sprouts.get(sproutName).getAsJsonObject();
            if (jsonObject.has("parent")) {
                var parent = sprouts.getAsJsonObject(jsonObject.get("parent").getAsString());
                mergeJson(parent, jsonObject);
            }

            setDrop(jsonObject);
        }

        return sprouts.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getAsJsonObject()));
    }

}
