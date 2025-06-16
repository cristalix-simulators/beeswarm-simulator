package dev.matswuuu.beeswarm.mod.service.stat;

import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.inventory.control.StatScrollView;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatService implements Manager {

    Map<String, StatDefinition> defaultStatMap = new HashMap<>();
    DynamicElementService dynamicElementService;

    public Stat getStat(String name, float value) {
        val statDefinition = defaultStatMap.get(name);
        if (statDefinition == null) {
            throw new IllegalArgumentException("Stat '" + name + "' not found");
        }

        return Stat.builder()
                .name(name)
                .value(value)
                .defaultValue(statDefinition.getDefaultValue())
                .countable(statDefinition.isCountable())
                .build();
    }

    public void setDefaultStatMap(Collection<StatDefinition> definitions) {
        for (val definition : definitions) {
            defaultStatMap.put(definition.getName(), definition);
        }

        dynamicElementService.<StatScrollView>getLoadingElement(StatScrollView.ID).load(definitions);
    }

}
