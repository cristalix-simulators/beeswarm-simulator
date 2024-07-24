package dev.matswuuu.beeswarm.hud.bind;

import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.input.KeyPress;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BindManager implements Manager {

    Set<Bind> binds = new HashSet<>();

    @NonFinal
    long last;

    public void register(Bind... binds) {
        this.binds.addAll(Arrays.asList(binds));
    }

    public void register(Collection<? extends Bind> binds) {
        this.binds.addAll(binds);
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(KeyPress.class, event -> {
            val key = event.getKey();

            if (key == Keyboard.KEY_B) {
//                singleShopManager.open();
                return;
            }

            for (val bind : binds) {
                if (bind.getKey() == key) {
                    val current = System.currentTimeMillis();
                    if (current - last < 1_500) return;
                    last = current; // move to cooldown service

                    bind.onPress();
                }
            }
        });
    }

}
