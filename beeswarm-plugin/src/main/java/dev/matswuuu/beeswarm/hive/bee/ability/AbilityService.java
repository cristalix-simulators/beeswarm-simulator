package dev.matswuuu.beeswarm.hive.bee.ability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.service.json.JsonManager;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.game.sound.SoundManager;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.BlockUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityService implements JsonManager {

    GameWorldService gameWorldService;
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
        user.getBees().removeAbility(ability);

        var sound = ability.getSound();
        if (sound != null) soundManager.playSound(user.getPlayer(), sound);
    }

    @SneakyThrows
    public AbstractAbility createAbility(String name) {
        var entry = jsonAbilities.get(name);
        var json = entry.getValue().toString();
        var ability = (AbstractAbility) objectMapper.readValue(json, entry.getKey());
        ability.setNextSpawn(System.currentTimeMillis() + 30_000);
        return ability;
    }

    public void createToken(Bee bee, User user,
                            AbstractAbility.AbilityType type, Location location) {
        var abilities = bee.getAbilities().stream()
                .filter(a -> (a.getType() == type) ||
                        (a.getType() == AbstractAbility.AbilityType.OTHER))
                .toList();
        if (!abilities.isEmpty()) {
            createToken(bee, user, RandomUtil.getRandomElement(abilities), location);
        }
    }

    public void createToken(Bee bee, User user,
                            AbstractAbility ability, Location location) {
        ability.setTimeCreated(System.currentTimeMillis());
        ability.setLocation(location);
        var bees = user.getBees();
        bees.addAbility(ability);

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_TOKEN_SPAWN, user,
                ability.getId(),
                gameWorldService.getGameWorld(user.getPlayer().getWorld()).getName(),
                ability.getItemTexture(),
                bees.indexOf(bee),
                location.getX(),
                location.getY(),
                location.getZ()
        );

        new UserTokenSpawnEvent<>(user, ability).callEvent();
    }

}
