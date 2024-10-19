package dev.matswuuu.beeswarm.launcher;

import dev.matswuuu.beeswarm.launcher.command.CommandService;
import lombok.SneakyThrows;

public class Main {

    @SneakyThrows
    public static void main(String[] args) {
        var configuration = ConfigurationLoader.loadConfiguration("config.json");

        var realmService = new RealmService();
        realmService.setConfiguration(configuration);
        realmService.init();

        var commandService = new CommandService(realmService);
        commandService.init();
    }

}