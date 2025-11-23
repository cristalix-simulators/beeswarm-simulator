package dev.matswuuu.beeswarm.item.change;

import com.google.common.collect.Sets;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.element.CloseText;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModifierChangeSettingsModal extends GuiModal {

    private static final List<ModifierRarity> RARITIES = Arrays.asList(
            ModifierRarity.COMMON,
            ModifierRarity.UNCOMMON,
            ModifierRarity.RARE,
            ModifierRarity.EPIC,
            ModifierRarity.LEGENDARY
    );

    ModifierChangeMenu menu;

    Text matchedText;
    CarvedRectangle matchedCarved;

    @NonFinal
    int selectedRarityIndex;

    public ModifierChangeSettingsModal(ModifierChangeMenu menu) {
        this.menu = menu;

        val title = new Text(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_TITLE);
        val closeText = new CloseText(this);
        val header = new Container()
                .addChild(title, closeText);

        val options = new ArrayList<String>();
        for (var i = 0; i < RARITIES.size(); i++) {
            val rarity = RARITIES.get(i);
            val text = i == 0 ?
                    rarity.getLocalizedName() :
                    I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_SETTINGS_MODAL_RARITY_AND_BELOW, rarity.getLocalizedName());
            options.add(text);
        }

        // Settings
        val rarityDropDown = new DropDownList(options)
                .setSize(new V3(258, 38));
        rarityDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            selectedRarityIndex = event.getIndex();
            updateFiltered();
        });
        val rarityLayout = wrapSettings(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_SETTINGS_MODAL_SELECTED_RARITY, rarityDropDown);

        val x = rarityLayout.getSize().getX();
        header.setSize(new V3(x, 16));

        matchedText = new Text()
                .setAutoSkip(x - 28)
                .setPos(new V3(10, 10));
        matchedCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(x, 0))
                .addChild(matchedText);

        val rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header, rarityLayout, matchedCarved);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(menu) * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(getScaleModal(menu) * (1 - 0.5 * progress)));
    }

    private static double getScaleModal(AbstractGuiScreen screen) {
        return screen instanceof GuiScreenResize ? ((GuiScreenResize<?>) screen).getScaleModal() : 1;
    }

    private HorizontalLayout wrapSettings(String text, AbstractElement<?> element) {
        val rarityText = new Text(text);
        return new HorizontalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(rarityText, element);
    }

    @Override
    public void open() {
        super.open();
        updateFiltered();
    }

    private void updateFiltered() {
        val matched = menu.getModifiers().stream()
                .filter(modifier -> RARITIES.indexOf(modifier.getRarity()) <= selectedRarityIndex)
                .collect(Collectors.toSet());
        matchedText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_MODIFIER_CHANGE_SETTINGS_MODAL_MATCHED, matched.size()));
        matchedCarved.setSizeY(matchedText.getLines().length * 24 + 20);

        menu.setSelectedModifiers(matched);
    }

}
