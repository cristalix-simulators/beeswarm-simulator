package dev.matswuuu.beeswarm.ald.inventory.control;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.ald.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.element.Container;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.text.DecimalFormat;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatScrollView extends Container implements UpdatingElement<Map<String, Stat>> {

    public static final String ID = "stats";

    VerticalScrollView<GridLayout> scrollView;
    Text loadingText;

    public StatScrollView() {
        this.scrollView = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(606, 382));
        scrollView.getLayout()
                .setRows(-1)
                .setColumns(1);
        scrollView.getHandle()
                .setColor(Palette.GREY_62);
        scrollView.getBar()
                .setColor(Palette.GREY_DARK_62);

        loadingText = new Text("\uF03A")
                .setScale(1.36)
                .setOriginAndAlign(Relative.CENTER);

        setSize(new V3(606, 382));
        setPos(new V3(14, 14));
        setEnabled(false);
        addChild(scrollView, loadingText);
    }

    private Rectangle getRectangle(Stat stat, int index) {
        val leftText = new Text(stat.getLocalizedName())
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = NumberTextFormatter.newText(stat.formatValue("§a", "§c", "num(%s)"), new DecimalFormat("#,###.##"))
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);
        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(606, 32))
                .addChild(leftText, rightText);
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    @Override
    public void onUpdate(Map<String, Stat> statMap) {
        scrollView.clearChildren();
        loadingText.setEnabled(false);

        var i = 0;
        for (val stat : statMap.values()) {
            val rectangle = getRectangle(stat, i++);
            scrollView.addChild(rectangle);
        }
    }

    public void pendUpdate() {
        scrollView.clearChildren();
        loadingText.setEnabled(true);
        MessageService.get().sendJson(MessageChannel.STATS_REQUEST, null);
    }

}
