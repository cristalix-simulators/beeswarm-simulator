package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.utils.IndexedHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.i18n.I18n;

import java.util.List;

@Configuration
public class CertainEggConfiguration {

    @Autowired
    public void createCertainEggs(List<BeeType> beeTypes, IndexedHashMap<String, AbstractItem> itemMap) {
       beeTypes.stream().map(type -> {
            var name = "certain_egg_" + type.getName();
            var description = I18n.of("beeswarm.item.egg.certainegg.description", type.getLocalizedName());

            return new CertainEgg(name, description, type);
        }).forEach(v -> itemMap.put(v.getName(), v));
    }

}
