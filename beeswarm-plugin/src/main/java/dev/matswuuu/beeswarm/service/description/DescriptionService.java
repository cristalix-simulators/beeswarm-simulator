package dev.matswuuu.beeswarm.service.description;

import dev.matswuuu.beeswarm.handler.description.DescriptionHandler;
import dev.matswuuu.beeswarm.service.json.JsonService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DescriptionService {

    Map<String, DescriptionHandler> handlerMap = new HashMap<>();
    JsonService jsonService;

    @Autowired
    public void setServices(Collection<DescriptionHandler> services) {
        for (var service : services) {
            service.getTargetKeys().forEach(key -> handlerMap.put(key, service));
        }
    }

    private DescriptionHandler getHandler(String jsonKey) {
        var key = jsonService.getJsonClass(jsonKey).getName();
        key = handlerMap.containsKey(key) ? key : "null";
        return handlerMap.get(key);
    }

    public String getDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        return getHandler(jsonKey).getDescription(json);
    }

    public List<String> getListDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        return getHandler(jsonKey).getListDescription(json);
    }

}
