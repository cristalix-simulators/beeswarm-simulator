package dev.matswuuu.beeswarm.mod.glossary.page.bee.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.carved.button.OutlineButton;
import dev.matswuuu.beeswarm.mod.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.glossary.page.CharacteristicLayout;
import dev.matswuuu.beeswarm.mod.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.SkullUtil;
import dev.matswuuu.beeswarm.util.BeeUtil;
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

import java.util.*;
import java.util.stream.Collectors;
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
public class BeeGlossaryPage extends AbstractGlossaryPage {

    public static final String NAME = "bee";

    Map<String, BeeData> beeDataMap = new HashMap<>();

    AbstractScrollView<GridLayout, ?> beeScroll;
    Image beeImage;
    Text beeNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    public BeeGlossaryPage() {
        super("bee", "orange_mark");

        val names = Arrays.stream(BeeRarity.values())
                .map(BeeRarity::getLocalizedName)
                .collect(Collectors.toList());
        val rarityDropDown = new DropDownList(Palette2.BROWN_MIDDLE, names);

        beeScroll = new VerticalScrollView<>(GridLayout.class)
                .setPos(new V3(0, 38 + 14))
                .setSize(new V3(388, 388 + 10));
        beeScroll.getLayout()
                .setSpacing(14)
                .setRows(-1)
                .setColumns(3);
        beeScroll.getHandle()
                .setColor(Palette2.BROWN_LIGHT.alpha(0.62));
        beeScroll.getBar()
                .setColor(Palette2.BROWN_DARK.alpha(0.62));
        leftBlock.addChild(rarityDropDown, beeScroll);

        rarityDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
            val index = event.getIndex();

            for (val child : beeScroll.getChildren()) {
                val beeData = beeDataMap.get(child.getId());

                boolean enabled;
                if (index == BeeRarity.NONE.ordinal()) {
                    enabled = true;
                } else {
                    enabled = beeData.getRarity().ordinal() == index;
                }

                child.setEnabled(enabled);
                beeData.setEnabled(enabled);
            }

            setFirst();
        });
        rarityDropDown.setSelected(rarityDropDown.getElements().length - 1);

        beeImage = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        beeNameText = new Text()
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
        beeDataMap.values().stream()
                .filter(BeeData::isEnabled)
                .findFirst()
                .map(BeeData::getName)
                .ifPresent(this::trySelect);
    }

    @Override
    public void preload(ByteBufReadContext context, AdvancedByteBuf data) {
        while (data.isReadable()) {
            val beeName = data.readString();
            val rarity = BeeRarity.valueOf(data.readString());

            val beeData = BeeData.builder()
                    .name(beeName)
                    .rarity(rarity)
                    .build();
            beeDataMap.put(beeName, beeData);

            val skull = SkullUtil.createSkullWithSkin(
                    String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, beeName));
            val itemRender = new ItemRender(skull)
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);

            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(beeName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> trySelect(beeName));

            addElement(beeName);
            beeScroll.addChild(button);
        }

        setFirst();
    }

    @Override
    public void load(ByteBufReadContext context, String key, AdvancedByteBuf data) {
        val beeData = context.read(data, BeeData.class);
        beeDataMap.put(key, beeData);
    }

    public void select(BeeData beeData) {
        val beeName = beeData.getName();
        beeScroll.getChildren().forEach(child -> ((Button) child).setActive(true));
        getElementById(beeName, Button.class).setActive(false);

        beeImage.setTexture(beeData.getIcon());
        beeNameText.setValue(beeData.getLocalizedName());

        val characteristics = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_BEE_HIVE_COLOR, beeData.getLocalizedColor(),
                I18N.BEESWARM_BEE_HIVE_RARITY, beeData.getRarity().getLocalizedName(),
                I18N.BEESWARM_BEE_HIVE_MAX_DAMAGE,
                BeeUtil.getAmount(1, false, beeData.getDamage(), BeeUtil.DAMAGE, BeeUtil.DAMAGE_GIFTED),
                I18N.BEESWARM_BEE_HIVE_MAX_GATHER_AMOUNT,
                BeeUtil.getAmount(1, false, beeData.getGatherAmount(), BeeUtil.GATHER, BeeUtil.GATHER_GIFTED),
                I18N.BEESWARM_BEE_HIVE_MAX_PRODUCTION_AMOUNT,
                BeeUtil.getAmount(1, false, beeData.getProductionAmount(), BeeUtil.PRODUCTION, BeeUtil.PRODUCTION_GIFTED)
        );

        val characteristicsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_CHARACTERISTICS);
        characteristicsLayout.setCharacteristics(characteristics, characteristics.size() > 1);

        val giftedBonusLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_GIFTED_BONUS);
        giftedBonusLayout.setCharacteristics(beeData.getDisplayGiftedBonus(), characteristics.size() > 1);

        scroll.clearChildren();
        scroll.addChild(characteristicsLayout, giftedBonusLayout);

        val abilities = beeData.getAbilities();
        if (!abilities.isEmpty()) {
            val abilitiesLayout = new AbilityLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_ABILITIES);
            abilitiesLayout.setAbilities(abilities);
            scroll.addChild(abilitiesLayout);
        }
    }

    @Override
    public void select(String key) {
        select(beeDataMap.get(key));
    }

}
