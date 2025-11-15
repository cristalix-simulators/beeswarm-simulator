package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.modifier.ModifierRarity;
import dev.matswuuu.beeswarm.util.I18n;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collections;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModifierLevelElement extends CarvedRectangle {

    Text levelText;
    Text rarityText;

    public ModifierLevelElement() {
        this.levelText = new Text()
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        this.rarityText = new Text()
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);

        setSize(new V3(422, 32));
        setColor(Palette.GRAY_DARK_62);
        addChild(levelText, rarityText);
    }

    public ModifierLevelElement setLevel(int level, int maxLevel) {
        levelText.setValue(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_UPGRADE_LEVEL, level, maxLevel));
        return this;
    }

    public ModifierLevelElement setRarity(ModifierRarity rarity) {
        val max = ModifierRarity.values().length;
        val ordinal = rarity.ordinal() + 1;
        val goldStars = String.join("", Collections.nCopies(ordinal, "§6\uE0D3"));
        val nullStars = String.join("", Collections.nCopies(max - ordinal, "§r\uE0D3"));
        rarityText.setValue(goldStars + nullStars);
        return this;
    }

}
