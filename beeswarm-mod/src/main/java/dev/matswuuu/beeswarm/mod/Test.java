package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.data.token.Token;
import dev.matswuuu.beeswarm.mod.service.token.TokenService;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.render.*;
import dev.xdark.clientapi.render.*;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Test implements Manager {

    Collection<Token> tokens = new ArrayList<>();
    TokenService tokenService;

    @Override
    public void initialize() {
//        Enginex.getTimerManager().every(10, self -> {
//            for (val t : tokens) {
//                t.remove();
//            }
//            tokens.clear();
//        });

        Enginex.registerEvent(ChatSend.class, event -> {
            new AmuletRestorationScreen().open();

//            try {
//                val num = Integer.parseInt(event.getMessage());
//                for (int i = 0; i < num; i++) {
//                    val token = new Token("impale", UUID.randomUUID(), TimeUnit.SECONDS.toMillis(10));
////                    tokens.add(token);
//
//                    token.setPos(new V3(RandomUtils.nextInt(-20, 20), 105, RandomUtils.nextInt(-20, 20)));
//                    tokenService.spawnToken(token);
//                }
//            } catch (Exception e) {
//
//            }
        });
    }

}
