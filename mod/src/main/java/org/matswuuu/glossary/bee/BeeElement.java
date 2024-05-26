package org.matswuuu.glossary.bee;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;
import ru.cristalix.i18n.I18n;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeElement extends CarvedRectangle{

    Text nameElement = new Text().setAutoSkip(150);
    List<String> abilities;

    public BeeElement(String name, String localizedName, String beeColor, String rarity,
                      int gatherAmount, int productionAmount, int damage,
                      Map<String, Double> giftedBonus, List<String> abilities) {
        this.abilities = abilities;

        nameElement.setValue(localizedName)
                .setScale(new V3(1.4, 1.4))
                .setPos(new V3(20, 35))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val image = new Image(name + "_bee_icon.png")
                .setSize(new V3(70, 70))
                .setPos(new V3(-20, 20))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        val builder = new StringBuilder();
        for (val e : giftedBonus.entrySet())
            builder.append(I18n.of("beeswarm.bee.giftedbonus.template",
                    e.getKey(), (int) (e.getValue() * 100)));

        val giftedBonusTooltip = TooltipData.builder()
                .title("beeswarm.bee.giftedbonus")
                .autoSkip(350)
                .linesArray(builder.toString(), "beeswarm.bee.giftedbonus.description")
                .cornerColor(Palette.ORANGE_LIGHT.getColor())
                .build();
        val giftedBonusElement = new Text("beeswarm.bee.giftedbonus");
        giftedBonusElement.setPos(new V3(20, 90))
                .setOriginAndAlign(Relative.TOP_LEFT)
                .setTooltip(giftedBonusTooltip);

        val descriptionMap = new LinkedHashMap<String, Object>(){{
            put("beeswarm.bee.color", beeColor);
            put("beeswarm.bee.rarity", rarity);
            put("beeswarm.bee.gatheramount", gatherAmount);
            put("beeswarm.bee.productionamount", productionAmount);
            put("beeswarm.bee.damage", damage);
        }};
        val descriptionElement = createDescription(descriptionMap)
                .setPos(new V3(20, 130))
                .setOriginAndAlign(Relative.TOP_LEFT);

        setOutline(4);
        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(440, 300));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameElement, image, giftedBonusElement, descriptionElement);
    }

    private AbstractElement createDescription(Map<String, Object> map) {
        val descriptionElement = new VerticalLayout();

        var index = 0;
        for (val e : map.entrySet()) {
            val leftText = new Text(e.getKey())
                    .setPos(new V3(5, 0))
                    .setOriginAndAlign(Relative.LEFT);
            val rightText = new Text(String.valueOf(e.getValue()))
                    .setPos(new V3(-5, 0))
                    .setOriginAndAlign(Relative.RIGHT);
            val container = new Rectangle()
                    .setColor(index % 2 == 0 ? Palette.GREY.alpha(0.3) : Palette.GREY_DARK.alpha(0.5))
                    .setSize(new V3(400, 30))
                    .addChild(leftText, rightText);

            descriptionElement.addChild(container);
            index++;
        }

        return descriptionElement;
    }

}
