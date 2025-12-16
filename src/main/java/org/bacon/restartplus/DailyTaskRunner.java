package org.bacon.restartplus;

import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import com.mojang.brigadier.ParseResults;
import net.minecraft.server.command.ServerCommandSource;

import java.time.*;
import java.util.concurrent.*;

public class DailyTaskRunner {

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final MinecraftServer server;
    private final LocalTime restartTime;

    public DailyTaskRunner(MinecraftServer server, LocalTime restartTime) {
        this.server = server;
        this.restartTime = restartTime;
    }

    private void runCommand(String command) {
        ServerCommandSource source = server.getCommandSource().withSilent();

        ParseResults<ServerCommandSource> parseResults =
                server.getCommandManager().getDispatcher().parse(command, source);

        server.getCommandManager().execute(parseResults, command);
    }



    private void runPreRestartTasks() {
        sendMessage("Server restarting in 5 minutes!");

        scheduler.schedule(
                () -> server.execute(() -> runCommand("save-all flush")),
                3, TimeUnit.MINUTES
        );

        scheduler.schedule(() ->
                        server.execute(() -> sendMessage("Server restarting in 1 minute!")),
                4, TimeUnit.MINUTES
        );

        long delaySeconds = TimeUnit.MINUTES.toSeconds(4) + 50;

        scheduler.schedule(
                () -> server.execute(() -> sendMessage("Server restarting in 10 seconds!")),
                delaySeconds,
                TimeUnit.SECONDS
        );

        scheduler.schedule(() -> {
            server.execute(() -> server.stop(false));
            scheduler.shutdown();
        }, 5, TimeUnit.MINUTES);
    }

    private void sendMessage(String msg) {
        server.getPlayerManager().broadcast(Text.literal(msg), false);
    }


    public void start() {
        long initialDelay = computeInitialDelay();
        long period = TimeUnit.DAYS.toSeconds(1);

        scheduler.scheduleAtFixedRate(
                () -> server.execute(this::runPreRestartTasks),
                initialDelay,
                period,
                TimeUnit.SECONDS
        );
    }

    private long computeInitialDelay() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = LocalDateTime.of(LocalDate.now(), restartTime);

        if (now.isAfter(nextRun)) {
            nextRun = nextRun.plusDays(1);
        }

        return Duration.between(now, nextRun).getSeconds();
    }
}
