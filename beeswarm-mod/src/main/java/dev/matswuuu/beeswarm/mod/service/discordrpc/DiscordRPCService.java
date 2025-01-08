package dev.matswuuu.beeswarm.mod.service.discordrpc;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DiscordRPCService implements Manager {

    @AutowiredBean
    WorldService worldService;

    @Override
    public void initialize() {
        val clientApi = Enginex.getClientApi();
        val discordRpc = clientApi.discordRpc();
        val languageManager = clientApi.languageManager();

        Enginex.getTimerManager().every(5, self -> {
            var worldName = String.format(
                    I18NPattern.WORLD_LOCALIZED_NAME_PATTERN, worldService.getWorldName());
            worldName = languageManager.getCurrentLocale().formatMessage(worldName);
            discordRpc.updateState(worldName);
        });
    }

}
