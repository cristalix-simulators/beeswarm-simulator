package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.element.modal.ConfirmationModal;
import dev.matswuuu.beeswarm.screen.donate.DonateGroup;
import dev.matswuuu.beeswarm.screen.donate.DonateScreen;
import dev.matswuuu.beeswarm.screen.donate.element.AbstractDonateElement;
import dev.matswuuu.beeswarm.screen.donate.element.LargeDonateElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.ArrayList;

public class DonateScreenReader implements ByteBufReader<DonateScreen> {

    @Override
    public Class<?> getType() {
        return DonateScreen.class;
    }

    @Override
    public DonateScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val screen = new DonateScreen();
        val confirmationModal = screen.getConfirmationModal();

        val groupsSize = source.readInt();
        for (int i = 0; i < groupsSize; i++) {
            val groupType = DonateGroup.GroupType.valueOf(source.readString());
            val groupName = source.readString();
            val elementsSize = source.readInt();

            val elements = new ArrayList<AbstractDonateElement>();
            for (int j = 0; j < elementsSize; j++) {
                val name = source.readString();
                val description = source.readString();
                val price = source.readInt();
                val amounts = source.readIntList();
                val bought = source.readBoolean();

                AbstractDonateElement element;
                switch (groupType) {
                    case LARGE:
                        element = LargeDonateElement.builder()
                                .confirmationModal(confirmationModal)
                                .name(name)
                                .description(description)
                                .price(price)
                                .amounts(amounts)
                                .bought(bought)
                                .build();
                    default:
                        throw new IllegalStateException("Unknown group type: " + groupType);
                }

                elements.add(element);
            }

            screen.addGroup(new DonateGroup(groupType, groupName, elements));
        }
    }

}
