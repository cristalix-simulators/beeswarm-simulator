package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Command(
        aliases = "glossary-bee",
        description = "beeswarm.command.open-glossary-bee-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenBeeGlossaryScreenCommand {

    List<BeeType> beeTypes;

    @Cooldown(value = 5, id = "glossary-bee-screen")
    @CommandHandler
    public void execute(@Sender Player sender) {
        var comparator = Comparator.comparing(type -> ((BeeType) type).getRarity());
        var types = new ArrayList<>(beeTypes);
        types.sort(comparator);

        ModTransferManager.get().send(ModTransferChannel.GLOSSARY_BEE_LOAD, sender, types);
    }

}
