package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.uniks.stp25.storage.UserSettings;

import java.io.File;

public class PersistenceService {

    // ------ Constants ------ //

    private String USER_SETTING_FILE_NAME;
    private static final String APP_NAME = "blackfoot_out_west";
    private File userSettingsFile;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ------ Constructor ------ //

    /**
     * A service used to save the userSettings to a local file
     *
     * @param userId The ID of the user, provided by the server.
     */
    public PersistenceService(String userId) {
        USER_SETTING_FILE_NAME = userId + "_settings.json";
        userSettingsFile = getUserSettingsFile();
    }

    /**
     * A service used to save the userSettings to a local file
     *
     * @param userSettingsSaveFile The File the userSettings will be saved to and loaded from.
     *                             It is recommended to use the default Pth provided by this service using the userId.
     */
    public PersistenceService(File userSettingsSaveFile) {
        userSettingsFile = userSettingsSaveFile;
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
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(userSettingsFile, settings);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public UserSettings loadUserSettings() {
        if (!userSettingsFile.exists()) {
            return new UserSettings();
        }
        try {
            return objectMapper.readValue(userSettingsFile, UserSettings.class);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserSettings();
        }
    }
}
