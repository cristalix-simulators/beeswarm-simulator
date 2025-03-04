package dev.matswuuu.beeswarm.mod.screen.glossary.page.bee;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.carved.button.OutlineButton;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.AbstractGlossaryPage;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.SkullUtil;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.LinkedHashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeGlossaryPage extends AbstractGlossaryPage
        implements UpdatingElement<BeeData> {

    private static final ButtonColor GIFTED_BUTTON_COLOR = new ButtonColor(
            Palette.WHITE, Palette.WHITE, Palette.GREY, Palette.GREY);
    private static final ButtonColor GIFTED_BUTTON_COLOR_INACTIVE = new ButtonColor(
            Palette.GREY, Palette.GREY, Palette.WHITE, Palette.WHITE);

    public static final String ID = "glossary-bee";

    Map<String, BeeData> beeDataMap = new LinkedHashMap<>();

    AbstractScrollView<GridLayout, ?> beeScroll;
    Image beeImage;
    Text beeNameText;
    AbstractScrollView<VerticalLayout, ?> scroll;

    public BeeGlossaryPage() {
        super();

        val rarityDropDown = new DropDownList(Palette2.BROWN_MIDDLE,
                BeeRarity.COMMON.getLocalizedName(),
                BeeRarity.RARE.getLocalizedName(),
                BeeRarity.EPIC.getLocalizedName(),
                BeeRarity.LEGENDARY.getLocalizedName(),
                BeeRarity.EVENT.getLocalizedName(),
                BeeRarity.NONE.getLocalizedName()
        );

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

            for (val child : beeScroll.getChilds()) {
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

    private void select(BeeData beeData) {
        val beeName = beeData.getName();
        beeScroll.getChilds().forEach(child -> ((Button) child).setActive(true));
        getElementById(beeName, Button.class).setActive(false);

        if (beeData.isLoaded()) {
            onUpdate(beeData);
        } else if (!beeData.isPendingLoad()) {
            beeData.setPendingLoad(true);
            ModTransferManager.get().send(ModTransferChannel.GLOSSARY_BEE_REQUEST, beeName);
        }
    }

    private void setFirst() {
        beeDataMap.values().stream()
                .filter(BeeData::isEnabled)
                .findFirst()
                .ifPresent(this::select);
    }

    private Container getDescriptionElement(String key, Object value) {
        val keyText = new Text(key)
                .setColor(Palette2.TEXT_GRAY.alpha(0.86))
                .setOriginAndAlign(Relative.LEFT);
        val valueText = new Text(String.valueOf(value))
                .setColor(Palette.GREEN_DARK_62)
                .setOriginAndAlign(Relative.RIGHT);
        return new Container()
                .setSize(new V3(388, keyText.getSize().getY()))
                .addChild(keyText, valueText);
    }

    @Override
    public void load(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val beeName = data.readString();
            val beeRarity = BeeRarity.values()[data.readInt()];
            if (beeDataMap.containsKey(beeName)) continue;

            val beeData = BeeData.builder()
                    .name(beeName)
                    .rarity(beeRarity)
                    .build();
            beeDataMap.put(beeName, beeData);

            val skull = SkullUtil.createSkullWithSkin(String.format(I18NPattern.BEE_ITEM_TEXTURE_PATTERN, beeName));
            val itemRender = new ItemRender(skull)
                    .setSize(new V3(106, 106))
                    .setOriginAndAlign(Relative.CENTER);

            val button = new OutlineButton(AbstractGlossaryPage.BROWN_TRANSPARENT)
                    .setId(beeName)
                    .setSize(new V3(120, 120))
                    .addChild(itemRender);
            button.registerEvent(ButtonLeftActionEvent.class, event -> select(beeDataMap.get(beeName)));

            beeScroll.addChild(button);
        }

        setFirst();
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    @Override
    public void onLoad(BeeData value) {

    }

    @Override
    public void onUpdate(BeeData value) {
        val name = value.getName();
        val old = beeDataMap.get(name);
        if (!old.isLoaded()) {
            value = value.load(old);
            beeDataMap.put(name, value);
        }

        beeImage.setTexture(value.getIcon());
        beeNameText.setValue(value.getLocalizedName());

        val characteristics = CollectionUtils.<String, Object>linkedMapOf(
                I18N.BEESWARM_BEE_HIVE_COLOR, value.getLocalizedColor(),
                I18N.BEESWARM_BEE_HIVE_RARITY, value.getRarity().getLocalizedName(),
                I18N.BEESWARM_BEE_HIVE_MAX_DAMAGE, value.getDamage(),
                I18N.BEESWARM_BEE_HIVE_MAX_GATHER_AMOUNT, value.getGatherAmount(),
                I18N.BEESWARM_BEE_HIVE_MAX_PRODUCTION_AMOUNT, value.getProductionAmount()
        );

        scroll.clearChilds();

        val characteristicsLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_CHARACTERISTICS);
        characteristicsLayout.setCharacteristics(characteristics);

        val giftedBonusLayout = new CharacteristicLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_GIFTED_BONUS);
        giftedBonusLayout.setCharacteristics(value.getDisplayGiftedBonus());

        scroll.addChild(characteristicsLayout, giftedBonusLayout);

        val abilities = value.getAbilities();
        if (!abilities.isEmpty()) {
            val abilitiesLayout = new AbilityLayout(I18N.BEESWARM_ELEMENT_SCREEN_GLOSSARY_BEE_ABILITIES);
            abilitiesLayout.setAbilities(abilities);
            scroll.addChild(abilitiesLayout);
        }
    }

}
