package dev.matswuuu.beeswarm.structure.dispenser;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("structure")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserPressDispenserListener {

    UserRepository userRepository;

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Dispenser> event) {
        new RewardUserEvent(event.getGamePlayer(), I18N.BEESWARM_STRUCTURE_DISPENSER_GOT_ITEMS)
                .setItems(event.getStructure().getItems())
                .callEvent();
    }

}
