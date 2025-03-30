package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.invoice.InvoiceGroup;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class InvoiceGroupWriter implements ByteBufWriter<InvoiceGroup> {

    @Override
    public void write(ByteBufWriteContext context, InvoiceGroup source,
                      AdvancedByteBuf byteBuf) {
        var groupType = source.groupType();
        var elements = source.elements();
        byteBuf.writeInt(groupType.ordinal())
                .writeString(source.name())
                .writeInt(elements.size());

        for (var element : elements) {
            byteBuf.writeString(element.getName())
                    .writeString(element.getTexture())
                    .writeString(element.getLocalizedName())
                    .writeString(element.getDescription());

            var tooltip = element.getTooltip();
            byteBuf.writeString(tooltip == null ? "" : tooltip);

            switch (groupType) {
                case MEDIUM ->
                        byteBuf.writeInt(element.getPrices().get(1));
                case SMALL, LARGE ->
                        byteBuf.writeIntCollection(element.getPrices().values())
                                .writeIntCollection(element.getPrices().keySet());
            }
        }
    }

}
