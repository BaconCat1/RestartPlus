package org.bacon.restartplus;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.logging.Logger;

public class ConfigManager {
    private static final Logger LOGGER = Logger.getLogger(ConfigManager.class.getName());
    public String readFile(String path){
        try (FileReader reader = new FileReader(path)){
            StringBuilder sb = new StringBuilder();
            int ch;
            while ((ch = reader.read()) != -1){
                sb.append((char) ch);
            }
            return sb.toString();
        } catch (IOException e) {
            LOGGER.severe("Error reading file" + e);
            LOGGER.severe("Returning default!!!");
            return null;
        }
    }
    public void writeFile(String path, String text) {
        try (FileWriter writer = new FileWriter(path)) {
            writer.write(text);
        } catch (IOException e) {
            LOGGER.severe("Failed to write file "+e.getMessage());
        }
    }
    public static class Config {
        public boolean shouldRun;
        public String time;

        public Config(boolean shouldRun, String time) {
            this.shouldRun = shouldRun;
            this.time = time;
        }
    }
    public Config parseConfig(String contents){
        boolean shouldRun = false;
        String time = null;

        for (String line : contents.split("\n")) {
            line = line.trim();
            if (line.startsWith("autoRestart")){
                String value = line.split("=")[1].trim();
                shouldRun = Boolean.parseBoolean(value);
            }
            if (line.startsWith("restartTime")){
                String value = line.split("=")[1].trim();
                time = value.split("#")[0].trim();
            }
        }
        return new Config(shouldRun, time);
    }
}
