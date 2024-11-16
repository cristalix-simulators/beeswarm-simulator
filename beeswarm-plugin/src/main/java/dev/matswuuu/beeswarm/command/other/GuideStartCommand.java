package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.guide.GuideNPC;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Command(
        aliases = "guide",
        description = "beeswarm.command.guide.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GuideStartCommand {

    GuideService guideService;

    @Cooldown(value = 3, id = "guide")
    @CommandHandler
    public void execute(@Sender User sender) {
        if (sender.getGuideState().getCurrentNpc() != -1) return;
        guideService.start(sender, 0);
    }

}
