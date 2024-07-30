package dev.matswuuu.beeswarm.structures;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StructureService {

    Map<Class<? extends Structure>, StructureExecutor<Structure>> structureExecutors;
//    CooldownService cooldownService;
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

//        if (cooldownService.isOnCooldown(user, id)) {
//            MessageUtil.sendMessage(user, "beeswarm.command.cooldown");
//            return;
//        }

        log.info("{}({}) user pressed structure {}",
                player.getName(), user.getId(), structure.getId());

        new UserPressStructureEvent<>(user, structure).callEvent();
        var executor = structureExecutors.get(structure.getClass());
        var success = executor.execute(user, structure);
//        if (success) cooldownService.cooldown(user, id, structure.getCooldown(), true);
    }

}