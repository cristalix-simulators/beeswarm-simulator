package dev.matswuuu.beeswarm.hive.bee.ability;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.JsonUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.GlobalSerializers;

import java.util.Map;
import java.util.Random;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AbilityService {

    GameWorldService gameWorldService;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonAbilities;

    @SneakyThrows
    public AbstractAbility createAbility(String name) {
        var entry = jsonAbilities.get(name);
        return (AbstractAbility) JsonUtil.fromJson(entry.getKey(), entry.getValue());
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

        ModTransferManager.get().send("bss:spawn_bee_token", user,
                ability.getId(),
                gameWorldService.getGameWorld(user.getPlayer().getWorld()).getName(),
                ability.getTexture(),
                bee.getIndex(),
                location.getX(),
                location.getY(),
                location.getZ()
        );

        new TokenSpawnEvent<>(user, ability).callEvent();
    }

}
