package dev.matswuuu.beeswarm.amulet.remove;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.payload.amulet.remove.ChangeAmuletsPayload;
import dev.matswuuu.beeswarm.payload.item.change.ChangeModifiersPayload;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletChangeMenu extends GuiScreenResize<VerticalLayout> {

    List<Amulet> selectedAmulets = new ArrayList<>();
    @Getter
    List<Amulet> amulets;
    Map<String, Collection<AbstractItem>> rewards;

    VerticalScrollView<GridLayout> itemScroll;
    HorizontalLayout outputLayout;
    Text outputText;
    Text hintText;
    Button confirmButton;

    public AmuletChangeMenu(List<Amulet> amulets,
                            Map<String, Collection<AbstractItem>> rewards) {
        super(new VerticalLayout());
        this.amulets = amulets;
        this.rewards = rewards;

        val title = new Text("Сдача амулетов");
        val header = new Container()
                .addChild(title);

        itemScroll = new VerticalScrollView<>(GridLayout.class);
        val itemLayout = itemScroll.getLayout()
                .setColumns(5)
                .setRows(3)
                .setSpacing(14);
        val x = itemLayout.getColumns() * 96 + (itemLayout.getColumns() - 1) * 14;
        header.setSize(new V3(x + 14, 16));
        itemScroll.setSize(new V3(
                x,
                itemLayout.getRows() * 128 + (itemLayout.getRows() - 1) * 14
        ));
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        for (val amulet : amulets) {
            val element = getAmuletElement(amulet);
            itemScroll.addChild(element);
        }
        val scrollWrapper = new Container()
                .setSize(itemScroll.getSize().add(new V3(14, 0)))
                .addChild(itemScroll);

        outputText = new Text(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_OUTPUT_TEXT);
        hintText = new Text("Выберите амулеты, которые хотите сдлать")
                .setAutoSkip(x / 1.5)
                .setOriginAndAlign(Relative.CENTER);
        outputLayout = new HorizontalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        val outputContainer = new Container()
                .setSize(new V3(x, 16 + 8 + 78))
                .addChild(outputText, hintText, outputLayout);

        confirmButton = new Button()
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_CONFIRM)
                .setButtonColor(ButtonColor.GREEN);
        confirmButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val names = selectedAmulets.stream()
                    .map(AbstractItem::getName)
                    .collect(Collectors.toList());
            val payload = new ChangeAmuletsPayload(names);
            MessageService.get().sendJson(MessageChannel.AMULET_REMOVE, payload);
            close();
        });
        val cancelButton = new Button()
                .setText(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_CANCEL)
                .setButtonColor(ButtonColor.RED);
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        val buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(confirmButton, cancelButton);

        val buttonX = (x + 14) / 2D - 10;
        confirmButton.setSize(new V3(buttonX, 38));
        cancelButton.setSize(new V3(buttonX, 38));

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(header, scrollWrapper, outputContainer, buttonLayout);
        updateOutput();
    }

    private AmuletElement getAmuletElement(Amulet amulet) {
        val element = new AmuletElement(amulet);
        element.registerEvent(MouseClickEvent.class, event -> {
            Animation.stop(genericThis, "interactive");
            Animation.stop(genericThis, "change_color");

            val selected = element.isActive();
            if (selected) {
                element.setActiveInstant(false);
                selectedAmulets.add(amulet);
            } else {
                element.setActiveInstant(true);
                selectedAmulets.remove(amulet);
            }

            updateOutput();
        });
        element.registerEvent(HoverEvent.class, event -> {
            if (!event.isHover()) return;
            if (!Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) return;
            if (!Mouse.isButtonDown(0)) return;

            Animation.stop(genericThis, "interactive");
            Animation.stop(genericThis, "change_color");

            element.setActiveInstant(false);
            selectedAmulets.add(amulet);

            updateOutput();
        });
        return element;
    }

    private void updateOutput() {
        outputLayout.clearChildren();

        val hasSelected = !selectedAmulets.isEmpty();
        outputText.setEnabled(hasSelected);
        hintText.setEnabled(!hasSelected);
        confirmButton.setActiveInstant(hasSelected);

        if (hasSelected) {
            val itemMap = new HashMap<String, AbstractItem>();
            val rewardMap = new HashMap<String, Long>();
            for (val amulet : selectedAmulets) {
                val items = rewards.get(amulet.getId());
                for (val item : items) {
                    itemMap.put(item.getName(), item);
                    rewardMap.merge(item.getName(), item.getAmount(), Long::sum);
                }
            }

            for (val e : rewardMap.entrySet()) {
                val item = itemMap.get(e.getKey());
                val value = e.getValue();

                val element = new ItemElement(item);
                element.setAmount(value);
                outputLayout.addChild(element);
            }
        }
    }

}
