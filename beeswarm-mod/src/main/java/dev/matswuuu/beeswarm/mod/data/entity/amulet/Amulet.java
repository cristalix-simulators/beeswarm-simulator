package dev.matswuuu.beeswarm.mod.data.entity.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.entity.Restorable;
import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.i18n.I18n;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractArmorStandEntity<Amulet>
        implements Restorable, Equipable {

    private static final String DATE_FORMAT = "yyyy-MM-dd hh:mm:ss";

    String type;
    String name;
    long receivedTime;
    List<Stat> stats;
    int level;

    @Setter
    @NonFinal
    Map<String, Long> upgradeItems;

    @NonFinal
    int index;

    @Override
    public String getKey() {
        return String.valueOf(index);
    }

    @Override
    public ItemStack getItemStack() {
        return texture;
    }

    @Override
    public ItemTooltip getTooltip() {
        val zone = ZoneId.of("Europe/Moscow");
        val instant = Instant.ofEpochMilli(receivedTime).atZone(zone);
        val date = Date.from(instant.toInstant());

        val formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        formatter.setTimeZone(TimeZone.getTimeZone(zone));
        val formattedDate = formatter.format(date);

        val description = I18n.of(I18N.BEESWARM_ELEMENT_TOOLTIP_AMULET_TIME_RECEIVED, formattedDate);
        return new ItemTooltip(getLocalizedName(), stats, description);
    }

    public String getLocalizedName() {
        val formatted = String.format(I18NPattern.AMULET_LEVEL_LOCALIZED_NAME, name);
        return I18n.of(formatted, level);
    }

    @Override
    public void restore() {
        create();
    }

}
