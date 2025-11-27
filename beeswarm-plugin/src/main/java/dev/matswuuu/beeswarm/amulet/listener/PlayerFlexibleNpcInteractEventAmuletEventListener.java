package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.amulet.menu.AmuletRemoveMenu;
import dev.matswuuu.beeswarm.amulet.menu.AmuletStashMenu;
import dev.matswuuu.beeswarm.amulet.menu.AmuletHistoryMenu;
import dev.matswuuu.beeswarm.amulet.menu.AmuletUpgradeMenu;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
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
public class PlayerFlexibleNpcInteractEventAmuletEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    AmuletHistoryMenu historyMenu;
    AmuletUpgradeMenu upgradeMenu;
    AmuletStashMenu stashMenu;
    AmuletRemoveMenu removeMenu;
    Wada wada;

    @Override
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
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    stashMenu.open(gamePlayer);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_2)
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    historyMenu.open(gamePlayer);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_3)
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    upgradeMenu.open(gamePlayer);
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text("Я хочу удалить свои амулеты")
                                .onPlayerChoice(player -> {
                                    var gamePlayer = GamePlayerUtil.getGamePlayer(player);
                                    removeMenu.open(gamePlayer);
                                })
                                .build()
                )
                .build();
        wada.getDialogManager().show(dialog, event.getPlayer());
    }

}
