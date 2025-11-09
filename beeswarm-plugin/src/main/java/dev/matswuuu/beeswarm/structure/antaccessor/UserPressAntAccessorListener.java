package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.data.item.ItemName;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.counting.data.Counting;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserPressAntAccessorListener {

    BeeSwarmGamePlayerService playerService;
    AntChallengeService antChallengeService;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<AntAccessor> event) {
        var user = event.getGamePlayer();

        if (!user.getItems().containsKey(ItemName.ANT_PASS)) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_CHALLENGE_ANT_NOT_ENOUGH_PASSES);
            event.setCancelled(true);
            return;
        }

        playerService.addItem(user, ItemName.ANT_PASS, -1);

        var counting = Counting.builder()
                .messages("§e3", "§62", "§c1", "§cSTART!")
                .build();
        Wada.get().getCountingManager().show(counting, user.getPlayer());
        antChallengeService.startChallenge(user);
    }

}
