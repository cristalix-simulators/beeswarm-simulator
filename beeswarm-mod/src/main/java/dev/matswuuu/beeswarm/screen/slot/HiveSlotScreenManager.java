package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemManager;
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

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotScreenManager implements Manager {

    ItemManager itemManager;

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
                createDescription("beeswarm.bee.color", "?", i++),
                createDescription("beeswarm.bee.rarity", "?", i++),
                createDescription("beeswarm.bee.damage", 0, i++),
                createDescription("beeswarm.bee.gatheramount", 0, i++),
                createDescription("beeswarm.bee.productionamount", 0, i++),
                createDescription("beeswarm.bee.gifted", "?", i)
        );

        new HiveSlotScreen(
                data.readInt(),
                BeeRarity.NONE,
                data.readItem(),
                "???",
                0,
                0,
                0,
                descriptionElements
        ).open(itemManager.getItems(InventoryItem.Type.EGG));
    }

    private void openBeeScreen(HiveSlotScreen screen) {
        val items = itemManager.getItems(InventoryItem.Type.EGG,
                InventoryItem.Type.JELLY, InventoryItem.Type.TREAT);
        screen.open(items);
    }

}
