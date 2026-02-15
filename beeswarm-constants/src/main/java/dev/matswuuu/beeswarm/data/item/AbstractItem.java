package dev.matswuuu.beeswarm.data.item;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.item.egg.CertainEgg;
import dev.matswuuu.beeswarm.data.item.egg.Egg;
import dev.matswuuu.beeswarm.data.item.equipable.ArmorItem;
import dev.matswuuu.beeswarm.data.item.equipable.Sprinkler;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.DonateBoosterPackItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.StardustItem;
import dev.matswuuu.beeswarm.data.item.jelly.Jelly;
import dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier;
import dev.matswuuu.beeswarm.data.item.treat.Treat;
import dev.matswuuu.beeswarm.data.item.usable.*;
import dev.matswuuu.beeswarm.data.item.usable.field.DiceItem;
import dev.matswuuu.beeswarm.data.item.usable.field.Glitter;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.LootboxItem;
import dev.matswuuu.beeswarm.data.item.usable.lootbox.ModifierLootboxItem;
import dev.matswuuu.beeswarm.data.Describable;
import dev.matswuuu.beeswarm.util.TypableObject;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractItem implements TypableObject, Describable {

    public static final long MAX = Long.MAX_VALUE - 2_0000_000_000L;
    public static final Map<String, Class<?>> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("inventory", InventoryItem.class);
        TYPE_MAP.put("treat", Treat.class);
        TYPE_MAP.put("jelly", Jelly.class);
        TYPE_MAP.put("egg", Egg.class);
        TYPE_MAP.put("certain-egg", CertainEgg.class);
        TYPE_MAP.put("stardust", StardustItem.class);
        TYPE_MAP.put("donate-booster", DonateBoosterItem.class);
        TYPE_MAP.put("donate-booster-pack", DonateBoosterPackItem.class);
        TYPE_MAP.put("stat-booster", StatBoosterItem.class);
        TYPE_MAP.put("dice", DiceItem.class);
        TYPE_MAP.put("glitter", Glitter.class);
        TYPE_MAP.put("night-bell", NightBell.class);
        TYPE_MAP.put("micro-converter", MicroConverter.class);
        TYPE_MAP.put("magic-bean", MagicBean.class);
//        TYPE_MAP.put("jelly-beans", JellyBeans.class);
        TYPE_MAP.put("gumdrops", Gumdrops.class);
        TYPE_MAP.put("tool", Tool.class);
        TYPE_MAP.put("sprinkler", Sprinkler.class);
        TYPE_MAP.put("armor", ArmorItem.class);
        TYPE_MAP.put("stat-modifier", StatItemModifier.class);
        TYPE_MAP.put("lootbox", LootboxItem.class);
        TYPE_MAP.put("lootbox-modifier", ModifierLootboxItem.class);
        TYPE_MAP.put("amulet", Amulet.class);
    }

    String name;
    String texture;
    String localizedName;
    String description;
    List<List<String>> characteristics = Collections.emptyList();
    long amount;

    public static String getType(Class<?> itemClass) {
        return AbstractItem.TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(itemClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("No item for %s", itemClass)))
                .getKey();
    }

    @Override
    public Class<?> getObjectClass(String objectType) {
        return TYPE_MAP.getOrDefault(objectType, UndefinedItem.class);
    }

    @Override
    public String getObjectType(Class<?> objectClass) {
        return getType(objectClass);
    }

    @Override
    public String getClassifier() {
        return "item";
    }

    @Override
    public String getLocalizedName() {
        return localizedName == null ? String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name) : localizedName;
    }

    @Override
    public String getDescription() {
        return description == null ? String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, name) : description;
    }

    @Override
    public List<List<String>> getCharacteristics() {
        return characteristics;
    }

    public String getTexture() {
        return texture == null ? name : texture;
    }

}
