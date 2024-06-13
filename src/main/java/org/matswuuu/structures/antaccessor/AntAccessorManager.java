package org.matswuuu.structures.antaccessor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.ItemManager;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;

@RequiredStructure(clazz = AntAccessor.class)
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntAccessorManager implements StructureExecutor<AntAccessor> {

    WorldManager worldManager;
    UserRepository userRepository;
    StructureManager structureManager;
    ItemManager itemManager;
    AntChallengeManager antChallengeManager;

    @Override
    public void initialize() {
        val location = worldManager.getLocation("antaccessor");
        structureManager.createStructure(new AntAccessor(location));
    }

    @Override
    public boolean execute(User user, AntAccessor structure) {
        val items = user.getItems();
        val antPass = itemManager.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            MessageUtil.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            return false;
        }

        userRepository.changeItemAmount(user, antPass, -1);

        antChallengeManager.start(user);

        return false;
    }

}
