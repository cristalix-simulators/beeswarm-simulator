package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerClickGuideNPC2Listener {

    @GenericEventHandler
    public void onPlayerClickGuideNPC(UserClickGuideNPCEvent event) {
        if (event.getNpcIndex() != 2) return;

        var user = event.getGamePlayer();
        if (user.getPollen() == 0) event.setBranchIndex(0);
        else if (user.getLeaderboardData().getOrDefault(LeaderboardKey.BATTLE_POINTS, 0D) == 0) event.setBranchIndex(1);
        else event.setBranchIndex(2);
    }

}
