package dev.matswuuu.beeswarm.item.modifier.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.item.modifier.ItemModifierMenu;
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
public class PlayerFlexibleNpcInteractBlacksmithEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    ItemModifierMenu itemModifierMenu;
    Wada wada;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("blacksmith")) return;

        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);
        var dialog = Dialog.builder()
                .focused(true)
                .addDialogLine(I18N.BEESWARM_DIALOGUE_BLACKSMITH_0_TEXT)
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_BLACKSMITH_0_ANSWER_0)
                                .onPlayerChoice(_ -> {
                                    try {
                                        itemModifierMenu.openSelection(gamePlayer);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                })
                                .build()
                )
                .addAnswerOption(
                        DialogAnswer.builder()
                                .text(I18N.BEESWARM_DIALOGUE_BLACKSMITH_0_ANSWER_1)
                                .onPlayerChoice(_ -> itemModifierMenu.openChange(gamePlayer))
                                .build()
                )
                .build();
        wada.getDialogManager().show(dialog, player);
    }

}
