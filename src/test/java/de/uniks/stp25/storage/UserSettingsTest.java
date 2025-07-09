package de.uniks.stp25.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserSettings Tests")
public class UserSettingsTest {
    UserSettings userSettings = new UserSettings();

    @BeforeEach
    public void initNewTest() {
        userSettings = new UserSettings();
    }

    @Test
    @DisplayName("RollTime Test")
    public void rollTimeTest() {
        int oldRollTime = userSettings.rollTime;

        // Test get
        assertEquals(userSettings.rollTime, userSettings.getRollTime());

        // Test set (with wrong values)
        assertThrows(RuntimeException.class, () -> userSettings.setRollTime(userSettings.MIN_ROLL_TIME-1));
        assertEquals(oldRollTime, userSettings.rollTime);

        assertThrows(RuntimeException.class, () -> userSettings.setRollTime(userSettings.MAX_BUILD_TIME+1));
        assertEquals(oldRollTime, userSettings.rollTime);

        // Test set (with correct values (MAX, MIN, MIDDLE))
        userSettings.setRollTime(userSettings.MAX_ROLL_TIME);
        assertNotEquals(oldRollTime, userSettings.rollTime);
        assertEquals(userSettings.MAX_ROLL_TIME, userSettings.rollTime);
        oldRollTime = userSettings.getRollTime();

        userSettings.setRollTime(userSettings.MIN_ROLL_TIME);
        assertNotEquals(oldRollTime, userSettings.rollTime);
        assertEquals(userSettings.MIN_ROLL_TIME, userSettings.rollTime);
        oldRollTime = userSettings.getRollTime();

        userSettings.setRollTime((userSettings.MAX_ROLL_TIME - userSettings.MIN_ROLL_TIME) / 2);
        assertNotEquals(oldRollTime, userSettings.rollTime);
        assertEquals((userSettings.MAX_ROLL_TIME - userSettings.MIN_ROLL_TIME) / 2, userSettings.rollTime);
    }

    @Test
    @DisplayName("BuildTime Test")
    public void buildTimeTest() {
        int oldBuildTime = userSettings.buildTime;

        // Test get
        assertEquals(userSettings.buildTime, userSettings.getBuildTime());

        // Test set (with wrong values)
        assertThrows(RuntimeException.class, () -> userSettings.setBuildTime(userSettings.MIN_BUILD_TIME-1));
        assertEquals(oldBuildTime, userSettings.buildTime);

        assertThrows(RuntimeException.class, () -> userSettings.setBuildTime(userSettings.MAX_BUILD_TIME+1));
        assertEquals(oldBuildTime, userSettings.buildTime);

        // Test set (with correct values (MAX, MIN, MIDDLE))
        userSettings.setBuildTime(userSettings.MAX_BUILD_TIME);
        assertNotEquals(oldBuildTime, userSettings.buildTime);
        assertEquals(userSettings.MAX_BUILD_TIME, userSettings.buildTime);
        oldBuildTime = userSettings.getBuildTime();

        userSettings.setBuildTime(userSettings.MIN_BUILD_TIME);
        assertNotEquals(oldBuildTime, userSettings.buildTime);
        assertEquals(userSettings.MIN_BUILD_TIME, userSettings.buildTime);
        oldBuildTime = userSettings.getBuildTime();

        userSettings.setBuildTime((userSettings.MAX_BUILD_TIME - userSettings.MIN_BUILD_TIME) / 2);
        assertNotEquals(oldBuildTime, userSettings.buildTime);
        assertEquals((userSettings.MAX_BUILD_TIME - userSettings.MIN_BUILD_TIME) / 2, userSettings.buildTime);
    }

    @Test
    @DisplayName("RollTimeIsEnabled Test")
    public void rollTimeIsEnabledTest() {
        boolean oldRollTimeIsEnabled = userSettings.rollTimeIsEnabled;

        // Test get
        assertEquals(userSettings.rollTimeIsEnabled, userSettings.isRollTimeIsEnabled());

        // Test set
        userSettings.setRollTimeIsEnabled(!userSettings.rollTimeIsEnabled);
        assertEquals(!oldRollTimeIsEnabled, userSettings.rollTimeIsEnabled);
        assertNotEquals(oldRollTimeIsEnabled, userSettings.rollTimeIsEnabled);
    }

    @Test
    @DisplayName("BuildTimeIsEnabled Test")
    public void buildTimeIsEnabledTest() {
        boolean oldBuildTimeIsEnabled = userSettings.buildTimeIsEnabled;

        // Test get
        assertEquals(userSettings.buildTimeIsEnabled, userSettings.isBuildTimeIsEnabled());

        // Test set
        userSettings.setBuildTimeIsEnabled(!userSettings.buildTimeIsEnabled);
        assertEquals(!oldBuildTimeIsEnabled, userSettings.buildTimeIsEnabled);
        assertNotEquals(oldBuildTimeIsEnabled, userSettings.buildTimeIsEnabled);
    }
}
