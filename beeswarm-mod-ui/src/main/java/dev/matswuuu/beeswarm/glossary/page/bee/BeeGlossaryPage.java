package dev.matswuuu.beeswarm.glossary.page.bee;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.rare.Rarity;
import dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData;
import dev.matswuuu.beeswarm.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.glossary.page.PassiveLayout;
import dev.matswuuu.beeswarm.payload.glossary.GlossaryBeePageLoadPayload;
import dev.matswuuu.beeswarm.util.BeeUtil;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.beeswarm.util.SkullUtil;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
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
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryPage extends AbstractGlossaryPage {

    private static final List<Rarity> RARITIES = Arrays.asList(
            Rarity.COMMON,
            Rarity.RARE,
            Rarity.EPIC,
            Rarity.LEGENDARY,
            Rarity.MYTHIC,
            Rarity.EVENT,
            Rarity.SECRET
    );

    AbstractScrollView<GridLayout, ?> beeScroll;
    Image beeImage;
    Text beeNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    @NonFinal
    Map<String, BeeTypeData> beeTypeMap;

    @NonFinal
    Rarity selectedRarity;

    public BeeGlossaryPage() {
        super("bee", "orange_mark");

        val names = RARITIES.stream()
                .map(Rarity::getLocalizedName)
                .collect(Collectors.toList());
        names.add(0, I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_ALL);
        val rarityDropList = new DropDownList(Palette2.BROWN_MIDDLE, names);

        beeScroll = new VerticalScrollView<>(GridLayout.class)
                .setPos(new V3(0, 38 + 14))
                .setSize(new V3(388, 388 + 10));
        beeScroll.getLayout()
                .setSpacing(14)
                .setRows(-1)
                .setColumns(3);
        beeScroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT);
        beeScroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));
        leftBlock.addChild(rarityDropList, beeScroll);

        rarityDropList.registerEvent(DropDownListSelectEvent.class, event -> {
            val index = event.getIndex();
            selectedRarity = index == 0 ? null : RARITIES.get(index - 1);

            for (val child : beeScroll.getChildren()) {
                val beeData = beeTypeMap.get(child.getId());
                child.setEnabled(selectedRarity == null || beeData.getRarity() == selectedRarity);
            }
            setFirst();
        });
        rarityDropList.setSelected(0, true, true);

        beeImage = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        beeNameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .addFormatter(string -> string.replaceAll("§.", ""))
                .setAutoSkip(200)
                .setScale(1.24)
                .setColor(Palette2.TEXT_GRAY)
                .setPos(new V3(76, 32))
                .setOrigin(Relative.LEFT);

        val beeImageMask = new CarvedRectangle()
                .setColor(Palette.WHITE_0)
                .setOutlineColor(Palette2.BROWN)
                .setSize(new V3(64, 64))
                .addChild(beeImage, beeNameText);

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
                .addChild(beeImageMask, scroll);

        rightBlock.addChild(rightLayout);
    }

    private void setFirst() {
        beeTypeMap.values().stream()
                .filter(v -> selectedRarity == null || v.getRarity() == selectedRarity)
                .findFirst()
                .ifPresent(this::select);
    }

    public void select(BeeTypeData beeData) {
        val beeName = beeData.getName();
        beeScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(beeName, Button.class).setActive(false);

        ImageUtil.setTexture(beeImage, String.format(I18NPattern.BEE_ICON_TEXTURE_PATTERN, beeName));
        beeNameText.setValue(beeData.getLocalizedName());

        val characteristics = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_BEE_HIVE_COLOR,
                beeData.getColor().getLocalizedName(),
                I18N.BEESWARM_BEE_HIVE_RARITY,
                beeData.getRarity().getLocalizedName(),
                I18N.BEESWARM_BEE_HIVE_MAX_DAMAGE,
                BeeUtil.getAmount(1, false, beeData.getDamage(), BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                I18N.BEESWARM_BEE_HIVE_MAX_GATHER_AMOUNT,
                BeeUtil.getAmount(1, false, beeData.getGatherAmount(), BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                I18N.BEESWARM_BEE_HIVE_MAX_PRODUCTION_AMOUNT,
                BeeUtil.getAmount(1, false, beeData.getProductionAmount(), BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED)
        );

        val characteristicsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_CHARACTERISTICS);
        characteristicsLayout.setCharacteristics(characteristics, characteristics.size() > 1);

        val map = new LinkedHashMap<String, String>();
        for (val stat : beeData.getGiftedBonus()) {
            val localizedName = stat.getLocalizedName();
            val formatted = stat.formatValue("", "");
            map.put(localizedName, formatted);
        }
        val giftedBonusLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_GIFTED_BONUS);
        giftedBonusLayout.setCharacteristics(map, characteristics.size() > 1);

        scroll.clearChildren();
        scroll.addChild(characteristicsLayout, giftedBonusLayout);

        val abilities = beeData.getAbilities();
        if (!abilities.isEmpty()) {
            val abilitiesLayout = new AbilityLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_ABILITIES);
            abilitiesLayout.setAbilities(abilities);
            scroll.addChild(abilitiesLayout);
        }

        val passives = beeData.getPassives();
        if (!passives.isEmpty()) {
            val passivesLayout = new PassiveLayout();
            passivesLayout.setPassives(passives);
            scroll.addChild(passivesLayout);
        }
    }

    @Override
    public void load(JsonObject jsonObject) {
        val payload = JsonUtils.GSON.fromJson(jsonObject, GlossaryBeePageLoadPayload.class);
        this.beeTypeMap = payload.getBeeTypeMap();

        for (val beeTypeData : beeTypeMap.values()) {
            val beeName = beeTypeData.getName();
            val skull = SkullUtil.createSkullWithSkin(
                    String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, beeName));
            val itemRender = new ItemRender(skull)
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);

            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(beeName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> select(beeTypeData));
            beeScroll.addChild(button);
        }

        setFirst();
    }

    @Override
    public void select(String key) {
        if (beeTypeMap != null) select(beeTypeMap.get(key));
    }

}
