package dev.matswuuu.beeswarm.description;

import dev.matswuuu.beeswarm.description.handler.DescriptionHandler;
import dev.matswuuu.beeswarm.description.handler.EmptyDescriptionHandler;
import dev.matswuuu.beeswarm.description.handler.JsonDescriptionHandler;
import dev.matswuuu.beeswarm.service.json.JsonService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DescriptionService {

    Collection<DescriptionHandler<?>> handlers;
    JsonService jsonService;

    private DescriptionHandler<?> getHandler(Object key) {
        String jsonKey = null;
        if (key instanceof String string) {
            jsonKey = jsonService.getJsonClass(string).getName();
        }

        for (var handler : handlers) {
            if (handler.match(key)) return handler;
            else if (jsonKey != null && handler.match(jsonKey)) return handler;
        }

        return new EmptyDescriptionHandler();
    }

    public String getJsonDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        var handler = (JsonDescriptionHandler) getHandler(jsonKey);
        return handler.getDescription(json);
    }

    public List<String> getListJsonDescription(String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        var handler = (JsonDescriptionHandler) getHandler(jsonKey);
        return handler.getListDescription(json);
    }

    @SuppressWarnings("unchecked")
    public <S> String getDescription(S value) {
        var handler = (DescriptionHandler<S>) getHandler(value);
        return handler.getDescription(value);
    }

    @SuppressWarnings("unchecked")
    public <S> String getDescription(Object key, S value) {
        var handler = (DescriptionHandler<S>) getHandler(key);
        return handler.getDescription(value);
    }

    @SuppressWarnings("unchecked")
    public <S> List<String> getListDescription(S value) {
        var handler = (DescriptionHandler<S>) getHandler(value);
        return handler.getListDescription(value);
    }

    @SuppressWarnings("unchecked")
    public <S> List<String> getListDescription(Object key, S value) {
        var handler = (DescriptionHandler<S>) getHandler(key);
        return handler.getListDescription(value);
    }

}
