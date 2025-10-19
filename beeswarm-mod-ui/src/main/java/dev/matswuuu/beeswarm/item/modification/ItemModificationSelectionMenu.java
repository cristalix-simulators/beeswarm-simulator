package dev.matswuuu.beeswarm.item.modification;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.payload.item.modifier.RequestOpenModificationMenuPayload;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import dev.matswuuu.beeswarm.util.CooldownUtil;
import dev.matswuuu.beeswarm.util.TutorialId;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;
import lombok.var;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class ItemModificationSelectionMenu extends GuiScreenResize<VerticalLayout> {

    private static final Set<EquipmentKey> PARTS = EnumSet.of(
            EquipmentKey.HAT,
            EquipmentKey.BAG,
            EquipmentKey.BELT,
            EquipmentKey.BOOTS,
            EquipmentKey.TOOL,
            EquipmentKey.SPRINKLER
    );

    public ItemModificationSelectionMenu(Map<EquipmentKey, EquipableItem> equipmentMap) {
        super(new VerticalLayout());

        val titleText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SELECTION_TITLE)
                .setScale(1.24);
        val itemLayout = new HorizontalLayout()
                .setSpacing(14);

        var tutorial = TutorialService.get().hasRead(TutorialId.ITEM_MODIFICATION);
        for (val part : PARTS) {
            val item = equipmentMap.get(part);
            if (item == null) {
                val element = getUnavailableElement(part);
                itemLayout.addChild(element);
            } else {
                val element = getAvailableElement(item);
                element.setActive(!tutorial);
                if (!tutorial) tutorial = true;
                itemLayout.addChild(element);
            }
        }

        getRootElement()
                .setSpacing(24)
                .addChild(titleText, itemLayout);

        setOpenAnimation(true);
        setCloseAnimation(true);
    }

    private TutorialHintElement getAvailableElement(EquipableItem item) {
        val itemStack = ItemBuilder.builder(Item.of(item.getItemId()))
                .tagInfo("beeswarm", item.getName())
                .get();
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(64, 64))
                .setOriginAndAlign(Relative.CENTER);

        val button = new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setSize(new V3(92, 92))
                .addChild(itemRender);
        button.registerEvent(PreRenderEvent.class, event -> {
            if (button.isHover()) {
                ItemTooltip.update(item);
            }
        });
        button.registerEvent(ButtonLeftActionEvent.class, event ->
            CooldownUtil.execute("open-modification-menu", () -> {
                val payload = new RequestOpenModificationMenuPayload(item.getPart());
                MessageService.get().sendJson(MessageChannel.REQUEST_OPEN_ITEM_MODIFICATION_MENU, payload);
            }, 1_000)
        );

        return new TutorialHintElement(button)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_SELECTION_HINT_1)
                .setTextOriginAndAlign(Relative.TOP, Relative.BOTTOM);
    }

    private Button getUnavailableElement(EquipmentKey part) {
        val image = new Image(part.name())
                .setGrayScale(true)
                .setSize(new V3(64, 64))
                .setOriginAndAlign(Relative.CENTER);
        return new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setSize(new V3(92, 92))
                .addChild(image)
                .setActive(false);
    }

}
