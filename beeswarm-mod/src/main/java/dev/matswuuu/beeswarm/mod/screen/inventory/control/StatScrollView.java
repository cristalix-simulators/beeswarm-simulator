package dev.matswuuu.beeswarm.mod.screen.inventory.control;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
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
import java.util.HashSet;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatScrollView extends VerticalScrollView<GridLayout>
        implements LoadingElement<Collection<StatDefinition>>, UpdatingElement<Collection<Stat>> {

    public static final String ID = "stats";

    Collection<String> ids = new HashSet<>();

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

    private Rectangle getRectangle(StatDefinition stat, int index) {
        val name = stat.getName();
        ids.add(name);
        val localizedName = String.format(I18NPattern.STAT_LOCALIZED_NAME_PATTERN, name.toLowerCase());
        val leftText = new Text(localizedName)
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val rightText = new NumericText()
                .setDecimalFormat(new DecimalFormat("#,###.##"))
                .setId(name)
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
    public void onLoad(Collection<StatDefinition> value) {
        var i = 0;
        for (val stat : value) {
            val rectangle = getRectangle(stat, i++);
            addChild(rectangle);
        }
    }

    @Override
    public void onUpdate(Collection<Stat> value) {
        for (val stat : value) {
            val textElement = getElementById(stat.getName(), Text.class);
            textElement.setValue(stat.format());
        }
    }

    public void pendUpdate() {
        for (val id : ids) {
            val textElement = getElementById(id, Text.class);
            textElement.setValue("?");
        }

        val dynamicElementService = BeanInjector.getInstance().get(DynamicElementService.class);
        dynamicElementService.addLoadingElement(this);
        ModTransferManager.get().send(ModTransferChannel.STATS_REQUEST);
    }

}
