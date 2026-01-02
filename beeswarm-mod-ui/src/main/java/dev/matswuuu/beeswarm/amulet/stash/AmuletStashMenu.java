package dev.matswuuu.beeswarm.amulet.stash;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Map;

public class AmuletStashMenu extends GuiScreenResize<VerticalLayout> {

    public AmuletStashMenu(Map<String, Amulet> currentAmulets,
                           Map<String, Amulet> stashAmulets) {
        super(new VerticalLayout());

        val amuletSelectionModal = new AmuletSelectionModal(this);

        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_STASH_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(490 + 14, 16))
                .addChild(title, closeText);

        val s = new V3(490, 14 + 80 + 10 + 38 + 14);
        if (stashAmulets.isEmpty()) {
            val text = new Text(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_STASH_EMPTY_TEXT)
                    .setAutoSkip(500)
                    .setOriginAndAlign(Relative.CENTER);
            val textContainer = new Container()
                    .setSize(s)
                    .addChild(text);
            rootAddChild(textContainer);
        } else {
            val amuletScroll = new VerticalScrollView<>(GridLayout.class)
                    .setSize(s);
            amuletScroll.getLayout()
                    .setColumns(3)
                    .setSpacing(10);
            amuletScroll.getHandle()
                    .setColor(Palette.GREY_62);
            amuletScroll.getBar()
                    .setColor(Palette.GREY_DARK_62);

            val container = new Container()
                    .setSize(s.add(new V3(14, 0)))
                    .addChild(amuletScroll);
            rootAddChild(container);

            for (val e : stashAmulets.entrySet()) {
                val currentAmulet = currentAmulets.get(e.getKey());
                val newAmulet = e.getValue();
                val element = new AmuletStashElement(currentAmulet, newAmulet, amuletSelectionModal);
                element.setInteractive(true);
                element.registerEvent(PreRenderEvent.class, event -> {
                    if (element.isHover()) {
                        ItemTooltip._update(
                                newAmulet.getLocalizedName(),
                                newAmulet.getCharacteristics(),
                                newAmulet.getDescription()
                        );
                    }
                });
                amuletScroll.addChild(element);
            }
        }

        setOpenAnimation(true);
        setCloseAnimation(true);
        addModal(amuletSelectionModal);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(0, header);
    }

}
