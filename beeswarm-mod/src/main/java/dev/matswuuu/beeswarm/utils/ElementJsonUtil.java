package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@UtilityClass
public class ElementJsonUtil {

//    private final Map<String, AbstractElement<?>> elements = new HashMap<>();

//    public void addElement(String id, AbstractElement<?> element) {
//        elements.put(id, element);
//    }

//    public JsonContext createContext(JsonObject jsonObject) {
//        val jsonSerializer = Enginex.getJsonSerializer();
//        val context = new JsonContext(jsonSerializer, jsonObject);
//        context.getComponents().putAll(elements);
//        return context;
//    }
//
//    @SuppressWarnings("unchecked")
//    public <T extends AbstractElement<?>> T loadElementFromJsonFile(String path) {
//        val context = createContext(loadJsonFromJar(path));
//        T element = (T) Enginex.getJsonSerializer().createElementFromType(context);
//        element.fromJson(context);
//        return element;
//    }

//    private JsonObject loadJsonFromJar(String path) {
//        if (!path.startsWith("/")) path = "/" + path;
//        val stream = JavaMod.class.getResourceAsStream(path);
//        if (stream == null)
//            throw new IllegalArgumentException("No resource with path " + path + " found");
//
//        val content = new BufferedReader(new InputStreamReader(stream))
//                .lines().collect(Collectors.joining("\n"));
//
//        return JsonParser.parseString(content).getAsJsonObject();
//    }

}
