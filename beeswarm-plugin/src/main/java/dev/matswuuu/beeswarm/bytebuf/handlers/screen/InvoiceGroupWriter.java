package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.invoice.InvoiceGroup;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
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
            byteBuf.writeString(element.name())
                    .writeString(element.texture())
                    .writeString(element.localizedName())
                    .writeString(element.description());

            var tooltip = element.tooltip();
            byteBuf.writeString(tooltip == null ? "" : tooltip);

            switch (groupType) {
                case MEDIUM ->
                        byteBuf.writeInt(element.prices().get(1));
                case SMALL, LARGE ->
                        byteBuf.writeIntCollection(element.prices().values())
                                .writeIntCollection(element.prices().keySet());
            }
        }
    }

}
