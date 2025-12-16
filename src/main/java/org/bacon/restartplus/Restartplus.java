package org.bacon.restartplus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bacon.restartplus.ConfigManager.Config;

import java.io.File;
import java.time.LocalTime;

public class Restartplus implements ModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger("restartplus");
    private static final String configPath = "config/RestartPlus.properties";
    private static final String defaultConfig =
            "autoRestart = false\n" +
                    "restartTime = 06:30 #24 hour time ONLY. The mod will STOP your server at this time, and your shell/batch script must restart it.";

    private boolean shouldRun = false;
    private LocalTime restartTime;

    @Override
    public void onInitialize() {
        LOGGER.info("Loading restartplus config...");
        ConfigManager configManager = new ConfigManager();
        File file = new File(configPath);

        if (!file.exists()) {
            configManager.writeFile(configPath, defaultConfig);
            LOGGER.info("Created config file at {}", configPath);
        }

        String configContents = configManager.readFile(configPath);
        Config config = configManager.parseConfig(configContents);

        if (!config.shouldRun) {
            LOGGER.info("Auto restart disabled in config - not scheduling restarts.");
            shouldRun = false;
        } else {
            restartTime = LocalTime.parse(config.time);  // e.g. "06:30" or "4:30"

            shouldRun = true;
            LOGGER.info("Configured auto restart at {}", restartTime);
        }

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (!shouldRun) {
                return;
            }

            LOGGER.info("RestartPlus: scheduling daily stop at {}", restartTime);
            DailyTaskRunner runner = new DailyTaskRunner(server, restartTime);
            runner.start();
        });
    }
}
