package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.item.modification.ItemModificationMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemModificationSlotElement extends VerticalLayout {

    @Getter
    List<Button> modifierSlots = new ArrayList<>();
    ItemModificationMenu menu;

    public ItemModificationSlotElement(ItemModificationMenu menu) {
        this.menu = menu;

        val modifiableItem = menu.getModifiableItem();
        val tutorialSequence = menu.getTutorialSequence();
        val itemStack = ItemBuilder.builder(Item.of(modifiableItem.getItemId()))
                .tagInfo("beeswarm", modifiableItem.getTexture())
                .get();
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(192, 192));
        val itemLayout2 = new VerticalLayout()
                .setInset(8)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(itemRender)
                .setInteractive(true);
        itemLayout2.registerEvent(PreRenderEvent.class, event -> {
            if (itemLayout2.isHover()) {
                ItemTooltip.update(modifiableItem);
            }
        });

        val modifier1 = getModifierSlot(0);
        val modifier2 = getModifierSlot(1);
        val modifierTutorial = new TutorialHintElement(modifier2)
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_HINT_SLOT)
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP);
        tutorialSequence.addHint(0, modifierTutorial);
        val group1 = new HorizontalLayout()
                .setSpacing(20)
                .addChild(modifier1, modifierTutorial);

        val modifier3 = getModifierSlot(2);
        val modifier4 = getModifierSlot(3);
        val group2 = new HorizontalLayout()
                .setSpacing(20)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(modifier3, itemLayout2, modifier4);

        val modifier5 = getModifierSlot(4);
        val modifier6 = getModifierSlot(5);
        val donateModifier = getModifierSlot(6)
                .setButtonColor(ButtonColor.ORANGE_62);
        if (!menu.isHasDonateSlot()) {
            donateModifier.setTooltip(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_BUY_ADDITIONAL_SLOT);
            donateModifier.registerEvent(MouseLeftClickEvent.class, event -> CommandUtils.sendCommand("donate"));
        }

        val group3 = new HorizontalLayout()
                .setSpacing(20)
                .addChild(modifier5, donateModifier, modifier6);
        Collections.addAll(modifierSlots, modifier1, modifier2, modifier3, modifier4, modifier5, modifier6, donateModifier);

        setSpacing(20);
        setOriginAndAlign(Relative.CENTER);
        addChild(group1, group2, group3);
    }

    private Button getModifierSlot(int index) {
        val modifiableItem = menu.getModifiableItem();
        val image = new Image()
                .setId("item-image")
                .setSize(new V3(116, 116))
                .setOriginAndAlign(Relative.CENTER);
        val equippedModifier = modifiableItem.getModifiers().get(index);
        if (equippedModifier != null) {
            ImageUtil.setTexture(image, equippedModifier.getTexture());
        }

        val button = new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setId(String.valueOf(index))
                .setSize(new V3(132, 132))
                .addChild(image);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (index != 6 || menu.isHasDonateSlot()) {
                menu.selectSlot(index);
            }
        });

        return button;
    }

}
