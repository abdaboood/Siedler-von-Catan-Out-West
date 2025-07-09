package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.uniks.stp25.storage.UserSettings;

import java.io.File;

public class PersistenceService {

    // ------ Constants ------ //

    private final String USER_SETTING_FILE_NAME;
    private static final String APP_NAME = "blackfoot_out_west";
    private final File USER_SETTINGS_FILE;
    private final ObjectMapper objectMapper;

    // ------ Constructor ------ //

    public PersistenceService(String userId) {
        objectMapper = new ObjectMapper();
        USER_SETTING_FILE_NAME = userId + "_settings.json";

        USER_SETTINGS_FILE = getUserSettingsFile();
    }

    // ------ Methods ------//

    private File getUserSettingsFile() {
        String os = System.getProperty("os.name").toLowerCase();
        File configDir;

        // gets filepath depending on operating system
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            configDir = new File(appData, APP_NAME);
        } else if (os.contains("mac")) {
            String userHome = System.getProperty("user.home");
            configDir = new File(userHome, "Library/Application Support/" + APP_NAME);
        } else {
            // Linux, Unix etc.
            String userHome = System.getProperty("user.home");
            configDir = new File(userHome, ".config/" + APP_NAME.toLowerCase());
        }

        // create folder if needed
        if (!configDir.exists()) {
            boolean success = configDir.mkdirs();
            if (!success) {
                throw new RuntimeException("Directory could not be created");
            }
        }

        return new File(configDir, USER_SETTING_FILE_NAME);
    }

    public void saveUserSettings(UserSettings settings) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(USER_SETTINGS_FILE, settings);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public UserSettings loadUserSettings() {
        if (!USER_SETTINGS_FILE.exists()) {
            return new UserSettings();
        }
        try {
            return objectMapper.readValue(USER_SETTINGS_FILE, UserSettings.class);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserSettings();
        }
    }
}
