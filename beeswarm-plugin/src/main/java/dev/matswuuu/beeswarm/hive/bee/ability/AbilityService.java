package dev.matswuuu.beeswarm.hive.bee.ability;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.game.sound.SoundManager;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AbilityService {

    GameWorldService gameWorldService;
    SoundManager soundManager;
    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonAbilities;

    @GenericEventHandler
    public void onUserCollectToken(UserCollectTokenEvent<AbstractAbility> event) {
        soundManager.playSound(event.getGamePlayer(), event.getToken().getSound());
    }

    @SneakyThrows
    public AbstractAbility createAbility(String name) {
        var entry = jsonAbilities.get(name);
        return (AbstractAbility) objectMapper.readValue(entry.getValue().toString(), entry.getKey());
    }

    public void createToken(Bee bee, User user,
                            AbstractAbility.AbilityType type, Location location) {
        var pollenAbilities = bee.getAbilities().stream()
                .filter(a -> (a.getType() == type) || (a.getType() == AbstractAbility.AbilityType.OTHER))
                .toList();
        if (pollenAbilities.isEmpty()) return;

        var random = new Random();
        var ability = pollenAbilities.get(random.nextInt(pollenAbilities.size()));
        createToken(bee, user, ability, location);
    }

    public void createToken(Bee bee, User user,
                            AbstractAbility ability, Location location) {
        ability.setTimeCreated(System.currentTimeMillis());
        ability.setLocation(location);

        ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_TOKEN_SPAWN, user,
                ability.getId(),
                gameWorldService.getGameWorld(user.getPlayer().getWorld()).getName(),
                ability.getItemTexture(),
                user.getBees().indexOf(bee),
                location.getX(),
                location.getY(),
                location.getZ()
        );

        new UserTokenSpawnEvent<>(user, ability).callEvent();
    }

}
