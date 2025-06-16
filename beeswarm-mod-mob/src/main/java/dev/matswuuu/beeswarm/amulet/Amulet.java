package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.Restorable;
import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;
import gg.cristalix.i18n.I18n;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractArmorStandEntity<Amulet> implements Restorable {

    private static final String DATE_FORMAT = "yyyy-MM-dd hh:mm:ss";

    String type;
    String name;

    @Override
    public void restore(String worldName) {
        create();
    }

}
