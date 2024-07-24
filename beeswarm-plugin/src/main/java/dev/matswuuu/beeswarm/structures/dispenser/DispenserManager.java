package dev.matswuuu.beeswarm.structures.dispenser;

import dev.matswuuu.beeswarm.structures.StructureExecutor;
import dev.matswuuu.beeswarm.structures.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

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
        // todo: wait until builders finished maps =(
//        for (var dispenser : dispensers)
//            structureService.createStructure(dispenser);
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
