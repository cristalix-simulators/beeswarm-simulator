package dev.matswuuu.beeswarm.mod.service.token;

import dev.matswuuu.beeswarm.mod.data.token.Token;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.entity.EntityDespawn;
import dev.xdark.clientapi.event.entity.EntitySpawn;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.*;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TokenService implements Manager {

    Collection<EntityPlayer> players = new HashSet<>();
    Map<UUID, Token> tokens = new HashMap<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            tokens.values().forEach(Token::remove);
            tokens.clear();
        });
        Enginex.registerEvent(EntitySpawn.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EntityPlayer) {
                players.add((EntityPlayer) entity);
            }
        });
        Enginex.registerEvent(EntityDespawn.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof EntityPlayer) {
                players.remove((EntityPlayer) entity);
            }
        });
        Enginex.registerEvent(GameTickPost.class, event -> {
            val currentPlayer = Enginex.getPlayer();
            if (!players.contains(currentPlayer)) players.add(currentPlayer);

            for (val e : new HashSet<>(tokens.entrySet())) {
                val uuid = e.getKey();
                val token = e.getValue();

                if (token.isExpired()) {
                    removeToken(uuid);
                    token.remove();
                    continue;
                }

                for (val player : players) {
                    if (token.intersects(player)) {
                        token.onCollect(player);
                        removeToken(uuid);
                        break;
                    }
                }
            }
        });
    }

    public void spawnToken(Token token) {
        val previous = tokens.put(token.getUuid(), token);
        if (previous != null) previous.remove();
        token.setSpawnTime(System.currentTimeMillis());
        WorldContext.add(token);
    }

    public void removeToken(UUID uuid) {
        tokens.remove(uuid);
    }

    @SuppressWarnings("unchecked")
    public <T extends Token> Collection<T> getTokens(Class<T> type) {
        return (Collection<T>) tokens.values().stream()
                .filter(t -> type.isAssignableFrom(t.getClass()))
                .collect(Collectors.toList());
    }

}
