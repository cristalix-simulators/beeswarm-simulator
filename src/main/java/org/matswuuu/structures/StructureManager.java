package org.matswuuu.structures;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;

import javax.inject.Singleton;

@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManager implements Manager {

    public void createStructure(Structure structure) {
        val localizedName = structure.getLocalizedName();
        val dialogueModule = Wada.get().getDialogModule();
        val informationDialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .focused(true)
                .addDialog(structure.getInformation())
                .build();

        val dialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .focused(true)
                .addDialog(structure.getDialogueText())
                .addAnswer("beeswarm.structure.findoutmore", informationDialogue::send)
                .addAnswer(structure.getAnswer().getText(), p -> playerPressStructure(p, structure))
                .build();

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(structure.getLocation())
                .onPlayerRightClick(dialogue::send)
                .build();
        npcModule.addNpc(npc);
    }

    private void playerPressStructure(Player player, Structure structure) {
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
