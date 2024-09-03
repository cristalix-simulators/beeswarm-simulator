package dev.matswuuu.beeswarm.screen.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.time.Duration;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfirmationScreen extends GuiScreen {

    double animationStep;

    public AmuletConfirmationScreen(String oldName, List<String> oldBuffs,
                                    String newName, List<String> newBuffs) {
        val keepOldButton = new Button(I18N.BEESWARM_AMULET_KEEPOLD, ButtonColor.RED)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        keepOldButton.registerEvent(MouseLeftReleaseEvent.class, event ->
                ModTransferManager.get().send(ModTransferChannel.NEW_AMULET_CONFIRM)
        );
        addAmulet(oldName, oldBuffs)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(keepOldButton);

        val equipNewButton = new Button(I18N.BEESWARM_AMULET_EQUIPNEW, ButtonColor.RED)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        equipNewButton.registerEvent(MouseLeftReleaseEvent.class, event ->
                ModTransferManager.get().send(ModTransferChannel.NEW_AMULET_DECLINE)
        );
        addAmulet(newName, newBuffs)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(equipNewButton);

        val closeTime = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();
        registerEvent(PostTickEvent.class, event -> {
            if (System.currentTimeMillis() >= closeTime) close();
        });
    }

    public CarvedRectangle addAmulet(String amuletName, List<String> buffs) {
        val item = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", amuletName)
                .get();

        val itemRender = new ItemRender(item)
                .setSize(new V3(150, 150))
                .setOriginAndAlign(new V3(0.5, -1));
        itemRender.registerEvent(PreRenderEvent.class, event -> {
            animationStep = animationStep >= Math.pow(Math.PI, 2) ? 1 : animationStep + 0.05;
            itemRender.setPosY(Math.sin(animationStep / 3) * 0.2 * 116);
        });

        val buffsLayout = new VerticalLayout(8)
                .setPos(new V3(0, 8));
        for (var s : buffs) {
            val text = new Text(s).setScale(1.16);
            buffsLayout.addChild(text);
        }

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(228, 342))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(new V3(0.44, 0.5))
                .addChild(itemRender, buffsLayout);

        addChild(backgroundElement);
        return backgroundElement;
    }

}
