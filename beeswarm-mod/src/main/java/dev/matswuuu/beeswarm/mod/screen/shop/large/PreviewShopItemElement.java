package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.element.layout.SizedVerticalLayout;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.stream.Collectors;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewShopItemElement extends SizedVerticalLayout {

    String name;
    String type;

    @NonFinal
    FullShopItemElement fullShopItemElement;

    public PreviewShopItemElement(String name, String type) {
        this.name = name;
        this.type = type;

        val nameText = new Text(getLocalizedName())
                .setUpperCase(true)
                .setBold(true)
                .setAutoSkip(200)
                .setScale(1.16)
                .setOriginAndAlign(Relative.CENTER);
        val nameLayout = new SizedVerticalLayout()
                .setMinSize(new V3(330, 0))
                .setInset(new V3(0, 14))
                .setCarveOutlines(false, false, true, false)
                .setCarveSize(0)
                .setOutlineColor(new Color("#FFA900"))
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        if (!type.isEmpty()) {
            val typeTooltip = TooltipData.builder()
                    .autoSkip(400)
                    .linesArray(String.format(I18NPattern.ITEM_TYPE_DESCRIPTION_PATTERN, type))
                    .build();
            nameText.setTooltip(typeTooltip);
        }

        val itemImage = new Image(name)
                .setSize(new V3(220, 220))
                .setOriginAndAlign(Relative.TOP);

        setMinSize(new V3(330, 0));
        setInset(new V3(0, 24));
        setSpacing(14);
        setOutline(10);
        setCarveSize(10);
        setColor(new Color("#3A170F"));
        setOutlineColor(new Color("#FFA900"));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameLayout, itemImage);
    }

    /**
     * @apiNote Ну, может быть, когда-нибудь, в далеком будущем текст
     * избавится от солей и будет нормально работать. Но пока,
     * на момент 2025 года 22 марта 4 утра по ВДК и версии
     * Enginex (4.9.3) все херово, поэтому костыль
     * @return Какой должен быть текст при включенном upper case, bold, auto skip
     */
    public String getLocalizedName() {
        val i18n = String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
        val formatted = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(i18n);
        return Arrays.stream(formatted.split(" ")).map(s -> "§l" + s).collect(Collectors.joining(" "));
    }

    public boolean isFullLoaded() {
        return fullShopItemElement != null;
    }

}