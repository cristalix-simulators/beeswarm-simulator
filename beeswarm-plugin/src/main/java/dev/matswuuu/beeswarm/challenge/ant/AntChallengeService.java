package dev.matswuuu.beeswarm.challenge.ant;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeRoundStartEvent;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeService {

    @Getter
    Map<UUID, PlayerAntChallengeData> active = new HashMap<>();
    AntChallengeConfiguration challengeConfiguration;

    private void teleportPlayer(Player player) {
        var antField = challengeConfiguration.getAntField();
        var mid = antField.getBoundingBox().getMid().clone().add(0, 1, 0);
        player.teleport(mid);
    }

    public PlayerAntChallengeData getData(UUID playerId) {
        return active.get(playerId);
    }

    public void startChallenge(User user) {
        var duration = challengeConfiguration.getDuration().toMillis();
        var data = new PlayerAntChallengeData(duration, challengeConfiguration.getRequirementPerRound());
        active.put(user.getId(), data);

        teleportPlayer(user.getPlayer());

        startRound(user);
        ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_START, user, duration);
    }

    public void endChallenge(UUID playerId) {
        var data = active.remove(playerId);
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        if (data != null && gamePlayer != null) {
            new AntChallengeEndEvent(gamePlayer, data).callEvent();
            ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_END, gamePlayer);
        }
    }

    public void startRound(User user) {
        var data = getData(user.getId());
        new AntChallengeRoundStartEvent(user, data).callEvent();
        ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_NEW_ROUND, user,
                data.getRound(), data.getRequired());
    }

}
