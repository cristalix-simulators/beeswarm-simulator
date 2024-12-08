package dev.matswuuu.beeswarm.structure.instantconverter;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InstantConverterManager {

    UserRepository userRepository;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<InstantConverter> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        if (!items.containsKey(ItemName.TICKET)) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_TICKETS);
            event.setCancelled(true);
            return;
        }

        if (convert(user)) userRepository.changeItemAmount(user, ItemName.TICKET, -1);
        else event.setCancelled(true);
    }

    public boolean convert(User user) {
        var pollen = user.getPollen();

        if (pollen == 0) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_STRUCTURE_INSTANT_CONVERTER_NOT_ENOUGH_POLLEN);
            return false;
        }

        var honey = pollen * user.getStats().get(Stats.HONEY_PER_POLLEN);
        var userLeaderboardData = user.getLeaderboardData();
        userLeaderboardData.merge(LeaderboardKey.TOTAL_HONEY, (long) honey, Long::sum);
        user.setHoney(user.getHoney() + honey);
        user.setPollen(0);

        return true;
    }

}
