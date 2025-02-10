package dev.matswuuu.beeswarm.mod.listener.pollen;

import com.google.common.collect.Lists;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.world.ScalingText;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.Value;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Component
public class FlowerBlockPollenCollectMessageListener implements MessageListener<AdvancedByteBuf> {

    private static Color getColor(String color) {
        switch (color) {
            case "RED": return Palette.RED_LIGHT;
            case "BLUE": return Palette.BLUE_LIGHT;
            case "WHITE": return Palette.WHITE;
            default: throw new IllegalArgumentException();
        }
    }

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.COLLECT_POLLEN_FLOWER_BLOCK;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val size = object.readInt();
        val colors = new HashMap<String, List<Data>>();
        for (int i = 0; i < size; i++) {
            val v3 = object.readV3().add(0, 2, 0);
            val color = object.readString();
            val pollen = object.readInt();

            val data = new Data(v3, pollen);
            colors.computeIfAbsent(color, k -> new ArrayList<>()).add(data);
        }

        for (val e : colors.entrySet()) {
            val color = getColor(e.getKey());
            val chunks = Lists.partition(e.getValue(), RandomUtils.nextInt(5, 10));

            for (val chunk : chunks) {
                val v3 = chunk.get(0).pos;
                val pollen = chunk.stream()
                        .mapToInt(data -> data.pollen)
                        .sum();

                val text = new ScalingText(NumberFormatter.formatNumber(pollen), v3).setColor(color);
                WorldContext.add(text);
            }
        }
    }

    @Value
    private static class Data {

        V3 pos;
        int pollen;

    }

}
