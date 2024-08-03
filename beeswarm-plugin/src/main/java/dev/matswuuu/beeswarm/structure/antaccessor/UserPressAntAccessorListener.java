package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserPressAntAccessorListener {

    GameWorldService gameWorldService;
    UserRepository userRepository;
    StructureService structureService;
    ItemService itemService;
    AntChallengeManager antChallengeManager;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("antaccessor");
        structureService.createStructure(new AntAccessor(location));
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<AntAccessor> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();
        var antPass = itemService.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            MessageUtil.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            event.setCancelled(true);
            return;
        }

        userRepository.changeItemAmount(user, antPass, -1);
        antChallengeManager.start(user);
    }

}
