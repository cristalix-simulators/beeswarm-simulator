package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.mod.screen.donate.DonateGroup;
import dev.matswuuu.beeswarm.mod.screen.donate.element.AbstractDonateElement;
import dev.matswuuu.beeswarm.mod.screen.donate.element.LargeDonateElement;
import dev.matswuuu.beeswarm.mod.screen.donate.element.MediumDonateElement;
import dev.matswuuu.beeswarm.mod.screen.donate.element.SmallDonateElement;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.i18n.I18n;

import java.util.ArrayList;

@Component
public class DonateGroupReader implements ByteBufReader<DonateGroup> {

    @Override
    public Class<?> getType() {
        return DonateGroup.class;
    }

    @Override
    public DonateGroup read(ByteBufReadContext context, AdvancedByteBuf source) {
        val groupType = DonateGroup.GroupType.values()[source.readInt()];
        val groupName = source.readString();
        val elementsSize = source.readInt();

        val elements = new ArrayList<AbstractDonateElement>();
        for (int j = 0; j < elementsSize; j++) {
            val name = source.readString();
            val texture = source.readString();
            val localizedName = source.readString();
            val description = source.readString();
            val tooltip = source.readString();

            AbstractDonateElement element = null;
            switch (groupType) {
                case SMALL:
                    val prices = source.readIntList();
                    val amounts = source.readIntList();

                    for (int i = 0; i < prices.size(); i++) {
                        val amount = amounts.get(i);
                        val e = new SmallDonateElement(
                                name,
                                texture,
                                localizedName,
                                I18n.of(description, NumberFormatter.formatNumber(amount)),
                                tooltip,
                                prices.get(i)
                        );
                        e.setAmount(amount);
                        elements.add(e);
                    }
                    break;
                case MEDIUM:
                    element = new MediumDonateElement(
                            name,
                            texture,
                            localizedName,
                            description,
                            tooltip,
                            source.readInt()
                    );
                    break;
                case LARGE:
                    element = new LargeDonateElement(
                            name,
                            texture,
                            localizedName,
                            description,
                            tooltip,
                            source.readIntList(),
                            source.readIntList()
                    );
                    break;
                default:
                    throw new RuntimeException();
            }

            if (element != null) elements.add(element);
        }

        return new DonateGroup(groupType, groupName, elements);
    }

}
