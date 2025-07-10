package de.uniks.stp25.service;

import de.uniks.stp25.storage.UserSettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PersistenceService Tests")
public class PersistenceServiceTest {

    PersistenceService persistenceService = new PersistenceService(null);
    private File tempFile;

    @BeforeEach
    public void setup() {
        try {
            tempFile = File.createTempFile("test-settings", ".json");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        tempFile.deleteOnExit(); // automatisch löschen, wenn JVM beendet wird
        persistenceService.setUserSettingsFile(tempFile);
    }

    @Test
    @DisplayName("Save and load Tests")
    void testSaveAndLoadSettings() {
        UserSettings original = new UserSettings();
        original.setBuildTime(42);
        original.setRollTime(42);
        original.setBuildTimeIsEnabled(false);
        original.setRollTimeIsEnabled(false);

        persistenceService.saveUserSettings(original);
        UserSettings loaded = persistenceService.loadUserSettings();

        assertEquals(original.getBuildTime(), loaded.getBuildTime());
        assertEquals(original.getRollTime(), loaded.getRollTime());
        assertEquals(original.isBuildTimeIsEnabled(), loaded.isBuildTimeIsEnabled());
        assertEquals(original.isRollTimeIsEnabled(), loaded.isRollTimeIsEnabled());
    }

    @Test
    @DisplayName("Load with default Tests")
    void testLoadReturnsDefaultWhenFileMissing() {
        assertTrue(tempFile.delete());
        UserSettings loaded = persistenceService.loadUserSettings();
        UserSettings defaultSettings = new UserSettings();
        assertNotNull(loaded);

        // test for default values
        assertEquals(defaultSettings.isRollTimeIsEnabled(), loaded.isRollTimeIsEnabled());
        assertEquals(defaultSettings.isBuildTimeIsEnabled(), loaded.isBuildTimeIsEnabled());
        assertEquals(defaultSettings.getRollTime(), loaded.getRollTime());
        assertEquals(defaultSettings.getBuildTime(), loaded.getBuildTime());
    }
}
