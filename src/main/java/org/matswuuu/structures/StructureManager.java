package org.matswuuu.structures;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;

import javax.inject.Singleton;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManager implements Manager {

    Map<UUID, Structure> structures = new HashMap<>();

    public void addStructure(Structure structure) {
        val answers = structure.getDialogue().getAnswers();
        answers.add(1, new AbstractMap.SimpleEntry<>(
                structure.getAnswer().getString(), p -> structurePress(p, structure)));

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
