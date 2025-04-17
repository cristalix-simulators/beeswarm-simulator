package dev.matswuuu.beeswarm.mod.glossary.page.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.Value;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;

import java.util.List;

@Value
public class AmuletDefinition {

    String type;
    String name;
    List<Buff> buffs;

    public ItemStack getItemStack() {
        return ItemBuilder.builder(Item.of(337))
                .tagInfo("beeswarm", name)
                .get();
    }

    public String getLocalizedName() {
        var localizedBeeName = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
        localizedBeeName = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(localizedBeeName);
        localizedBeeName = "§l" + localizedBeeName.replaceAll("§.", "").toUpperCase();
        return localizedBeeName;
    }

    @Value
    public static class Buff {

        Stat minStat;
        Stat maxStat;

    }

}
