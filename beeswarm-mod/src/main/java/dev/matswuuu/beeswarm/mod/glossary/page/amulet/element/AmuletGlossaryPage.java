package dev.matswuuu.beeswarm.mod.glossary.page.amulet.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.carved.button.OutlineButton;
import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.mod.glossary.page.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.util.*;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.scrollview.AbstractScrollView;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.Rectangle;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletGlossaryPage extends AbstractGlossaryPage {

    private static final String ALL = "all";

    Map<String, AmuletDefinition> amuletMap = new HashMap<>();
    Map<String, Boolean> elementMap = new HashMap<>();
    List<String> types = CollectionUtils.listOf(ALL);

    DropDownList typeDropDown;
    AbstractScrollView<GridLayout, ?> amuletScroll;
    ItemRender amuletRender;
    Text amuletNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    public AmuletGlossaryPage() {
        super("amulet", "purple_mark");

        typeDropDown = new DropDownList(Palette2.BROWN_MIDDLE, "", "");

        amuletScroll = new VerticalScrollView<>(GridLayout.class)
                .setPos(new V3(0, 38 + 14))
                .setSize(new V3(388, 388 + 10));
        amuletScroll.getLayout()
                .setSpacing(14)
                .setRows(-1)
                .setColumns(3);
        amuletScroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        amuletScroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));
        leftBlock.addChild(typeDropDown, amuletScroll);

        typeDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            val type = types.get(event.getIndex());

            for (val child : amuletScroll.getChildren()) {
                val amuletName = child.getId();
                val amuletDefinition = amuletMap.get(amuletName);

                boolean enabled;
                if (type.equals(ALL)) {
                    enabled = true;
                } else {
                    enabled = amuletDefinition.getType().equals(type);
                }

                child.setEnabled(enabled);
                elementMap.put(amuletName, enabled);
            }

            setFirst();
        });
        typeDropDown.setSelected(typeDropDown.getElements().length - 1);

        amuletRender = new ItemRender()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        amuletNameText = new Text()
                .setAutoSkip(200)
                .setScale(1.24)
                .setColor(Palette2.TEXT_GRAY)
                .setPos(new V3(76, 32))
                .setOrigin(Relative.LEFT);

        val amuletImageMask = new CarvedRectangle()
                .setColor(Palette.WHITE_0)
                .setOutlineColor(Palette2.BROWN)
                .setSize(new V3(64, 64))
                .addChild(amuletRender, amuletNameText);

        scroll = new VerticalScrollView<>(VerticalLayout.class)
                .setDisableBarOnInactive(true)
                .setSize(new V3(402, 344));
        scroll.getLayout()
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        scroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));

        val rightLayout = new VerticalLayout(14)
                .addChild(amuletImageMask, scroll);

        rightBlock.addChild(rightLayout);
    }

    private void setFirst() {
        amuletMap.values().stream()
                .filter(v -> elementMap.get(v.getName()))
                .findFirst()
                .map(AmuletDefinition::getName)
                .ifPresent(this::trySelect);
    }

    @Override
    public void preload(ByteBufReadContext context, AdvancedByteBuf data) {
        while (data.isReadable()) {
            val amuletType = data.readString();
            val amuletName = data.readString();
            val amuletDefinition = new AmuletDefinition(amuletType, amuletName, new ArrayList<>());

            val itemRender = new ItemRender(amuletDefinition.getItemStack())
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);
            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(amuletName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> trySelect(amuletName));

            addElement(amuletName);
            if (!types.contains(amuletType)) types.add(amuletType);
            amuletScroll.addChild(button);
            amuletMap.put(amuletName, amuletDefinition);
            elementMap.put(amuletName, true);
        }

        val localizedTypes = types.stream()
                .map(type -> String.format(I18NPattern.AMULET_TYPE_LOCALIZED_NAME, type.toLowerCase()))
                .toArray(String[]::new);
        typeDropDown.setElements(localizedTypes);
    }

    @Override
    public void load(ByteBufReadContext context, String key, AdvancedByteBuf data) {
        val amuletDefinition = context.read(data, AmuletDefinition.class);
        amuletMap.put(key, amuletDefinition);
    }

    @Override
    public void select(String key) {
        val amuletDefinition = amuletMap.get(key);
        val amuletName = amuletDefinition.getName();
        amuletScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(amuletName, Button.class).setActive(false);

        amuletRender.setItem(amuletDefinition.getItemStack());
        amuletNameText.setValue(amuletDefinition.getLocalizedName());

        val buffsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_BUFFS);
        for (val buff : amuletDefinition.getBuffs()) {
            val minStat = buff.getMinStat();
            val minValue = minStat.getValue();
            val maxStat = buff.getMaxStat();
            val maxValue = maxStat.getValue();

            if (minValue == maxValue) {
                buffsLayout.addCharacteristic(
                        minStat.getLocalizedName(),
                        minStat.format(minValue, "¨044816", "§4"),
                        true
                );
            } else {
                buffsLayout.addCharacteristic(
                        minStat.getLocalizedName(),
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_FROM_TO,
                                minStat.format(minValue, "¨044816", "§4", "num((%s))"),
                                maxStat.format(maxValue, "¨044816", "§4", "num((%s))")
                        ),
                        true
                );
            }
        }

        scroll.clearChildren();
        scroll.addChild(buffsLayout);
    }

}
