package org.matswuuu.structures.dispenser;

import com.google.gson.JsonElement;
import dev.matswuuu.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@ConfigurationProperties("structure")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DispenserManager implements StructureExecutor<Dispenser> {

    StructureService structureService;
    UserRepository userRepository;

    @NonFinal
    List<Dispenser> dispensers;

    @PostConstruct
    public void init() {
        for (var dispenser : dispensers)
            structureService.createStructure(dispenser);
    }

    @Override
    public boolean execute(User user, Dispenser structure) {
        userRepository.changeItemAmount(user, structure.getItems());
        MessageUtil.sendMessage(user, "beeswarm.success");
        return true;
    }

    @Override
    public Class<Dispenser> getStructureClass() {
        return Dispenser.class;
    }

}
