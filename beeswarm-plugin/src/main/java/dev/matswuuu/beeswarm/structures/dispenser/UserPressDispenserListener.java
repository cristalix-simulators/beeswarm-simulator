package dev.matswuuu.beeswarm.structures.dispenser;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.structures.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@ConfigurationProperties("structure")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserPressDispenserListener implements Listener {

    StructureService structureService;
    UserRepository userRepository;

    @NonFinal
    List<Dispenser> dispensers;

    @PostConstruct
    public void init() {
        // todo: wait until builders finished maps =(
//        for (var dispenser : dispensers)
//            structureService.createStructure(dispenser);
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Dispenser> event) {
        var user = event.getGamePlayer();
        new ItemAmountChangeEvent<>(user, event.getStructure().getItems()).callEvent();
        MessageUtil.sendMessage(user, "beeswarm.success");
        event.setSucceed(true);
    }

}
