package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.bee.BeeColor;
import dev.matswuuu.beeswarm.data.bee.BeeData;
import dev.matswuuu.beeswarm.data.bee.BeeRarity;
import dev.matswuuu.beeswarm.data.bee.BeeTypeData;
import dev.matswuuu.beeswarm.data.item.ItemData;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.hive.slot.payload.HiveSlotMenuOpenPayload;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.base.egg.Egg;
import dev.matswuuu.beeswarm.item.base.egg.certain.CertainEgg;
import dev.matswuuu.beeswarm.item.base.jelly.Jelly;
import dev.matswuuu.beeswarm.item.base.treat.Treat;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotMenu {

    DescriptionService descriptionService;
    MessageService messageService;

    private static final Set<Class<?>> EMPTY_ITEM_CLASSES = Set.of(
            Egg.class,
            CertainEgg.class
    );
    private static final Set<Class<?>> ITEM_CLASSES = Set.of(
            Egg.class,
            CertainEgg.class,
            Jelly.class,
            Treat.class
    );

    public void open(User gamePlayer, int beeIndex) {
        var bee = gamePlayer.getBees().get(beeIndex);
        BeeData beeData = null;
        BeeTypeData beeTypeData = null;

        if (bee != null) {
            var beeType = bee.getBeeType();
            beeData = BeeData.builder()
                    .name(beeType.getName())
                    .level(bee.getLevel())
                    .bond(bee.getBond())
                    .gifted(bee.isGifted())
                    .build();
            beeTypeData = BeeTypeData.builder()
                    .name(beeType.getName())
                    .color(BeeColor.valueOf(beeType.getColor().name()))
                    .rarity(BeeRarity.valueOf(beeType.getRarity().name()))
                    .damage(beeType.getDamage())
                    .gatherAmount(beeType.getGatherAmount())
                    .productionAmount(beeType.getProductionAmount())
                    .build();
        }

        var playerItems = new ArrayList<>(gamePlayer.getItems().values());
        playerItems.sort(Comparator.comparing(o -> o.getClass().getName()));

        var classes = bee == null ? EMPTY_ITEM_CLASSES : ITEM_CLASSES;

        var items = new ArrayList<ItemData>();
        for (var item : playerItems) {
            if (classes.stream().noneMatch(className -> className.isAssignableFrom(item.getClass()))) continue;

            var itemName = item.getName();
            var itemData = ItemData.builder()
                    .name(itemName)
                    .description(String.format(I18NPattern.ITEM_DESCRIPTION_PATTERN, itemName))
                    .characteristics(descriptionService.getListJsonDescription(itemName))
                    .amount(item.getAmount())
                    .category(((InventoryItem) item).getCategory())
                    .build();
            items.add(itemData);
        }

        var payload = new HiveSlotMenuOpenPayload(beeIndex, beeData, beeTypeData, items);
        messageService.send(gamePlayer, MessageChannel.HIVE_SLOT_MENU_OPEN, payload);
    }

}
