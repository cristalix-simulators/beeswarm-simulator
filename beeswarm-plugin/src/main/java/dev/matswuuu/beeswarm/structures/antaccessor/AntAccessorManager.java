package dev.matswuuu.beeswarm.structures.antaccessor;

import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structures.StructureExecutor;
import dev.matswuuu.beeswarm.structures.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
