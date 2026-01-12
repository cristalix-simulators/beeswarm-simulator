package dev.matswuuu.beeswarm.amulet.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.amulet.menu.AmuletRemoveMenu;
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

    AmuletUpgradeMenu upgradeMenu;
    AmuletRemoveMenu removeMenu;
    Wada wada;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("amulet-master")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var dialog = Dialog.builder()
                .focused(true)
                .addDialogLine(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_TEXT)
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_AMULET_MASTER_1_ANSWER_3)
                                .onPlayerChoice(_ -> upgradeMenu.open(gamePlayer))
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text("Я хочу переработать свои амулеты")
                                .onPlayerChoice(_ -> removeMenu.open(gamePlayer))
                                .build()
                )
                .build();
        wada.getDialogManager().show(dialog, event.getPlayer());
    }

}
