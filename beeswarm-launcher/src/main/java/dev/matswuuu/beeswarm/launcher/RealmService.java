package dev.matswuuu.beeswarm.launcher;

import dev.matswuuu.beeswarm.launcher.configuration.Configuration;
import dev.matswuuu.beeswarm.launcher.util.CommandUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Класс, отвечающий за жизнь реалмов.
 */
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealmService {

    @Getter
    final Map<String, Set<Integer>> runningRealms = new HashMap<>();

    ScheduledExecutorService scheduledExecutor;
    @Setter
    Configuration configuration;

    private String getWindowName(String realmType, int realmId) {
        return "%s:%s".formatted(realmType, realmId);
    }

    /**
     * @param variables Системные переменные для данного реалма
     * @param stopIfRunning true - остановит реалм, если он запущен
     *                      и не находится в {@link Configuration#deathlessRealms}
     */
    @SneakyThrows
    private void run(Map<String, Object> variables,
                     boolean stopIfRunning) {
        var realmType = (String) variables.get("REALM_TYPE");
        var realmId = (int) variables.get("REALM_ID");

        if (runningRealms.getOrDefault(realmType, Set.of()).contains(realmId) &&
                !stopIfRunning) return;

//        killWindow(realmType, realmId, false);

        var workingDirectory = configuration.directory();
        workingDirectory = "%s/%s".formatted(workingDirectory, variables.get("LOCAL_DIRECTORY"));
        variables.put("WORKING_DIRECTORY", workingDirectory);

        var processName = getWindowName(realmType, realmId);
        var stringVariables = variables.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        // убираем .0, чтобы Integer.parseInt() правильно работал
                        // (используется при старте CoreAPI)
                        e -> String.valueOf(e.getValue()).replace(".0", "")
                ));

        // Создаем временный файл, в который записываем
        // переменные среды для реалма, чтобы потом
        // экспортировать их в новом tmux окне
        var tempFile = File.createTempFile(processName, ".properties");
        var properties = new Properties();
        stringVariables.forEach(properties::setProperty);
        properties.store(new FileWriter(tempFile), null);

        // Создаем папку с логами
        new File("logs").mkdirs();

        var processBuilder = new ProcessBuilder(
                "bash",
                "%s/tmux.sh".formatted(configuration.directory()),
                "-d", configuration.getRunJarScriptFile(),
                "-s", tempFile.getAbsolutePath(),
                "-p", "%s/logs".formatted(configuration.directory())
        );
        processBuilder.inheritIO();
        processBuilder.directory(new File(workingDirectory))
                .environment().putAll(stringVariables);

        log.info("Starting {}", processName);
        processBuilder.start();
        runningRealms.computeIfAbsent(realmType, _ -> new HashSet<>()).add(realmId);

        Thread.sleep(15_000);
    }

    private void startSessions(boolean stopIfRunning) {
        // Создаем для каждого типа реалма новую сессию
        for (var realmType : configuration.getRealmTypes()) {
            killAllWindows(realmType);
            CommandUtil.execute("tmux", "new-session", "-d", "-s", realmType);
        }

        // Запускаем каждый реалм
        for (var realm : configuration.getRealms())
            run(realm, stopIfRunning);
    }

    private void killAllWindows(String realmType) {
        runningRealms.remove(realmType);
        for (var realmId : runningRealms.getOrDefault(realmType, Set.of()))
            killWindow(realmType, realmId, false);
    }

    public void killWindow(String realmType, int realmId,
                            boolean ignoreDeathlessness) {
        if (!ignoreDeathlessness &&
                configuration.deathlessRealms().contains(realmId)) return;
        if (!runningRealms.containsKey(realmType)) return;

        runningRealms.get(realmType).remove(realmId);
        var windowName = getWindowName(realmType, realmId);
        CommandUtil.execute("tmux", "kill-window", "-t", windowName);
    }

    public void restartScheduler(boolean stopIfRunning) {
        if (scheduledExecutor != null) scheduledExecutor.shutdown();
        scheduledExecutor = Executors.newSingleThreadScheduledExecutor();

        startSessions(stopIfRunning);

        var period = configuration.restartPeriod().toMillis();
        scheduledExecutor.scheduleAtFixedRate(() -> {
            log.info("Restarting!");
            startSessions(true);
        }, period, period, TimeUnit.MILLISECONDS);
    }

    public void init() {
        restartScheduler(true);

        var shutdownHook = new Thread(this::destroy);
        Runtime.getRuntime().addShutdownHook(shutdownHook);
    }

    public void destroy() {
        scheduledExecutor.shutdown();
        for (var realmType : configuration.getRealmTypes()) {
            runningRealms.remove(realmType);
            CommandUtil.execute("tmux", "kill-session", "-t", realmType);
        }
    }

}
