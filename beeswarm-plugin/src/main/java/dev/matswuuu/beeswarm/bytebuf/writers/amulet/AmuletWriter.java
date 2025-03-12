package dev.matswuuu.beeswarm.bytebuf.writers.amulet;

import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletWriter implements ByteBufWriter<Amulet> {

    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, Amulet source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.write(source.getType())
                .writeString(source.getName())
                .writeLong(source.getReceivedTime());

        var stats = source.getStats();
        byteBuf.writeInt(stats.size());
        for (var e : stats.entrySet()) {
            var stat = statService.getStat(e.getKey(), e.getValue());
            context.write(byteBuf, stat);
        }

        byteBuf.writeInt(source.getLevel());
    }

}
