package dev.matswuuu.beeswarm.passive;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.payload.passive.PassiveAbilityUpdatePayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PassiveAbilityService {

    MessageService messageService;

    public void updatePassive(User gamePlayer, PassiveAbility passiveAbility) {
        var passiveData = gamePlayer.getPassiveAbility(passiveAbility);
        var payload = new PassiveAbilityUpdatePayload(Map.of(passiveAbility, passiveData));
        messageService.send(gamePlayer.getPlayer(), MessageChannel.PASSIVE_ABILITY_UPDATE,
                payload, JsonMessageSerializer.class);
    }

    public void updatePassives(User gamePlayer) {
        var passives = gamePlayer.getPassiveAbilities();
        if (passives.isEmpty()) return;

        var payload = new PassiveAbilityUpdatePayload(passives.keySet(), passives);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.PASSIVE_ABILITY_UPDATE,
                payload, JsonMessageSerializer.class);
    }

}
