package dev.matswuuu.beeswarm.item.modification.element;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.amulet.StatsMask;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.util.I18n;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.stream.Collectors;

import static dev.matswuuu.beeswarm.item.modification.element.ItemModificationInventoryModal.wrap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemCharacteristicsElement extends CarvedRectangle {

    Text titleText;

    StatsMask statsMask;

    Text passiveText;
    CarvedRectangle passiveCarved;
    VerticalLayout passiveLayout;

    public ItemCharacteristicsElement() {
        this.titleText = new Text()
                .setAutoSkip(300)
                .setScale(1.24);

        this.statsMask = new StatsMask();
        val statsLayout = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_STATS, statsMask);

        this.passiveText = new Text()
                .setAutoSkip(422 - 14 - 20)
                .setPos(new V3(10, 10));
        this.passiveCarved = new CarvedRectangle()
                .setColor(Palette.GREY_DARK_62)
                .addChild(passiveText);
        val tooltip = TooltipData.builder()
                .autoSkip(300)
                .linesArray(I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_PASSIVE_REQUIREMENT, EquipableItem.PASSIVE_COUNT))
                .build();
        passiveLayout = wrap(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_PASSIVES, passiveCarved)
                .setTooltip(tooltip);

        val scroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(422, 532))
                .setPos(new V3(14, 14))
                .addChild(titleText, statsLayout, passiveLayout);
        scroll.getLayout()
                .setSpacing(14);
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        setColor(Palette.GRAY_DARK_62);
        setSize(scroll.getSize().add(new V3(28 + 14, 28)));
        addChild(scroll);
    }

    public void update(EquipableItem modifiableItem) {
        titleText.setValue(modifiableItem.getLocalizedName());
        statsMask.setStats(modifiableItem.getStats());

        val passives = modifiableItem.getAllPassiveAbilities();
        val hasPassives = !passives.isEmpty();
        if (hasPassives) {
            val names = passives.entrySet().stream()
                    .map(e -> I18n.of(I18N.BEESWARM_ELEMENT_SCREEN_ITEM_MODIFICATION_PASSIVE_COUNT,
                            String.format(I18NPattern.PASSIVE_NAME, e.getKey()),
                            e.getValue(),
                            EquipableItem.PASSIVE_COUNT,
                            String.format(I18NPattern.PASSIVE_DESCRIPTION, e.getKey()))
                    )
                    .collect(Collectors.toList());
            passiveText.setValue(names);
            passiveCarved.setSize(new V3(422, passiveText.getSize().getY() + 20));
        }
        passiveLayout.setEnabled(hasPassives);
    }

}
