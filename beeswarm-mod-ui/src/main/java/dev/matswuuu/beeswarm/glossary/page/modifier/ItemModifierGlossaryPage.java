package dev.matswuuu.beeswarm.glossary.page.modifier;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.item.modifier.definition.ItemModifierDefinition;
import dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.glossary.page.PassiveLayout;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryItemModifierPageLoadPayload;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryMobPageLoadPayload;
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
import gg.cristalix.enginex.util.function.TextFormatter;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemModifierGlossaryPage extends AbstractGlossaryPage {

    AbstractScrollView<GridLayout, ?> modifierScroll;

    ItemRender modifierRender;
    Text modifierNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;
    DropDownList rarityDropDown;

    Map<String, Map<ModifierRarity, ItemModifierDefinition>> modifierRarityMap = new HashMap<>();
    @NonFinal
    Collection<? extends ItemModifierDefinition> modifiers;

    @NonFinal
    ItemModifierDefinition currentModifier;
    @NonFinal
    ModifierRarity selectedRarity = ModifierRarity.COMMON;

    public ItemModifierGlossaryPage() {
        super("item-modifier", "light_blue_mark");

        modifierScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(388, 430 + 10));
        modifierScroll.getLayout()
                .setSpacing(14)
                .setRows(-1)
                .setColumns(3);
        modifierScroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        modifierScroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));
        leftBlock.addChild(modifierScroll);

        modifierRender = new ItemRender()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        modifierNameText = new Text()
                .setUpperCase(true)
                .setAutoSkip(200)
                .setScale(1.24)
                .setColor(Palette2.TEXT_GRAY)
                .setPos(new V3(76, 32))
                .setOrigin(Relative.LEFT);

        val modifierImageMask = new CarvedRectangle()
                .setColor(Palette.WHITE_0)
                .setOutlineColor(Palette2.BROWN)
                .setSize(new V3(64, 64))
                .addChild(modifierRender, modifierNameText);

        scroll = new VerticalScrollView<>(VerticalLayout.class)
                .setDisableBarOnInactive(true)
                .setSize(new V3(402, 344));
        scroll.getLayout()
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        scroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));

        rarityDropDown = new DropDownList(Palette2.BROWN_MIDDLE, "")
                .setSize(new V3(402, 38));
        rarityDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            selectedRarity = ModifierRarity.values()[event.getIndex()];
            val selectedModifier = modifierRarityMap.get(currentModifier.getName()).get(selectedRarity);
            select(selectedModifier);
        });

        val rightLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(modifierImageMask, scroll);

        rightBlock.addChild(rightLayout);
    }

    private static ItemStack getItemStack(String amuletName) {
        return ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", amuletName)
                .get();
    }

    private void setFirst() {
        modifiers.stream()
                .filter(itemModifierDefinition -> itemModifierDefinition.getRarity() == selectedRarity)
                .findFirst()
                .ifPresent(this::select);
    }

    @Override
    public void load(JsonObject jsonObject) {
        val payload = JsonUtils.GSON.fromJson(jsonObject, GlossaryItemModifierPageLoadPayload.class);
        this.modifiers = payload.getModifiers();

        val proceededNames = new HashSet<String>();
        for (val modifier : modifiers) {
            val name = modifier.getName();

            modifierRarityMap.computeIfAbsent(name, k -> new HashMap<>()).put(modifier.getRarity(), modifier);

            if (proceededNames.contains(name)) continue;
            proceededNames.add(name);

            val itemRender = new ItemRender(getItemStack(modifier.getTexture()))
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);
            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(name)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> {
                val modifiers = modifierRarityMap.get(modifier.getName());
                var selectedModifier = modifiers.get(selectedRarity);
                if (selectedModifier == null) {
                    selectedRarity = modifiers.keySet().iterator().next();
                    selectedModifier = modifiers.get(selectedRarity);
                }

                select(selectedModifier);
            });

            modifierScroll.addChild(button);
        }

        setFirst();
    }

    private void select(ItemModifierDefinition modifier) {
        this.currentModifier = modifier;

        val modifierName = modifier.getName();
        modifierScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(modifierName, Button.class).setActive(false);

        val rarities = modifierRarityMap.get(modifierName).keySet().stream()
                .sorted(Comparator.comparing(ModifierRarity::ordinal))
                .collect(Collectors.toList());
        val raritiesNames = rarities.stream()
                .map(ModifierRarity::getLocalizedName)
                .toArray(String[]::new);
        rarityDropDown.setElements(raritiesNames);
        rarityDropDown.setSelected(rarities.indexOf(selectedRarity), false);

        modifierRender.setItem(getItemStack(modifier.getTexture()));
        modifierNameText.setValue(modifier.getLocalizedName());
        scroll.clearChildren();
        scroll.addChild(rarityDropDown);

        val passives = modifier.getPassives();
        if (!passives.isEmpty()) {
            val passivesLayout = new PassiveLayout();
            passivesLayout.setPassives(passives);
            scroll.addChild(passivesLayout);
        }

        if (modifier instanceof StatItemModifierDefinition) {
            val statModifier = (StatItemModifierDefinition) modifier;

            val buffsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_BUFFS);
            for (val statRange : statModifier.getStats()) {
                val stat = statRange.getStat();
                val valueRange = statRange.getRange();


                buffsLayout.addCharacteristic(
                        stat.getLocalizedName(),
                        I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_AMULET_FROM_TO,
                                StatFormatter.formatValue(stat, valueRange.getMin(), "¨044816", "§4", "num((%s))"),
                                StatFormatter.formatValue(stat, valueRange.getMax(), "¨044816", "§4", "num((%s))")
                        ),
                        true
                );
            }

            scroll.addChild(buffsLayout);
        }
    }

    @Override
    public void select(String key) {
    }

}
