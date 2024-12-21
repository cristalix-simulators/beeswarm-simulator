package dev.matswuuu.beeswarm.listener.field;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeFieldEventListener {

    Map<String, Field> fields;

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        ModTransferManager.get().send(ModTransferChannel.FIELDS_LOAD, user, fields.values());
    }

}
