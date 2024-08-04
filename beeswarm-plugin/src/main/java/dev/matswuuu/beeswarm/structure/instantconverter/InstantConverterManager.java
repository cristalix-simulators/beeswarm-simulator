package dev.matswuuu.beeswarm.structure.instantconverter;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InstantConverterManager implements Listener {

    GameWorldService gameWorldService;
    StructureService structureService;
    UserRepository userRepository;

    @PostConstruct
    public void init() {
        var id = 0;

        for (var e : gameWorldService.getAllPoints("converter").entrySet()) {
            var v3 = e.getKey().getV3();
            var location = new Location(e.getValue().getWorld(), v3.getX(), v3.getY(), v3.getZ());
            structureService.createStructure(new InstantConverter(id++, location));
        }
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<InstantConverter> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        if (!items.containsKey(ItemName.TICKET)) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            event.setCancelled(true);
            return;
        }

        if (convert(user)) userRepository.changeItemAmount(user, ItemName.TICKET, -1);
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
