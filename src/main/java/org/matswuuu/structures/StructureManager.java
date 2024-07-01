package org.matswuuu.structures;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.injection.GuiceInjector;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.CooldownManager;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;

import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class StructureManager implements InitializableManager {

    Map<Class<? extends Structure>, StructureExecutor<Structure>> executors = new HashMap<>();
    GuiceInjector guiceInjector;
    CooldownManager cooldownManager;

    @SuppressWarnings("unchecked")
    @Override
    public void initialize() {
        for (val executor : guiceInjector.getInstances(StructureExecutor.class)) {
            val annotation = executor.getClass().getAnnotation(RequiredStructure.class);
            Objects.requireNonNull(annotation, "Missing required @RequiredStructure annotation");

            val clazz = annotation.clazz();
            if (executors.containsKey(clazz)) throw new RuntimeException(STR."Duplicate executor for class \{clazz}");

            executors.put(clazz, executor);
        }
    }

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
                .delayBeforeAnswer(0)
                .addAnswer("beeswarm.structure.findoutmore", informationDialogue::send)
                .addAnswer(structure.getAnswer().getText(), p -> playerPressStructure(p, structure))
                .build();

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .name(localizedName)
                .location(structure.getLocation())
                .skinFromUrl(Utils.getPngStorageUrl("entity/other/structureskin"))
                .onPlayerRightClick(dialogue::send)
                .build();
        npcModule.addNpc(npc);
    }

    private void playerPressStructure(Player player, Structure structure) {
        User user = player.getBungeePlayer();
        val id = structure.getId();

        if (cooldownManager.isOnCooldown(user, id)) {
            MessageUtil.sendMessage(user, "beeswarm.command.cooldown");
            return;
        }

        log.info("{}({}) user pressed structure {}",
                player.getName(), user.getId(), structure.getId());

        val executor = executors.get(structure.getClass());
        val success = executor.execute(user, structure);
        if (success) cooldownManager.cooldown(user, id, structure.getCooldown(), true);
    }

}