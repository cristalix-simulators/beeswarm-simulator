package org.matswuuu.structures.antaccessor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.game.world.GameWorld;
import dev.matswuuu.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.ItemService;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntAccessorManager implements StructureExecutor<AntAccessor> {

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

    @Override
    public boolean execute(User user, AntAccessor structure) {
        var items = user.getItems();
        var antPass = itemService.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            MessageUtil.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            return false;
        }

        userRepository.changeItemAmount(user, antPass, -1);
        antChallengeManager.start(user);

        return false;
    }

    @Override
    public Class<AntAccessor> getStructureClass() {
        return AntAccessor.class;
    }

}
