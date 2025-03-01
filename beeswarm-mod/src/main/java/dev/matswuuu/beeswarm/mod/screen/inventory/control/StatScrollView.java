package dev.matswuuu.beeswarm.mod.screen.inventory.control;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.element.Rectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalScrollView;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.Map;

public class StatScrollView extends VerticalScrollView<GridLayout>
        implements LoadingElement<Collection<Stat>> {

    public static final String ID = "stats";

    public StatScrollView() {
        super(GridLayout.class);
        layout.setRows(-1)
                .setColumns(1);
        handle.setColor(Palette.GREY_62);
        bar.setColor(Palette.GREY_DARK_62);

        setSize(new V3(606, 382));
        setPos(new V3(14, 14));
        setOriginAndAlign(Relative.TOP_LEFT);
        setEnabled(false);
    }

    private Rectangle getRectangle(Stat stat, int index) {
        val leftText = new Text(stat.getLocalizedName())
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new NumericText(stat.getValue())
                .setDecimalFormat(new DecimalFormat("#,###.##"))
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
    public void onLoad(Collection<Stat> value) {
        var i = 0;
        for (val stat : value) {
            val rectangle = getRectangle(stat, i++);
            addChild(rectangle);
        }
    }

    public void pendUpdate() {
        clearChilds();

        val dynamicElementService = BeanInjector.getInstance().get(DynamicElementService.class);
        dynamicElementService.addLoadingElement(this);
        ModTransferManager.get().send(ModTransferChannel.STATS_REQUEST);
    }

}
