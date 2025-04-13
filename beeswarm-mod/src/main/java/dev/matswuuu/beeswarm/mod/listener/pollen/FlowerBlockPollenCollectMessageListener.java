package dev.matswuuu.beeswarm.mod.listener.pollen;

import com.google.common.collect.Lists;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.element.text.ScalingText;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FlowerBlockPollenCollectMessageListener implements MessageListener<AdvancedByteBuf> {

    private static final String KEY = "enable-pollen-text";
    
    SettingsService settingsService;
    
    private static Color getColor(String color) {
        switch (color) {
            case "RED": return Palette.RED_LIGHT;
            case "BLUE": return Palette.BLUE_LIGHT;
            case "WHITE": return Palette.WHITE;
            default: throw new IllegalArgumentException();
        }
    }

    private Map<String, List<Data>> getColors(AdvancedByteBuf byteBuf) {
        val size = byteBuf.readInt();
        val colors = new HashMap<String, List<Data>>();
        for (int i = 0; i < size; i++) {
            val v3 = byteBuf.readV3().add(0, 2, 0);
            val color = byteBuf.readString();
            val pollen = byteBuf.readDouble();
            val crit = byteBuf.readBoolean();

            val data = new Data(v3, pollen, crit);
            colors.computeIfAbsent(color, k -> new ArrayList<>()).add(data);
        }
        return colors;
    }

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.COLLECT_POLLEN_FLOWER_BLOCK;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        if (!settingsService.getBoolean(KEY)) return;
        
        val colors = getColors(object);

        for (val e : colors.entrySet()) {
            val list = e.getValue();
            val color = list.stream().filter(Data::isCrit).count() > list.size() * 0.5 ?
                    Palette.PURPLE : getColor(e.getKey());
            val chunks = Lists.partition(list, RandomUtils.nextInt(5, 10));

            for (val chunk : chunks) {
                val v3 = chunk.get(0).pos;
                val pollen = chunk.stream()
                        .mapToDouble(data -> data.pollen)
                        .sum();
                if (pollen > 1) {
                    val text = new ScalingText(NumberFormatter.formatNumber(pollen), v3).setTextColor(color);
                    WorldContext.add(text);
                }
            }
        }
    }

    @Value
    private static class Data {

        V3 pos;
        double pollen;
        boolean crit;

    }

}
