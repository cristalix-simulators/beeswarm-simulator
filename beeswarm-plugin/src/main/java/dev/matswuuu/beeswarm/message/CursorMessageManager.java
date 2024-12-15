package dev.matswuuu.beeswarm.message;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.ChunkProviderServer;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CursorMessageManager {

    Cache<UUID, List<Map.Entry<Double, Double>>> cursorCache = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .build();

    public void send(User user, double pollen, double honey) {
        var uuid = user.getId();
        var list = cursorCache.getIfPresent(uuid);
        if (list == null) list = new ArrayList<>();
        list.add(Map.entry(pollen, honey));
        cursorCache.put(uuid, list);
    }

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void send() {
        for (var e : Map.copyOf(cursorCache.asMap()).entrySet()) {
            var messages = new HashSet<>();
            for (var data : e.getValue()) {
                var pollen = data.getKey();
                if (pollen >= 1)
                    messages.add(I18NPattern.CURSOR_HONEY_PATTERN.formatted(Utils.formatNumber(pollen)));

                var honey = data.getValue();
                if (honey >= 1)
                    messages.add(I18NPattern.CURSOR_POLLEN_PATTERN.formatted(Utils.formatNumber(honey)));
            }

            ModTransferManager.get().send(
                        ModTransferChannel.SEND_CURSOR_MESSAGE, e.getKey(), messages);
        }

        cursorCache.invalidateAll();
        ChunkProviderServer
    }

}
