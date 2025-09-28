package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.stash.OpenAmuletStashMenuPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletStashMenu {

    MessageService messageService;

    public void open(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var current = amuletMap.getCurrent();
        var stash = amuletMap.getStash();
        var payload = new OpenAmuletStashMenuPayload(current, stash);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_STASH_MENU_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
