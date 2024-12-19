package dev.matswuuu.beeswarm.service.description;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.service.json.JsonService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DescriptionServiceDispatcher {

    Map<String, DescriptionService> serviceMap = new HashMap<>();
    JsonService jsonService;

    @Autowired
    public void setServices(Collection<DescriptionService> services) {
        for (var service : services) {
            service.getTargetKeys().forEach(key -> serviceMap.put(key, service));
        }
    }

    private DescriptionService getService(String jsonKey) {
        var key = jsonService.getJsonClass(jsonKey).getName();
        key = serviceMap.containsKey(key) ? key : "null";
        return serviceMap.get(key);
    }

    public String getDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        return getService(jsonKey).getDescription(json);
    }

    public List<String> getListDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        return getService(jsonKey).getListDescription(json);
    }

}
