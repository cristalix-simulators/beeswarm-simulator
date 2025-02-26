package dev.matswuuu.beeswarm.mod.screen.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.Rectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotScreenManager implements Manager {

    ItemService itemService;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_SLOT_EMPTY_SCREEN_OPEN,
                this::openEmptyScreen
        );
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_SLOT_SCREEN_OPEN,
                HiveSlotScreen.class, this::openBeeScreen
        );
    }

    public Rectangle createDescription(String text, Object value, int index) {
        val leftText = new Text(text)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new Text(String.valueOf(value))
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);
        return new Rectangle()
                .setColor((index % 2 == 0 ? Palette.GREY_MIDDLE : Palette.GREY_DARK).alpha(0.62))
                .setSize(new V3(406, 32))
                .addChild(leftText, rightText);
    }

    private void openEmptyScreen(AdvancedByteBuf data) {
        var i = 0;
        List<Rectangle> descriptionElements = CollectionUtils.listOf(
                createDescription(I18N.BEESWARM_BEE_HIVE_COLOR, "?", i++),
                createDescription(I18N.BEESWARM_BEE_HIVE_RARITY, "?", i++),
                createDescription(I18n.of(I18N.BEESWARM_BEE_HIVE_DAMAGE, 0, 0), 0, i++),
                createDescription(I18n.of(I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT, 0, 0), 0, i++),
                createDescription(I18n.of(I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT, 0, 0), 0, i++),
                createDescription(I18N.BEESWARM_BEE_HIVE_GIFTED, "?", i)
        );

//        new HiveSlotScreen(
//                data.readInt(),
//                BeeRarity.NONE,
//                data.readItem(),
//                "???",
//                0,
//                0,
//                0,
//                descriptionElements
//        ).open(itemService.getItems(InventoryItem.Type.EGG));
    }

    private void openBeeScreen(HiveSlotScreen screen) {
//        val items = itemService.getItems(InventoryItem.Type.EGG,
//                InventoryItem.Type.JELLY, InventoryItem.Type.TREAT);
//        screen.open(items);
    }

}
