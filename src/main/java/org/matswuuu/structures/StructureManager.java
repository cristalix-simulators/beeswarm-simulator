package org.matswuuu.structures;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.event.UserJoinEvent;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.field.Field;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.structures.antaccessor.AntAccessor;
import org.matswuuu.structures.blender.Blender;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.build.models.Point;

import javax.inject.Singleton;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManager implements InitializableManager {

    Map<UUID, Structure> structures = new HashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerUserChannel("bss:structure_press", this::structurePress);
    }

    public void addStructure(Structure structure) {
        structures.put(structure.getUuid(), structure);
    }

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        val outData = new AdvancedModTransfer();

        for (val v : structures.values())
            outData.writeString(v.getWorld())
                    .writeUUID(v.getUuid())
                    .writeDouble(v.getX1())
                    .writeDouble(v.getY1())
                    .writeDouble(v.getZ1())
                    .writeDouble(v.getX2())
                    .writeDouble(v.getY2())
                    .writeDouble(v.getZ2());

        outData.send("bss:load_structures", player);
    }

    private void structurePress(User user, AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val structure = structures.get(uuid);

        val time = user.getCooldowns().get(structure.getUuid());
        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown()) {
                Utils.sendMessage(user, "beeswarm.command.cooldown");
                return;
            }
        }

        new UserPressStructureEvent(user, structure).callEvent();
    }

}
