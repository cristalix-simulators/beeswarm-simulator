package dev.matswuuu.beeswarm.listener.amulet.history;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.beeswarm.service.amulet.history.AmuletHistoryService;
import dev.matswuuu.beeswarm.service.amulet.upgrade.AmuletUpgradeService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcAmuletEventListener {

    AmuletHistoryService amuletHistoryService;
    AmuletUpgradeService amuletUpgradeService;
    Wada wada;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!npc.getKey().equals("amulet-master")) return;

        var dialogManager = wada.getDialogModule();
        var dialogue = dialogManager.dialogBuilder()
                .focused(true)
                .addDialog(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_TEXT)
                .addAnswer(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_1, player -> {
                    dialogManager.dialogBuilder()
                            .focused(true)
                            .addDialog(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_2_TEXT)
                            .build()
                            .send(player);
                })
                .addAnswer(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_2, player -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    amuletHistoryService.openAmuletHistory(gamePlayer);
                })
                .addAnswer(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_3, player -> {
                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                    amuletUpgradeService.openUpgradeScreen(gamePlayer);
                })
                .build();
        dialogue.send(event.getPlayer());
    }

}
