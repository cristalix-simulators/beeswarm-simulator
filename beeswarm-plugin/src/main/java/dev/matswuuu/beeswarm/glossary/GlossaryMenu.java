package dev.matswuuu.beeswarm.glossary;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.glossary.payload.GlossaryOpenMenuPayload;
import dev.matswuuu.beeswarm.glossary.provider.GlossaryPageProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlossaryMenu {

    Map<String, GlossaryPageProvider> pageProviders;
    MessageService messageService;

    public GlossaryMenu(Collection<GlossaryPageProvider> pageProviders,
                        MessageService messageService) {
        this.pageProviders = pageProviders.stream()
                .collect(Collectors.toMap(GlossaryPageProvider::getPage, v -> v));
        this.messageService = messageService;
    }

    public void load(User gamePlayer, String page) {
        var payload = pageProviders.get(page).load(gamePlayer);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.GLOSSARY_LOAD,
                payload, JsonMessageSerializer.class);
    }

    public void open(Player player) {
        var payload = new GlossaryOpenMenuPayload();
        messageService.send(player, MessageChannel.GLOSSARY_OPEN_MENU,
                payload, JsonMessageSerializer.class);
    }

}
