package dev.matswuuu.beeswarm.description.handler;

import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.utils.StatUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EquipableDescriptionHandler implements DescriptionHandler<Equipable> {

    @Override
    public boolean match(Object key) {
        return key instanceof Equipable;
    }

    @Override
    public List<String> getListDescription(Equipable value) {
        if (value instanceof Stative stative) {
            return StatUtil.getLocalized(stative.getStats());
        } else {
            return List.of();
        }
    }

}
