package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.entity.amulet.AmuletConfirmationScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class AmuletConfirmationScreenReader implements ByteBufReader<AmuletConfirmationScreen> {

    @Override
    public Class<?> getType() {
        return AmuletConfirmationScreen.class;
    }

    @Override
    public AmuletConfirmationScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val previousName = source.readString();
        val previousLocalizedName = source.readString();
        val previousBuffs = source.readStringList();
        val name = source.readString();
        val localizedName = source.readString();
        val buffs = source.readStringList();

        val screen = new AmuletConfirmationScreen();
        val mustClose = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(4);
        screen.registerEvent(PreTickEvent.class, event -> {
            if (System.currentTimeMillis() >= mustClose) screen.close();
        });

        val keepOldButton = new Button("beeswarm.amulet.keepold", ButtonColor.RED)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        keepOldButton.registerEvent(MouseLeftClickEvent.class, event -> {
            screen.close();
            ModTransferManager.get().send("bss:amulet_decline");
        });
        val leftView = createView(previousName, previousLocalizedName, previousBuffs)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(keepOldButton);

        val equipNewButton = new Button("beeswarm.amulet.equipnew", ButtonColor.GREEN)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.BOTTOM);
        equipNewButton.registerEvent(MouseLeftClickEvent.class, event -> {
            screen.close();
            ModTransferManager.get().send("bss:amulet_confirm");
        });
        val rightView = createView(name, localizedName, buffs)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(equipNewButton);

        return screen.addViews(leftView, rightView);
    }

    private CarvedRectangle createView(String name, String localizedName, List<String> buffs) {
        val label = new Text(localizedName)
                .setLineHeight(22)
                .setAutoSkip(210)
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(0, 40))
                .setOriginAndAlign(Relative.TOP);

        val amulet = new Image(name)
                .setSize(new V3(225, 225))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.CENTER);

        val description = new Text(buffs.toArray(new String[0]))
                .setLineHeight(22)
                .setAutoSkip(240)
                .setPos(new V3(30, 155))
                .setOriginAndAlign(Relative.LEFT);

        return new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(300, 470))
                .addChild(label, amulet, description);
    }

}
