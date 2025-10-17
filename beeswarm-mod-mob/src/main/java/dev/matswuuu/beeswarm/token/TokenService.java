package dev.matswuuu.beeswarm.token;

import dev.matswuuu.beeswarm.world.event.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.lifecycle.GameTickPost;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TokenService implements Manager {

    Map<UUID, Token> tokens = new ConcurrentHashMap<>();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            tokens.values().forEach(Token::remove);
            tokens.clear();
        });
        Enginex.registerEvent(GameTickPost.class, event -> {
            val players = Enginex.getWorld().getLoadedEntityList().stream()
                    .filter(entity -> entity instanceof EntityPlayer)
                    .map(entity -> (EntityPlayer) entity)
                    .collect(Collectors.toSet());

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

    @Override
    public void disable() {
        tokens.values().forEach(Token::remove);
        tokens.clear();
    }

    public void spawnToken(Token token) {
        val previous = tokens.put(token.getUuid(), token);
        if (previous != null) previous.remove();
        token.setSpawnTime(System.currentTimeMillis());
        token.spawn();
    }

    public void removeToken(UUID uuid) {
        tokens.remove(uuid);
    }

    public Token getToken(UUID id) {
        return tokens.get(id);
    }

    @SuppressWarnings("unchecked")
    public <T extends Token> Collection<T> getTokens(Class<T> type) {
        return (Collection<T>) tokens.values().stream()
                .filter(t -> type.isAssignableFrom(t.getClass()))
                .collect(Collectors.toList());
    }

}
