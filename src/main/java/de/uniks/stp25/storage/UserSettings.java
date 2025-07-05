package de.uniks.stp25.storage;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class UserSettings {

    // ------ Constants ------ //

    public final int MIN_ROLL_TIME = 10;
    public final int MAX_ROLL_TIME = 60;
    public final int MIN_BUILD_TIME = 30;
    public final int MAX_BUILD_TIME = 120;

    // ------ Params ------ //

    /**
     * The time (in seconds) the user has to roll his dice in the game:
     * min = 10 (MIN_ROLL_TIME), max = 60 (MAX_ROLL_TIME), disabled = null
     */
    private Integer rollTime = 30;

    /**
     * The time (in seconds) the user has to place buildings in the game:
     * min = 30 (MIN_BUILD_TIME), max = 120 (MAX_BUILD_TIME), disabled = null
     */
    private Integer buildTime = 60;

    // ------ Constructor ------ //

    @Inject
    public UserSettings() {
        // Default constructor
        // TODO load userSettings from saveFile
    }

    // ------ Getter Methods ------ //

    public int getRollTime() {
        return rollTime;
    }

    public int getBuildTime() {
        return buildTime;
    }

    // ------ Setter Methods ------ //

    /**
     * Sets the rollTime for the userSettings
     *
     * @param rollTime The time (in seconds) the user has to roll his dice in the game:
     * min = 10 (MIN_ROLL_TIME), max = 60 (MAX_ROLL_TIME), disabled = null
     */
    public void setRollTime(Integer rollTime) {
        if (rollTime == null || (MIN_ROLL_TIME <= rollTime && MAX_ROLL_TIME <= rollTime)) {
            this.rollTime = rollTime;
        } else {
            throw new RuntimeException("rollTime should be " + MIN_ROLL_TIME + " at minimum and " + MAX_ROLL_TIME + " at maximum");
        }
    }

    /**
     * Sets the buildTime for the userSettings
     *
     * @param buildTime The time (in seconds) the user has to place buildings in the game:
     * min = 30 (MIN_BUILD_TIME), max = 120 (MAX_BUILD_TIME), disabled = null
     */
    public void setBuildTime(Integer buildTime) {
        if (buildTime == null || (MIN_BUILD_TIME <= buildTime && MAX_BUILD_TIME <= buildTime)) {
            this.buildTime = buildTime;
        } else {
            throw new RuntimeException("buildTime should be " + MIN_BUILD_TIME + " at minimum and " + MAX_BUILD_TIME + " at maximum");
        }
    }
}
