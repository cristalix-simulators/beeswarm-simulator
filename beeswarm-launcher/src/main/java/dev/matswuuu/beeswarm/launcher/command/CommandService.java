package dev.matswuuu.beeswarm.launcher.command;

import dev.matswuuu.beeswarm.launcher.ConfigurationLoader;
import dev.matswuuu.beeswarm.launcher.RealmService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CommandService {

    Map<String, Consumer<String[]>> commands = new HashMap<>();
    RealmService realmService;

    private void registerCommand(String command,
                                 Consumer<String[]> consumer) {
        if (commands.containsKey(command))
            throw new IllegalStateException("Command already registered: %s".formatted(command));

        commands.put(command, consumer);
    }

    private void execute(String input) {
        var args = input.split(" ");
        var commandName = args[0].toLowerCase();
        if (commandName.isEmpty()) return;

        var command = commands.get(commandName);
        if (command == null) {
            log.error("Unknown command `{}`", commandName);
            return;
        }

        var commandArgs = Arrays.copyOfRange(args, 1, args.length);
        command.accept(commandArgs);
    }

    public void init() {
        registerCommand("exit", (_) -> System.exit(0));
        registerCommand("restart", (_) -> realmService.restartScheduler(true));
        registerCommand("reload", (_) -> {
            var configuration = ConfigurationLoader.loadConfiguration("config.json");
            realmService.setConfiguration(configuration);
            realmService.restartScheduler(false);
        });
        registerCommand("kill", (args) -> {
            if (args.length < 2) {
                log.error("No arg found for REALM_TYPE or REALM_iD");
                return;
            }

            realmService.killWindow(args[0], Integer.parseInt(args[1]), true);
        });
        registerCommand("running", (_) ->
                log.info("Running realms: {}", realmService.getRunningRealms()));

        var scanner = new Scanner(System.in);

        while (true) {
            execute(scanner.nextLine());
            System.out.print("> ");
        }
    }

}
