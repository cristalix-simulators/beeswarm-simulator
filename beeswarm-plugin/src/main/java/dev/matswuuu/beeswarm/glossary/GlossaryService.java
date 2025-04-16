package dev.matswuuu.beeswarm.glossary;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.provider.GlossaryPageProvider;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryService {

    Map<String, GlossaryPageProvider> pageProviders;

    public GlossaryService(Collection<GlossaryPageProvider> pageProviders) {
        this.pageProviders = pageProviders.stream()
                .collect(Collectors.toMap(GlossaryPageProvider::getPage, v -> v));
    }

    public void preload(Player player, String page) {
        var args = pageProviders.get(page).preload();
        args = ArrayUtils.add(args, 0, page);
        ModTransferManager.get().send(MessageChannel.GLOSSARY_PRELOAD, player, args);
    }

    public void load(Player player, String page, String key) {
        var args = pageProviders.get(page).load(key);
        args = ArrayUtils.add(args, 0, page);
        args = ArrayUtils.add(args, 1, key);
        ModTransferManager.get().send(MessageChannel.GLOSSARY_LOAD, player, args);
    }

}
