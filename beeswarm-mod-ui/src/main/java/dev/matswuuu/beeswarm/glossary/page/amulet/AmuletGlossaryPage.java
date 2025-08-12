package dev.matswuuu.beeswarm.glossary.page.amulet;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.amulet.AmuletDefinitionData;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.glossary.payload.amulet.GlossaryAmuletPageLoadPayload;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.beeswarm.util.StatFormatter;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.AbstractScrollView;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletGlossaryPage extends AbstractGlossaryPage {

    private static final String ALL = "all";

    List<String> types = CollectionUtils.listOf(ALL);

    DropDownList typeDropDown;
    AbstractScrollView<GridLayout, ?> amuletScroll;
    ItemRender amuletRender;
    Text amuletNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    @NonFinal
    Map<String, AmuletDefinitionData> amuletMap;
    @NonFinal
    String selectedType = ALL;

    public AmuletGlossaryPage() {
        super("amulet", "purple_mark");

        typeDropDown = new DropDownList(Palette2.BROWN_MIDDLE, "");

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
            selectedType = types.get(event.getIndex());
            for (val child : amuletScroll.getChildren()) {
                val amuletDefinition = amuletMap.get(child.getId());
                child.setEnabled(selectedType.equals(ALL) || amuletDefinition.getType().equals(selectedType));
            }
            setFirst();
        });
        typeDropDown.setSelected(typeDropDown.getElements().length - 1, true);

        amuletRender = new ItemRender()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        amuletNameText = new Text()
                .setUpperCase(true)
                .setBold(true)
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

    private static ItemStack getItemStack(String amuletName) {
        return ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", amuletName)
                .get();
    }

    private void setFirst() {
        amuletMap.values().stream()
                .filter(v -> selectedType.equals(ALL) || v.getType().equals(selectedType))
                .findFirst()
                .map(AmuletDefinitionData::getName)
                .ifPresent(this::select);
    }

    @Override
    public void load(JsonObject jsonObject) {
        val payload = JsonUtils.GSON.fromJson(jsonObject, GlossaryAmuletPageLoadPayload.class);
        this.amuletMap = payload.getAmuletMap();

        for (val amuletDefinition : amuletMap.values()) {
            val amuletName = amuletDefinition.getName();
            val itemRender = new ItemRender(getItemStack(amuletName))
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);
            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(amuletName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> select(amuletDefinition));

            val amuletType = amuletDefinition.getType();
            if (!types.contains(amuletType)) types.add(amuletType);

            amuletScroll.addChild(button);
            amuletMap.put(amuletName, amuletDefinition);
        }

        val localizedTypes = types.stream()
                .map(type -> String.format(I18NPattern.AMULET_TYPE_LOCALIZED_NAME, type.toLowerCase()))
                .toArray(String[]::new);
        typeDropDown.setElements(localizedTypes);

        setFirst();
    }

    private void select(AmuletDefinitionData amuletDefinition) {
        val amuletName = amuletDefinition.getName();
        amuletScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(amuletName, Button.class).setActive(false);

        amuletRender.setItem(getItemStack(amuletName));
        amuletNameText.setValue(amuletDefinition.getLocalizedName());

        val buffsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_BUFFS);
        for (val buff : amuletDefinition.getBuffs()) {
            val stat = buff.getStat();
            val min = buff.getMin();
            val max = buff.getMax();

            if (min == max) {
                buffsLayout.addCharacteristic(
                        StatFormatter.getLocalizedName(stat),
                        StatFormatter.format(stat, min, "¨044816", "§4", "num(%s)"),
                        true
                );
            } else {
                buffsLayout.addCharacteristic(
                        StatFormatter.getLocalizedName(stat),
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_FROM_TO,
                                StatFormatter.format(stat, min, "¨044816", "§4", "num((%s))"),
                                StatFormatter.format(stat, max, "¨044816", "§4", "num((%s))")
                        ),
                        true
                );
            }
        }

        scroll.clearChildren();
        scroll.addChild(buffsLayout);
    }

    @Override
    public void select(String key) {
        val amuletDefinition = amuletMap.get(key);
        select(amuletDefinition);
    }

}
