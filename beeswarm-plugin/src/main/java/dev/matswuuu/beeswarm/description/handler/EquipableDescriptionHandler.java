package dev.matswuuu.beeswarm.description.handler;

import dev.matswuuu.beeswarm.data.item.equipable.Equipable;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.beeswarm.data.stat.Stative;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipableDescriptionHandler implements DescriptionHandler<Equipable> {

    StatService statService;

    @Override
    public boolean match(Object key) {
        return key instanceof Equipable;
    }

    @Override
    public List<String> getListDescription(Equipable value) {
        if (value instanceof Stative stative) {
            return statService.getCharacteristics(stative.getStats(), true);
        } else {
            return List.of();
        }
    }

}
