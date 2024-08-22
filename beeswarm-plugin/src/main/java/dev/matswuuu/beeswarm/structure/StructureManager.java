package dev.matswuuu.beeswarm.structure;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StructureManager implements Listener {

    Wada wada;

    public void createStructure(Structure structure) {
        var localizedName = structure.getLocalizedName();
        var dialogueModule = wada.getDialogModule();
        var informationDialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .focused(true)
                .addDialog(structure.getInformation())
                .build();

        var dialogue = dialogueModule.dialogBuilder()
                .title(localizedName)
                .focused(true)
                .delayBeforeAnswer(0)
                .addAnswer("beeswarm.structure.findoutmore", informationDialogue::send)
                .addAnswer(structure.getAnswer().getText(), p -> playerPressStructure(p, structure))
                .build();

        var npcModule = wada.getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(structure.getLocation())
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/structureskin"))
                .onPlayerRightClick(dialogue::send)
                .build();
        npcModule.addNpc(npc);
    }

    private void playerPressStructure(Player player, Structure structure) {
        var user = UserUtil.getUser(player);
        var id = structure.getId();
        var map = user.getCooldownMap();

        if (map.containsKey(id) && map.get(id) > System.currentTimeMillis()) {
            MessageUtil.sendMessage(user, "beeswarm.command.cooldown");
            return;
        }

        log.debug("{} user pressed structure {}", user.getId(), structure.getId());
        new UserPressStructureEvent<>(user, structure).callEvent();
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserPressStructure(UserPressStructureEvent<?> event) {
        var user = event.getGamePlayer();
        var structure = event.getStructure();
        user.getCooldownMap().put(structure.getId(),
                System.currentTimeMillis() + structure.getCooldown());
    }

}