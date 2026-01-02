package dev.matswuuu.beeswarm.amulet.stash;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.payload.amulet.stash.ChangeAmuletPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletSelectionModal extends GuiModal {

    HorizontalLayout rootElement;

    public AmuletSelectionModal(AbstractGuiScreen screen) {
        rootElement = new HorizontalLayout()
                .setSpacing(28)
                .setOriginAndAlign(Relative.CENTER);
        addChild(rootElement);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    private VerticalLayout getAmuletElement(Amulet amulet, int maxStats) {
        val itemStack = ItemBuilder.builder(Item.of(amulet.getItemId()))
                .tagInfo("beeswarm", amulet.getName())
                .get();
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(64, 64));
        val itemLayout = new VerticalLayout()
                .setInset(8)
                .setOutlineColor(Palette.getOutlineColor(Palette.GRAY_DARK_62))
                .addChild(itemRender);

        val nameText = new Text(amulet.getLocalizedName())
                .setAutoSkip(350);
        val headerLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(itemLayout, nameText);

        val stats = amulet.getStats();
        val statsScroll = new VerticalScrollView<>(VerticalLayout.class)
                .setSize(new V3(422, Math.min(5, maxStats) * 32))
                .addChild(StatsMask.getStatElements(stats, 0));
        statsScroll.getLayout()
                .setSpacing(0);
        statsScroll.getHandle()
                .setColor(Palette.GREY_62);
        statsScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        val scrollContainer = new Container()
                .setSize(statsScroll.getSize().add(new V3(14, 0)))
                .addChild(statsScroll);

        return new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(headerLayout, scrollContainer);
    }

    public void open(Amulet oldAmulet, Amulet newAmulet) {
        val maxStats = Math.max(oldAmulet.getStats().size(), newAmulet.getStats().size());

        val cancelButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_STASH_MODAL_KEEP_OLD)
                .setButtonColor(ButtonColor.RED);
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        val oldElement = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(getAmuletElement(oldAmulet, maxStats), cancelButton);

        val equipButton = new Button(I18N.BEESWARM_ELEMENT_SCREEN_AMULET_STASH_MODAL_EQUIP_NEW)
                .setButtonColor(ButtonColor.GREEN);
        equipButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new ChangeAmuletPayload(newAmulet.getGroup());
            MessageService.get().sendJson(MessageChannel.AMULET_CHANGE, payload);
            Enginex.getCurrentScreen().close();
        });

        val newElement = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(getAmuletElement(newAmulet, maxStats), equipButton);

        val size = equipButton.getSize().getX() > cancelButton.getSize().getX() ?
                equipButton.getSize() :  cancelButton.getSize();
        equipButton.setSize(size);
        cancelButton.setSize(size);

        rootElement.clearChildren();
        rootElement.addChild(oldElement, newElement);
        open();
    }

}
