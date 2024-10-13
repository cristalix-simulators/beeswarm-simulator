package dev.matswuuu.beeswarm.structure;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class StructureService {

    Wada wada;
    Map<String, Structure> structures;

    @PostConstruct
    public void createStructures() {
        for (var structure : structures.values()) {
            var name = structure.getName();
            var localizedName = I18NPattern.STRUCTURE_LOCALIZED_NAME_PATTERN.formatted(name);
            var information = I18NPattern.STRUCTURE_INFORMATION_PATTERN.formatted(name);

            var dialogueModule = wada.getDialogModule();
            var informationDialogue = dialogueModule.dialogBuilder()
                    .title(localizedName)
                    .focused(true)
                    .addDialog(information)
                    .build();

            var dialogue = dialogueModule.dialogBuilder()
                    .title(localizedName)
                    .focused(true)
                    .delayBeforeAnswer(0)
                    .addAnswer(I18N.BEESWARM_STRUCTURE_FIND_OUT_MORE, informationDialogue::send)
                    .addAnswer(structure.getAnswer(), p -> playerPressStructure(p, structure))
                    .build();

            var npcModule = wada.getFlexibleNPCManager();
            var npc = npcModule.npcBuilder()
                    .name(localizedName)
                    .location(structure.getLocation())
                    .skinFromUrl(Utils.getPngStorageUrl("entity/other/structure-skin"))
                    .onPlayerRightClick(dialogue::send)
                    .build();
            npcModule.addNpc(npc);
        }
    }

    private void playerPressStructure(Player player, Structure structure) {
        var user = UserUtil.getUser(player);
        var id = structure.getId();
        var map = user.getCooldownMap();

        var current = System.currentTimeMillis();
        var next = map.get(id);
        if (next != null && next > current) {
            var timeLeft = TimeFormatter.ofMilliseconds(next - current)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            I18n.sendTranslatableMessage(player, I18N.BEESWARM_STRUCTURE_COOLDOWN, timeLeft);
            return;
        }

        log.debug("{} user pressed structure {}", user.getId(), structure.getId());
        new UserPressStructureEvent<>(user, structure).callEvent();
    }

    @SuppressWarnings("unchecked")
    public <T extends Structure> T getSingleStructure(Class<T> structureClass) {
        return (T) structures.values().stream()
                .filter(structureClass::isInstance)
                .findFirst()
                .orElse(null);
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserPressStructure(UserPressStructureEvent<?> event) {
        var user = event.getGamePlayer();
        var structure = event.getStructure();
        user.getCooldownMap().put(structure.getId(),
                System.currentTimeMillis() + structure.getCooldown());
    }

}