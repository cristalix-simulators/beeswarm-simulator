package dev.matswuuu.beeswarm.structure.dispenser;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("structure")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserPressDispenserListener {

    RewardService rewardService;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Dispenser> event) {
        var gamePlayer = event.getGamePlayer();
        var structure = event.getStructure();
        rewardService.reward(gamePlayer, I18N.BEESWARM_STRUCTURE_DISPENSER_GOT_ITEMS, null, structure.getRewards());
    }

}
