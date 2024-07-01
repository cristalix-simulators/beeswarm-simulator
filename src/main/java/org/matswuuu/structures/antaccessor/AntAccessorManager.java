package org.matswuuu.structures.antaccessor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.ItemService;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;

@RequiredStructure(clazz = AntAccessor.class)
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntAccessorManager implements StructureExecutor<AntAccessor> {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    StructureManager structureManager;
    ItemService itemService;
    AntChallengeManager antChallengeManager;

    @Override
    public void initialize() {
//        val location = beeSwarmWorldService.getLocation("antaccessor");
//        structureManager.createStructure(new AntAccessor(location));
    }

    @Override
    public boolean execute(User user, AntAccessor structure) {
        val items = user.getItems();
        val antPass = itemService.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            MessageUtil.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            return false;
        }

        userRepository.changeItemAmount(user, antPass, -1);

        antChallengeManager.start(user);

        return false;
    }

}
