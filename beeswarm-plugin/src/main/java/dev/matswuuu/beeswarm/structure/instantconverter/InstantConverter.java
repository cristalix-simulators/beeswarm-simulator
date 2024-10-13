package dev.matswuuu.beeswarm.structure.instantconverter;

import com.fasterxml.jackson.annotation.JsonCreator;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.structure.Structure;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.bukkit.Location;

import java.util.concurrent.TimeUnit;

public class InstantConverter extends Structure {

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public InstantConverter(String id, Location location) {
        super("instant-converter",
                id,
                I18n.of(I18N.BEESWARM_STRUCTURE_ANSWER_USE_FOR, ItemUtil.getLocalizedName(ItemName.TICKET), 1),
                location,
                TimeUnit.MINUTES.toMillis(15)
        );
    }

}
