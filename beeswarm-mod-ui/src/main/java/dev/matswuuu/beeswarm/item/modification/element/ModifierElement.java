package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.item.ItemTooltip;
import dev.matswuuu.beeswarm.util.I18n;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModifierElement extends Button {

    public static final ButtonColor BUTTON_COLOR = new ButtonColor(
            C7xColor.GRAY_DARK_62,
            C7xColor.GRAY_DARK_86,
            C7xColor.GRAY_MIDDLE_62,
            C7xColor.GREEN_LIGHT_28
    );

    ItemModifier itemModifier;

    public ModifierElement(ItemModifier itemModifier) {
        this.itemModifier = itemModifier;

        val rarityColor = getRarityColor(itemModifier.getRarity());
        val image = new Image()
                .setSize(new V3(80, 80))
                .setPos(new V3(8, 8));
        ImageUtil.setTexture(image, itemModifier.getTexture());

        val levelText = new Text(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_LEVEL, itemModifier.getLevel()))
                .setOriginAndAlign(Relative.CENTER);
        val levelCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(true, false, false, false)
                .setSize(new V3(96 - 4, 32))
                .setPos(new V3(0, -2))
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(levelText);

        setId(itemModifier.getName());
        setButtonColor(BUTTON_COLOR);
        setSize(new V3(96, 128));
        setOutlineGradientColor(rarityColor);
        setOutlineGradientHeight(0.2);
        addChild(image, levelCarved);
        registerEvent(PreRenderEvent.class, event -> {
            if (isHover) {
                ItemTooltip.update(itemModifier);
            }
        });
    }

    private static Color getRarityColor(ModifierRarity rarity) {
        switch (rarity) {
            case COMMON:
                return null;
            case UNCOMMON:
                return Palette.GREEN_LIGHT;
            case RARE:
                return Palette.BLUE;
            case EPIC:
                return Palette.PURPLE_LIGHT;
            case LEGENDARY:
                return Palette.YELLOW_LIGHT;
            default:
                throw new IllegalStateException(String.format("Unknown rarity %s", rarity));
        }
    }

    @Override
    public Button setActiveInstant(boolean isActive) {
        Animation.stop(this, "change_color");
        return super.setActiveInstant(isActive);
    }

}
