package dev.matswuuu.beeswarm.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Builder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PreviewShopItemElement extends CarvedRectangle {

    String name;
    String localizedName;
    long honeyPrice;

    @NonFinal
    FullShopItemElement fullShopItemElement;

    public PreviewShopItemElement(String name,
                                  String localizedName,
                                  long honeyPrice,
                                  FullShopItemElement fullShopItemElement
    ) {
        this.name = name;
        this.localizedName = localizedName;
        this.honeyPrice = honeyPrice;

        val nameText = new Text(localizedName)
                .setScale(1.24)
                .setOriginAndAlign(Relative.CENTER);
        val nameCarved = new CarvedRectangle()
                .setSize(new V3(324, 42))
                .setColor(Palette.GREY_MIDDLE.alpha(0.62))
                .addChild(nameText);

        val image = new Image(name)
                .setSize(new V3(204, 204))
                .setPos(new V3(0, nameCarved.getSize().getY() + 36))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(324, image.getSize().getY() + image.getPos().getY() + 36));
        setColor(Palette.GREY_DARK.alpha(0.62));
        setOutlineColor(Palette.GREY.alpha(0.62));
        setOrigin(Relative.CENTER);
        addChild(nameCarved, image);
    }

    public boolean isFullLoaded() {
        return fullShopItemElement != null;
    }

    public void closeFull() {
        if (fullShopItemElement == null) return;

        Animation.play(fullShopItemElement, "appear-hide", 0.2, (__, progress) -> {
            fullShopItemElement.setScale(1 - progress);
        }).onComplete(__ -> fullShopItemElement.setEnabled(false));
    }

}