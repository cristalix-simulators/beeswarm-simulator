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
import java.sql.Struct;
import java.util.*;
import java.util.function.Consumer;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManager implements Manager {

    Map<UUID, Structure> structures = new HashMap<>();

    public void addStructure(Structure structure) {
        val answers = structure.getDialogue().getAnswers();
        answers.add(1, new AbstractMap.SimpleEntry<>(structure.getAnswer(), p -> structurePress(p, structure)));

        structures.put(structure.getUuid(), structure);
    }

    private void structurePress(Player player, Structure structure) {
        User user = player.getBungeePlayer();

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
