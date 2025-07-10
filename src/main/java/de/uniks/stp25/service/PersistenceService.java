package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.uniks.stp25.storage.UserSettings;
import org.jetbrains.annotations.Nullable;

import java.io.File;

public class PersistenceService {

    // ------ Constants ------ //

    private String USER_SETTING_FILE_NAME;
    private static final String APP_NAME = "blackfoot_out_west";
    private File userSettingsFile;
    private final ObjectMapper objectMapper;

    // ------ Constructor ------ //

    /**
     * A service used to save the userSettings to a local file
     *
     * @param userId The ID of the user, provided by the server.
     *               If the userId is null, no userSettingsFile will be initialized, and has to be set manually.
     *               This may lead to a NullPointerException while saving and loading.
     */
    public PersistenceService(@Nullable String userId) {
        objectMapper = new ObjectMapper();

        if (userId != null) {
            USER_SETTING_FILE_NAME = userId + "_settings.json";
            userSettingsFile = getUserSettingsFile();
        }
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

    /**
     * This sets the File, the userSettings are saved to.
     * This should not be used carelessly,
     * it is recommended to use the default Path provided by getUserSettingsFile() and the constructor.
     *
     * @param userSettingsFile File, the userSettings are saved to
     */
    public void setUserSettingsFile(File userSettingsFile) {
        this.userSettingsFile = userSettingsFile;
    }
}
