package org.matswuuu.structures;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.matswuuu.user.CooldownService;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StructureService {

    Map<Class<? extends Structure>, StructureExecutor<Structure>> structureExecutors;
    UserDataService userDataService;
    CooldownService cooldownService;

    public void createStructure(Structure structure) {
        var localizedName = structure.getLocalizedName();
        var dialogueModule = Wada.get().getDialogModule();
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

        var npcModule = Wada.get().getFlexibleNPCManager();
        var npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(structure.getLocation())
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/structureskin"))
                .onPlayerRightClick(dialogue::send)
                .build();
        npcModule.addNpc(npc);
    }

    private void playerPressStructure(Player player, Structure structure) {
        var user = userDataService.getUser(player);
        var id = structure.getId();

        if (cooldownService.isOnCooldown(user, id)) {
            MessageUtil.sendMessage(user, "beeswarm.command.cooldown");
            return;
        }

        log.info("{}({}) user pressed structure {}",
                player.getName(), user.getId(), structure.getId());

        var executor = structureExecutors.get(structure.getClass());
        var success = executor.execute(user, structure);
        if (success) cooldownService.cooldown(user, id, structure.getCooldown(), true);
    }

}