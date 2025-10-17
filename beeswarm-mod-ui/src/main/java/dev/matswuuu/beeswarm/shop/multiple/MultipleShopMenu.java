package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MultipleShopMenu extends ShopMenu<VerticalLayout> {

    private static final String ALL = "all";
    private static final ButtonColor YELLOW_TRANSPARENT = new ButtonColor(
            new Color("#FFA900"), new Color("#D69100"), new Color("#FFA900"), new Color("#b07700"));
    private static final int COLUMNS = 4;
    private static final int ROWS = 3;

    BuyProductModal productModal = new BuyProductModal(this);
    VerticalScrollView<GridLayout> itemScroll;

    @NonFinal
    String selectedType;

    public MultipleShopMenu(String shopName, List<ShopProduct> products) {
        super(new VerticalLayout());

        val currentRows = Math.min(products.size() / COLUMNS, ROWS);
        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(222 * COLUMNS + 14 * (COLUMNS - 1), 242 * currentRows + 14 * (currentRows - 1)))
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemScroll.getLayout()
                .setColumns(COLUMNS)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(new Color("#7a3c2d"));
        itemScroll.getBar()
                .setColor(new Color("#3A170F"));

        val types = new LinkedHashSet<String>();
        for (val product : products) {
            types.add(product.getCategory());

            val e = new PreviewProductElement(shopName, product, productModal);
            itemScroll.addChild(e);
        }

        val allTypeButton = getTypeButton(ALL);
        val typeLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(allTypeButton);
        for (val type : types) {
            if (type != null && !type.isEmpty()) {
                typeLayout.addChild(getTypeButton(type));
            }
        }
        typeLayout.setEnabled(typeLayout.getChildCount() > 2);

        getRootElement()
                .setSpacing(14)
                .addChild(typeLayout, itemScroll);
        addModal(productModal);
    }

    private Button getTypeButton(String type) {
        val typeTooltip = TooltipData.builder()
                .autoSkip(400)
                .title(String.format(I18NPattern.ITEM_TYPE_TITLE_PATTERN, type))
                .linesArray(String.format(I18NPattern.ITEM_TYPE_DESCRIPTION_PATTERN, type))
                .build();
        val typeImage = new Image()
                .setSize(new V3(48, 48))
                .setOriginAndAlign(Relative.CENTER);
        ImageUtil.setTexture(typeImage, type);
        val typeButton = new OutlineButton(YELLOW_TRANSPARENT)
                .setId(type + "-item-type")
                .setSize(new V3(64, 64))
                .setOutlineColor(new Color("#FFA900"))
                .addChild(typeImage)
                .setTooltip(typeTooltip);

        typeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (selectedType != null) {
                getElementById(selectedType + "-item-type", AbstractButton.class).setActive(true);
            }
            selectedType = type;
            getElementById(selectedType + "-item-type", AbstractButton.class).setActive(false);

            for (val previewElement : itemScroll.getChildren(PreviewProductElement.class)) {
                previewElement.setEnabled(selectedType.equals(ALL) ||
                        previewElement.getProduct().getCategory().equals(selectedType));
            }
        });

        return typeButton;
    }

}
