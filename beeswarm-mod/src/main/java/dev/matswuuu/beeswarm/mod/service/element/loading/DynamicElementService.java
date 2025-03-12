package dev.matswuuu.beeswarm.mod.service.element.loading;

import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DynamicElementService {

    Map<String, LoadingElement<?>> loadingElements = new HashMap<>();
    Map<String, UpdatingElement<?>> updatingElements = new HashMap<>();

    public void addLoadingElement(LoadingElement<?> loadingElement) {
        loadingElements.put(loadingElement.getUniqueId(), loadingElement);
    }

    public void addUpdatingElement(UpdatingElement<?> updatingElement) {
        updatingElements.put(updatingElement.getUniqueId(), updatingElement);
    }

    @SuppressWarnings("unchecked")
    public <T> void onLoad(String id, T value) {
        val element = (LoadingElement<T>) loadingElements.remove(id);
        if (element != null) element.onLoad(value);
    }

    @SuppressWarnings("unchecked")
    public <T> void onUpdate(String id, T value) {
        val element = (UpdatingElement<T>) updatingElements.get(id);
        element.onUpdate(value);
    }

    public void removeUpdatingElement(String id) {
        updatingElements.remove(id);
    }

    public void removeUpdatingElement(UpdatingElement<?> updatingElement) {
        removeUpdatingElement(updatingElement.getUniqueId());
    }

}
