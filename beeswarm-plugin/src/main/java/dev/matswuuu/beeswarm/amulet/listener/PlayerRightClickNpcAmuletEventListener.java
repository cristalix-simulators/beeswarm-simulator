package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.amulet.service.history.AmuletHistoryService;
import dev.matswuuu.beeswarm.amulet.service.upgrade.AmuletUpgradeService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.dialog.data.Dialog;
import gg.cristalix.wada.component.dialog.data.DialogAnswer;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcAmuletEventListener {

    AmuletHistoryService amuletHistoryService;
    AmuletUpgradeService amuletUpgradeService;
    Wada wada;

    @GenericEventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("amulet-master")) return;

        var dialog = Dialog.builder()
                .focused(true)
                .addDialogLine(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_TEXT)
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_1)
                                .onPlayerChoice(player -> {
                                    var dialog2 = Dialog.builder()
                                            .focused(true)
                                            .addDialogLine(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_2_TEXT)
                                            .build();
                                    wada.getDialogManager().show(dialog2, player);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_2)
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    amuletHistoryService.openAmuletHistory(gamePlayer);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_3)
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    amuletUpgradeService.openUpgradeScreen(gamePlayer);
                                })
                                .build()
                )
                .build();
        wada.getDialogManager().show(dialog, event.getPlayer());
    }

}
