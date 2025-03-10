package dev.matswuuu.beeswarm.listener.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.DialogSettings;
import ru.cristalix.wada.module.dialog.DialogType;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcAmuletEventListener {

    AmuletService amuletService;
    Wada wada;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        System.out.println(123);
        if (!npc.getKey().equals("amulet-master")) return;
        System.out.println(456);
        var dialogManager = wada.getDialogModule();
        var dialogue = dialogManager.dialogBuilder()
                .addDialog(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_TEXT)
                .addAnswer(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_1, player -> {
                    dialogManager.dialogBuilder()
                            .addDialog(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_2_TEXT)
                            .build()
                            .send(player);
                })
                .addAnswer(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_2, player -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    amuletService.openAmuletHistory(gamePlayer);
                })
                .build();
        dialogue.send(event.getPlayer());
    }

}
