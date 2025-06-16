package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeService implements Manager {

    List<ClientBee> bees = new ArrayList<>(Collections.nCopies(50, null));
    List<ClientEntity> targetMobs = new ArrayList<>();
    SettingsService settingsService;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val hide = settingsService.getBoolean(Settings.HIDE_BEES);

            for (val bee : bees) {
                if (bee == null) continue;
                val hidden = bee.isHidden();
                if (!hidden && hide) {
                    bee.hide();
                } else if (hidden && !hide) {
                    bee.show();
                }
            }
        });
    }

    public ClientBee getBee(int index) {
        return index >= bees.size() ? null : bees.get(index);
    }

    public void createBee(ClientBee bee) {
        val index = bee.getIndex();
        val oldBee = bees.set(index, bee);
        if (oldBee != null) new EntityDieEvent<>(oldBee).call();
        new EntitySpawnEvent<>(bee).call();
    }

    public void addTarget(ClientEntity target) {
        if (!targetMobs.contains(target)) targetMobs.add(target);
    }

    public void removeTarget(ClientEntity target) {
        targetMobs.remove(target);
    }

}
