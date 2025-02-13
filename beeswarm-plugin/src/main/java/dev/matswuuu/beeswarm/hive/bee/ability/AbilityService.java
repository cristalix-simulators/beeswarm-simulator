package dev.matswuuu.beeswarm.hive.bee.ability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.service.json.JsonManager;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.game.sound.SoundManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
    public AbstractAbility createAbility(String name, double probability) {
        var entry = jsonAbilities.get(name);
        var json = entry.getValue().toString();
        var ability = (AbstractAbility) objectMapper.readValue(json, entry.getKey());
        ability.setProbability(probability);
        return ability;
    }

    public String getAbility(Bee bee, AbstractAbility.AbilityType type) {
        var abilities = bee.getAbilities().values().stream()
                .filter(v -> {
                    var t = v.getType();
                    return t == type || t == AbstractAbility.AbilityType.OTHER;
                })
                .toList();
        return abilities.isEmpty() ?
                null : new ProbabilityMap<AbstractAbility>(abilities).get().getName();
    }

    public void createToken(User user, Bee bee,
                            String abilityName, V3 target) {
        var ability = bee.getAbility(abilityName);
        ability.setSpawnTime(TimeUtil.millis());

        var x = target.getX();
        var y = target.getY();
        var z = target.getZ();
        ability.setLocation(new Location(user.getPlayer().getWorld(), x, y, z));
        var bees = user.getBees();

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_TOKEN_SPAWN, user,
                bees.indexOf(bee),
                ability.getName(),
                ability.getId(),
                x,
                y,
                z,
                ability.getExpireAfter(),
                Set.of(user.getId())
        );

        new UserTokenSpawnEvent<>(user, ability).callEvent();
    }

}
