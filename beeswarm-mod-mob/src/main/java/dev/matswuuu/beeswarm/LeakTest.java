package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.token.Token;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.chat.Chat;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LeakTest implements Manager {

    Map<Entity, Long> remove = new HashMap<>();

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
//            val world = Enginex.getWorld();
//
//            val iterator = remove.entrySet().iterator();
//            while (iterator.hasNext()) {
//                val entry = iterator.next();
//                if (entry.getValue() < System.currentTimeMillis()) {
//                    world.removeEntity(entry.getKey());
//                    iterator.remove();
//                }
//            }
//
//            for (int i = 0; i < 500; i++) {
//                val entity = Enginex.getClientApi().entityProvider().newEntity(EntityProvider.ARMOR_STAND, world);
//                entity.teleport(RandomUtils.nextInt(-25, 25), 110, RandomUtils.nextInt(-25, 25));
//                entity.setNoGravity(true);
//                entity.setInvisible(false);
//                world.spawnEntity(entity);
//                remove.put(entity, System.currentTimeMillis() + 1);
//
//                val nbt = entity.getCustomNbt();
//                nbt.put("bedrockModel2", String.format(Token.PATH, "focus-test"));
//            }
        });
    }

}
