package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Command(
        aliases = "createbee",
        description = "beeswarm.command.create-bee.description",
        permissions = "beeswarm.admin"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CreateBeeCommand {

    EggService eggService;

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                        @Completer(BeeTypeCompleter.class) String beeType,
                        @DefaultValue @Range(min = 0) long bond
    ) {
        var index = (int) ObjectUtils.countNotNull(target.getBees());
        if (index > 0) index++;
        eggService.hatch(beeType, target, index, bond);
    }

    @TabCompleter
    @Component
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class BeeTypeCompleter {

        List<String> beeTypes;

        @Autowired
        public BeeTypeCompleter(List<BeeType> beeTypes) {
            this.beeTypes = beeTypes.stream()
                    .map(BeeType::getName)
                    .toList();
        }

        @CompleterHandler
        public List<String> complete() {
            return beeTypes;
        }

    }

}
