package dev.matswuuu.beeswarm.item.inventory.profile;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.payload.item.inventory.ChangeEquipmentPayload;
import dev.matswuuu.beeswarm.payload.item.inventory.OpenEquipmentModalPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EquipmentModal extends GuiModal {

    VerticalLayout rootElement;
    GridLayout itemLayout;
    Text loadingText;

    public EquipmentModal(AbstractGuiScreen screen) {
        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_EQUIPMENT_MODAL_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(360, 16))
                .addChild(title, closeText);

        this.itemLayout = new GridLayout(LayoutPriority.HORIZONTAL)
                .setColumns(5)
                .setSpacing(10);
        this.rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header, itemLayout);

        this.loadingText = new Text("\uF03A")
                .setScale(3)
                .setOriginAndAlign(Relative.CENTER);
        addChild(rootElement, loadingText);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(screen) * (1 - 0.5 * progress)));
    }

    private double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    public void open(EquipmentKey equipmentKey) {
        itemLayout.clearChildren();
        rootElement.setEnabled(false);
        loadingText.setEnabled(true);
        open();

        val payload = new OpenEquipmentModalPayload(equipmentKey);
        MessageService.get().sendJson(MessageChannel.EQUIPMENT_MODAL_OPEN, payload);
    }

    public void setItems(List<EquipableItem> items) {
        itemLayout.clearChildren(); // Prevent from double click
        rootElement.setEnabled(true);
        loadingText.setEnabled(false);

        for (val item : items) {
            val itemStack = ItemBuilder.builder(Item.of(item.getItemId()))
                    .tagInfo("beeswarm", item.getName())
                    .get();
            val itemRender = new ItemRender()
                    .setItem(itemStack)
                    .setSize(new V3(48, 48))
                    .setOriginAndAlign(Relative.CENTER);
            val button = new Button()
                    .setButtonColor(ButtonColor.GRAY_62)
                    .setSize(new V3(64, 64))
                    .addChild(itemRender);

            val localizedName = item.getLocalizedName();
            val characteristics = item.getCharacteristics();
            button.registerEvent(PreRenderEvent.class, event -> {
                if (button.isHover()) {
                    ItemTooltip._update(localizedName, characteristics,
                            I18N.BEESWARM_ELEMENT_SCREEN_INVENTORY_EQUIPMENT_MODAL_EQUIP_ITEM);
                }
            });
            button.registerEvent(ButtonLeftActionEvent.class, event -> {
                val payload = new ChangeEquipmentPayload(item.getName());
                MessageService.get().sendJson(MessageChannel.CHANGE_EQUIPMENT, payload);
                close();
            });

            itemLayout.addChild(button);
        }
    }

}
