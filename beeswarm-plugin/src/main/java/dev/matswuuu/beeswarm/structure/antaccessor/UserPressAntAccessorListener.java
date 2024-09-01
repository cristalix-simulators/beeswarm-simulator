package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserPressAntAccessorListener implements Listener {

    UserRepository userRepository;
    AntChallengeManager antChallengeManager;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<AntAccessor> event) {
        var user = event.getGamePlayer();

        if (!user.getItems().containsKey(ItemName.ANT_PASS)) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_CHALLENGE_ANT_NOT_ENOUGH_PASSES);
            event.setCancelled(true);
            return;
        }

        userRepository.changeItemAmount(user, ItemName.ANT_PASS, -1);

        var countingModule = Wada.get().getCountingModule();
        countingModule.counting(user.getPlayer(), "§e3", "§62", "§c1", "§cSTART!");
        antChallengeManager.start(user);
    }

}
