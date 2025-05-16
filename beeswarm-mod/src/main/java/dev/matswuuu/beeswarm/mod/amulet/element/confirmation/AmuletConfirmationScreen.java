package dev.matswuuu.beeswarm.mod.amulet.element.confirmation;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.GuiScreenCloseEvent;
import gg.cristalix.enginex.event.input.MouseClickEvent;
import gg.cristalix.enginex.event.tick.PostTickEvent;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.time.Duration;
import java.util.List;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmuletConfirmationScreen extends AnimatedGuiScreen<Container> {

    boolean closed;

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
            ModTransferManager.get().send(MessageChannel.NEW_AMULET_DECLINE);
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
            ModTransferManager.get().send(MessageChannel.NEW_AMULET_CONFIRM);
            closed = true;
            close();
        });
        val newAmulet = addAmulet(newName, newBuffs)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(equipNewButton);
        val amuletCarvedY = Math.max(oldAmulet.getSize().getY(), newAmulet.getSize().getY());
        oldAmulet.setSizeY(amuletCarvedY);
        newAmulet.setSizeY(amuletCarvedY);

        val closeTime = System.currentTimeMillis() + Duration.ofMinutes(5).toMillis();
        registerEvent(PostTickEvent.class, event -> {
            if (System.currentTimeMillis() >= closeTime) {
                closed = true;
                close();
            }
        });
    }

    public Container addAmulet(String amuletName, List<Stat> buffs) {
        val item = ItemBuilder.builder(Item.of(337))
                .count(1)
                .tagInfo("beeswarm", amuletName)
                .get();

        val itemRender = new ItemRender(item)
                .setSize(new V3(150, 150))
                .setOriginAndAlign(new V3(0.5, 0));

        val buffsLayout = new VerticalLayout()
                .setSpacing(8);
        for (val s : buffs) {
            val text = new Text(s.getI18n());
            text.setLineHeight(16)
                    .setAutoSkip(320)
                    .addFormatter(NumberTextFormatter.numberFormatter(text));
            buffsLayout.addChild(text);
        }

        val layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(new V3(0.44, 0.5))
                .addChild(itemRender, buffsLayout);
        val backgroundElement = new Container()
                .setSize(layout.getSize())
                .addChild(layout);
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
