package dev.matswuuu.beeswarm.mod.amulet.element.confirmation;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.GuiScreenCloseEvent;
import ru.cristalix.enginex.event.input.MouseClickEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.time.Duration;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfirmationScreen extends AnimatedGuiScreen<Container> {

    boolean closed;
    double animationStep;

    public AmuletConfirmationScreen(String oldName, List<Stat> oldBuffs,
                                    String newName, List<Stat> newBuffs) {
        rootElement = new Container()
                .setOriginAndAlign(Relative.CENTER)
                .setSize(new V3(664, 684));
        addChild(rootElement);

        val keepOldButton = new Button(I18N.BEESWARM_AMULET_KEEPOLD, ButtonColor.RED)
                .setPos(new V3(0, 52))
                .setOriginAndAlign(Relative.BOTTOM);
        keepOldButton.registerEvent(MouseClickEvent.class, event -> {
            ModTransferManager.get().send(ModTransferChannel.NEW_AMULET_DECLINE);
            closed = true;
            close();
        });
        val oldAmulet = addAmulet(oldName, oldBuffs)
                .setOriginAndAlign(Relative.LEFT)
                .addChild(keepOldButton);

        val equipNewButton = new Button(I18N.BEESWARM_AMULET_EQUIPNEW, ButtonColor.GREEN)
                .setPos(new V3(0, 52))
                .setOriginAndAlign(Relative.BOTTOM);
        equipNewButton.registerEvent(MouseClickEvent.class, event -> {
            ModTransferManager.get().send(ModTransferChannel.NEW_AMULET_CONFIRM);
            closed = true;
            close();
        });
        val newAmulet = addAmulet(newName, newBuffs)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(equipNewButton);
        val amuletCarvedY = Math.max(oldAmulet.getSize().getY(), newAmulet.getSize().getY());
        oldAmulet.setSizeY(amuletCarvedY);
        newAmulet.setSizeY(amuletCarvedY);

        registerEvent(PreRenderEvent.class, event ->
                animationStep = animationStep >= Math.PI * Math.PI * 2 ? 1 : animationStep + 0.05
        );
        val closeTime = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();
        registerEvent(PostTickEvent.class, event -> {
            if (System.currentTimeMillis() >= closeTime) {
                closed = true;
                close();
            }
        });
    }

    public CarvedRectangle addAmulet(String amuletName, List<Stat> buffs) {
        val item = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", amuletName)
                .get();

        val itemRender = new ItemRender(item)
                .setSize(new V3(150, 150))
                .setOriginAndAlign(new V3(0.5, 0));
        itemRender.registerEvent(PreRenderEvent.class, event ->
                itemRender.setPosY(Math.sin(animationStep / 3) * 0.2 * 100 + 14)
        );

        val buffsLayout = new VerticalLayout(14)
                .setPos(new V3(14, 178));
        for (val s : buffs) {
            val text = new NumericText(s.getI18n())
                    .setLineHeight(16)
                    .setAutoSkip(300)
                    .setScale(1.16);
            buffsLayout.addChild(text);
        }

        val backgroundElement = new CarvedRectangle()
                .setSize(new V3(300, 14 + itemRender.getSize().getY() + 14
                        + buffsLayout.getSize().getY() + 24))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(new V3(0.44, 0.5))
                .addChild(itemRender, buffsLayout);

        rootElement.addChild(backgroundElement);
        return backgroundElement;
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        val focusedElement = Enginex.getInteractionManager().getFocusedElement();
        if (focusedElement != null) focusedElement.keyPress(code);
    }

    @Override
    public void close() {
        if (!closed) return;
        Enginex.getMinecraft().displayScreen(null);
        fireEvent(new GuiScreenCloseEvent(this));
        Enginex.setCurrentScreen(null);
    }

}
