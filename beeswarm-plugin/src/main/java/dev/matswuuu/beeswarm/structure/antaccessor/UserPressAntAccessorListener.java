package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.structure.StructureManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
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

    GameWorldService gameWorldService;
    UserRepository userRepository;
    StructureManager structureManager;
    AntChallengeManager antChallengeManager;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("ant-accessor");
        structureManager.createStructure(new AntAccessor(location));
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<AntAccessor> event) {
        var user = event.getGamePlayer();

        if (!user.getItems().containsKey(ItemName.ANT_PASS)) {
            MessageUtil.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            event.setCancelled(true);
            return;
        }

        userRepository.changeItemAmount(user, ItemName.ANT_PASS, -1);

        var countingModule = Wada.get().getCountingModule();
        countingModule.counting(user.getPlayer(), "§e3", "§62", "§c1", "§cSTART!");
        antChallengeManager.start(user);
    }

}
