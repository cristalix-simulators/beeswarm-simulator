package dev.matswuuu.beeswarm.mod.screen.inventory.control;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
import dev.matswuuu.beeswarm.mod.element.loading.LoadingElement;
import dev.matswuuu.beeswarm.mod.element.loading.UpdatingElement;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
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
import java.util.Collection;
import java.util.HashSet;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StatScrollView extends VerticalScrollView<GridLayout>
        implements LoadingElement, UpdatingElement<Collection<Stat>> {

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
        val rightText = new Text();
        rightText.setId(name)
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .addFormatter(NumberTextFormatter.numberFormatter(rightText, new DecimalFormat("#,###.##")));
        return new Rectangle()
                .setColor(index % 2 == 0 ? Palette.GREY_MIDDLE_62 : Palette.GREY_DARK_62)
                .setSize(new V3(606, 32))
                .addChild(leftText, rightText);
    }

    @Override
    public String getUniqueId() {
        return ID;
    }

    public void load(Collection<StatDefinition> value) {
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
        ModTransferManager.get().send(MessageChannel.STATS_REQUEST);
    }

}
