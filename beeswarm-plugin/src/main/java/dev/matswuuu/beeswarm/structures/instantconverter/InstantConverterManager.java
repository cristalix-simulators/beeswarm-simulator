package dev.matswuuu.beeswarm.structures.instantconverter;

import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structures.StructureExecutor;
import dev.matswuuu.beeswarm.structures.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InstantConverterManager implements StructureExecutor<InstantConverter> {

    GameWorldService gameWorldService;
    StructureService structureService;
    UserRepository userRepository;
    ItemService itemService;

    public void initialize() {
        var id = 0;

        for (var e : gameWorldService.getAllPoints("converter").entrySet()) {
            var point = e.getKey();
            var v3 = point.getV3();
            var location = new Location(e.getValue().getWorld(), v3.getX(), v3.getY(), v3.getZ());

            structureService.createStructure(new InstantConverter(id++, location));
        }
    }

    @Override
    public boolean execute(User user, InstantConverter structure) {
        var items = user.getItems();
        var ticket = itemService.getItem("ticket");

        if (!items.containsKey(ticket)) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            return false;
        }

        if (convert(user)) {
            userRepository.changeItemAmount(user, ticket, -1);
            return true;
        }

        return false;
    }

    @Override
    public Class<InstantConverter> getStructureClass() {
        return InstantConverter.class;
    }

    public boolean convert(User user) {
        var pollen = user.getPollen();

        if (pollen == 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }

}
