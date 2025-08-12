package dev.matswuuu.beeswarm.structure;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.dialog.data.Dialog;
import gg.cristalix.wada.component.dialog.data.DialogAnswer;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StructureService {

    Wada wada;
    Map<String, Structure> structures;

    @PostConstruct
    public void createStructures() {
        for (var structure : structures.values()) {
            var name = structure.getName();
            var id = structure.getId();
            var localizedName = I18NPattern.STRUCTURE_LOCALIZED_NAME_PATTERN.formatted(name);

            var dialog = Dialog.builder()
                    .title(localizedName)
                    .focused(true)
                    .answerDelay(0)
                    .addDialogLine(I18NPattern.STRUCTURE_INFORMATION_PATTERN.formatted(name))
                    .addAnswerOption(
                            DialogAnswer.builder()
                                    .text(structure.getAnswer())
                                    .onPlayerChoice(p -> playerPressStructure(p, structure))
                                    .build()
                    )
                    .addAnswerOption(
                            DialogAnswer.builder()
                                    .text(I18N.BEESWARM_STRUCTURE_CLOSE)
                                    .onPlayerChoice(p -> wada.getDialogManager().remove(p))
                                    .build()
                    )
                    .build();

            var npcModule = wada.getFlexibleNPCManager();
            var npc = FlexibleNPC.builder()
                    .customName(I18NPattern.STRUCTURE_NPC_NAME_PATTERN.formatted(id))
                    .location(structure.getLocation().clone().add(0.5, 0, 0.5))
                    .skinFromUrl(Utils.getPngStorageUrl("npc/structure/" + id + "-npc"))
                    .onPlayerRightClick((p, _) -> wada.getDialogManager().show(dialog, p))
                    .build();
            npcModule.add(npc);
        }
    }

    private void playerPressStructure(Player player, Structure structure) {
        var user = GamePlayerUtil.getGamePlayer(player);
        var id = structure.getId();
        var map = user.getCooldownMap();

        var current = System.currentTimeMillis();
        var next = map.get(id);
        if (next != null && next - current > 1_000) {
            var timeLeft = TimeFormatter.ofMilliseconds(next - current)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_COOLDOWN, timeLeft);
            return;
        }

        new UserPressStructureEvent<>(user, structure).callEvent();
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserPressStructure(UserPressStructureEvent<?> event) {
        var user = event.getGamePlayer();
        var structure = event.getStructure();
        user.getCooldownMap().put(structure.getId(),
                System.currentTimeMillis() + structure.getCooldown());
    }

    @SuppressWarnings("unchecked")
    public <T extends Structure> T getStructure(String structureId) {
        return (T) structures.get(structureId);
    }

}