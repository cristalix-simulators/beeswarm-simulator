package dev.matswuuu.beeswarm.amulet.menu;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.amulet.remove.OpenAmuletRemoveMenuPayload;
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
public class AmuletRemoveMenu {

    MessageService messageService;

    public void open(User gamePlayer) {
        var amuletMap = gamePlayer.getAmulets();
        var current = amuletMap.getCurrent();
        var payload = new OpenAmuletRemoveMenuPayload(current);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.AMULET_REMOVE_MENU_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
