package dev.matswuuu.beeswarm.hive.bee.ability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.configuration.BeeAbilityProperties;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.service.json.JsonManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.game.sound.SoundManager;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityService implements JsonManager {

    SoundManager soundManager;
    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonAbilities;

    @Override
    public JsonObject getJson(String key) {
        return jsonAbilities.containsKey(key) ?
                jsonAbilities.get(key).getValue() : null;
    }

    @Override
    public Class<?> getJsonClass(String key) {
        return jsonAbilities.containsKey(key) ?
                jsonAbilities.get(key).getKey() : null;
    }

    @GenericEventHandler
    public void onUserCollectToken(UserCollectTokenEvent<AbstractAbility> event) {
        var user = event.getGamePlayer();
        var ability = event.getToken();

        var sound = ability.getSound();
        if (sound != null) soundManager.playSound(user.getPlayer(), sound);
    }

    @SneakyThrows
    public AbstractAbility createAbility(String abilityName, BeeAbilityProperties properties) {
        var entry = jsonAbilities.get(abilityName);
        var json = entry.getValue().toString();
        var ability = (AbstractAbility) objectMapper.readValue(json, entry.getKey());
        ability.setProbability(properties.probability());
        ability.setGifted(properties.gifted());
        return ability;
    }

    public AbstractAbility getAbility(Bee bee, AbstractAbility.AbilityType type) {
        var abilities = bee.getAbilities().values().stream()
                .filter(v -> v.getType() == type || v.getType() == AbstractAbility.AbilityType.OTHER)
                .filter(v -> bee.isGifted() || !v.isGifted())
                .toList();
        return abilities.isEmpty() ?
                null : new ProbabilityMap<AbstractAbility>(abilities).get();
    }

    public AbstractAbility createToken(User user, Bee bee,
                                       AbstractAbility ability, V3 target) {
        ability.setTokenSpawned(false);

        var x = target.getX();
        var y = target.getY();
        var z = target.getZ();
        ability.setLocation(new Location(user.getPlayer().getWorld(), x, y, z));
        ability.getAvailablePlayers().add(user.getId());
        var bees = user.getBees();

        ModTransferManager.get().send(MessageChannel.HIVE_BEE_TOKEN_SPAWN, user,
                bees.indexOf(bee),
                ability.getName(),
                ability.getId(),
                x,
                y,
                z,
                ability.getExpireAfter(),
                Set.of(user.getId())
        );

        return ability;
    }

}
