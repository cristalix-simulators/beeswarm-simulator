package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Command(
        aliases = "glossary",
        description = "beeswarm.command.open-glossary-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlossaryScreenCommand {

    List<BeeType> beeTypes;

    @Cooldown(value = 1, id = "glossary-screen")
    @CommandHandler
    public void execute(@Sender Player sender,
                        @DefaultValue int pageIndex) {
        var sorted = new ArrayList<>(beeTypes);
        beeTypes.sort(Comparator.comparing(BeeType::rarity));

        var args = new ArrayList<>();
        args.add(pageIndex);

        for (var type : sorted) {
            Collections.addAll(args,
                    type.name(),
                    type.rarity().ordinal()
            );
        }

        ModTransferManager.get().send(ModTransferChannel.GLOSSARY_PAGE_LOAD, sender, args.toArray());
    }

}
