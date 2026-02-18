package dev.matswuuu.beeswarm.shop.multiple;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.OutlineButton;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.element.CloseText;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.Switcher;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.SwitcherUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MultipleShopMenu extends ShopMenu<VerticalLayout> {

    private static final List<String> CATEGORIES =
            CollectionUtils.listOf("tool", "hat", "bag", "belt", "boots", "sprinkler", "");

    private static final int COLUMNS = 2;
    private static final int ROWS = 3;

    BuyProductModal productModal = new BuyProductModal(this);
    Switcher categorySwitcher;
    VerticalScrollView<GridLayout> itemScroll = new VerticalScrollView<>(GridLayout.class);

    public MultipleShopMenu(String shopName, List<ShopProduct> products) {
        super(new VerticalLayout());

        val title = new Text("Магазин");
        val closeText = new CloseText(this);
        val header = new Container()
                .setSize(new V3(456 * 2 + 14 + 14, 16))
                .addChild(title, closeText);

        val enabledCategories = CATEGORIES.stream()
                .filter(category -> products.stream().anyMatch(product -> product.getCategory().equals(category)))
                .collect(Collectors.toList());
        val categories = enabledCategories.stream()
                .map(category -> String.format(I18NPattern.ITEM_TYPE_TITLE_PATTERN, category.replace("tool", "tool2")))
                .collect(Collectors.toList());
        categorySwitcher = new Switcher(categories)
                .setSize(new V3(header.getSizeX(), 38))
                .registerEvent(SwitcherUpdateEvent.class, event -> {
                    String category = enabledCategories.get(event.getIndex());
                    val categoryProducts = products.stream()
                            .filter(product -> product.getCategory().equals(category))
                            .map(product -> new PreviewProductElement(shopName, product, productModal))
                            .toArray(AbstractElement[]::new);
                    itemScroll.clearChildren().addChild(categoryProducts);
                });
        resizeElements(categorySwitcher);

        val currentRows = Math.min(Math.ceil((double) products.size() / COLUMNS), ROWS);
        itemScroll.setSize(new V3(456 * COLUMNS + 14 * (COLUMNS - 1), 156 * currentRows + 14 * (currentRows - 1)))
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemScroll.getLayout()
                .setColumns(COLUMNS)
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        val itemScrollWrapper = new Container()
                .setSize(itemScroll.getSize().add(new V3(14, 0)))
                .addChild(itemScroll);

        getRootElement()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(header, categorySwitcher, itemScrollWrapper);
        setBlur(4);
        addModal(productModal);
    }

    private void resizeElements(Switcher switcher) {
        val elements = switcher.getSwitcherElements();
        val sizeX = switcher.getSizeX() / elements.size();
        for (val element : elements) {
            element.setSizeX(sizeX);
        }
        switcher.setSelectedInstant(switcher.getSelected());
    }

}
