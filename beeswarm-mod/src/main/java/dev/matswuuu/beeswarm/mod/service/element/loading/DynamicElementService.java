package dev.matswuuu.beeswarm.mod.service.element.loading;

import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DynamicElementService {

    Map<String, LoadingElement> loadingElements = new HashMap<>();
    Map<String, UpdatingElement<?>> updatingElements = new HashMap<>();

    public static DynamicElementService get() {
        return BeanInjector.getInstance().get(DynamicElementService.class);
    }

    public void addLoadingElement(LoadingElement loadingElement) {
        loadingElements.put(loadingElement.getUniqueId(), loadingElement);
    }

    public void addUpdatingElement(UpdatingElement<?> updatingElement) {
        updatingElements.put(updatingElement.getUniqueId(), updatingElement);
    }

    @SuppressWarnings("unchecked")
    public <T extends LoadingElement> T getLoadingElement(String id) {
        return (T) loadingElements.remove(id);
    }

    @SuppressWarnings("unchecked")
    public <T> UpdatingElement<T> onUpdate(String id, T value) {
        val element = (UpdatingElement<T>) updatingElements.get(id);
        element.onUpdate(value);
        return element;
    }

    public void removeUpdatingElement(String id) {
        updatingElements.remove(id);
    }

    public void removeUpdatingElement(UpdatingElement<?> updatingElement) {
        removeUpdatingElement(updatingElement.getUniqueId());
    }

}
