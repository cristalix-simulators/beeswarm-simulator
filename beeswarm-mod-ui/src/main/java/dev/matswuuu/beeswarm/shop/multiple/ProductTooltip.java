package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.item.element.ItemElement;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.tooltip.AbstractTooltip;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.val;
import lombok.var;

public class ProductTooltip extends AbstractTooltip<VerticalLayout> {

    private static final V3 MIN_SIZE = new V3(300, 0);
    private static final ProductTooltip INSTANCE = new ProductTooltip();

    Text nameText;
    CarvedRectangle nameCarved;
    VerticalLayout descriptionLayout;

    static {
        PostOverlay.add(INSTANCE.getElement());
    }

    public ProductTooltip() {
        super(new VerticalLayout());

        nameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(new Color("#662e22"))
                .setOutlineColor(new Color("#FFA900"))
                .addChild(nameText);
        descriptionLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14);

        element.setShadowSize(36)
                .setColor(new Color("#3A170F"))
                .setOutlineColor(new Color("#FFA900"))
                .setEnabled(false)
                .addChild(nameCarved, descriptionLayout);
    }

    public static void update(ShopProduct product) {
        INSTANCE.set(product);
        INSTANCE.updateTooltipPosition(GLUtils.getMousePos());
    }

    private void resize() {
        var x = Math.max(nameText.getSize().getX(), descriptionLayout.getSize().getX());
        x = Math.max(x, MIN_SIZE.getX());
        nameCarved.setSize(new V3(x + 28, nameText.getSize().getY() + 28));
    }

    private void set(ShopProduct product) {
        nameText.setValue(product.getLocalizedName());

        descriptionLayout.clearChildren();
        descriptionLayout.addChild(
                NumberTextFormatter.newText(String.format("num(%s) \uE32C", product.getHoneyPrice())),
                MultipleProductElement.getCharacteristicsElement(product),
                MultipleProductElement.getItemElement(product)
        );

        resize();
    }

}
