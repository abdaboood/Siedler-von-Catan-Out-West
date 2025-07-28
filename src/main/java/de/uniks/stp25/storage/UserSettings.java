package de.uniks.stp25.storage;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class UserSettings {
    private boolean knightCardUsed = false;

    // ------ Constants ------ //
    @JsonIgnore
    public final int MIN_ROLL_TIME = 10;
    @JsonIgnore
    public final int MAX_ROLL_TIME = 60;
    @JsonIgnore
    public final int MIN_BUILD_TIME = 30;
    @JsonIgnore
    public final int MAX_BUILD_TIME = 120;

    // ------ Params ------ //

    /**
     * The time (in seconds) the user has to roll his dice in the game:
     * min = 10 (MIN_ROLL_TIME), max = 60 (MAX_ROLL_TIME)
     */
    public int rollTime = 30;

    /**
     * Shows if the timer for roll is enabled.
     * true = enabled, false = disabled
     */
    public boolean rollTimeIsEnabled = true;

    /**
     * The time (in seconds) the user has to place buildings in the game:
     * min = 30 (MIN_BUILD_TIME), max = 120 (MAX_BUILD_TIME)
     */
    public int buildTime = 60;

    /**
     * Shows if the timer for build is enabled.
     * true = enabled, false = disabled
     */
    public boolean buildTimeIsEnabled = true;

    // ------ Constructor ------ //

    @Inject
    public UserSettings() {
        // Default constructor
    }

    // ------ Getter Methods ------ //

    public int getRollTime() {
        return rollTime;
    }

    public boolean isRollTimeIsEnabled() {
        return rollTimeIsEnabled;
    }

    public int getBuildTime() {
        return buildTime;
    }

    public boolean isBuildTimeIsEnabled() {
        return buildTimeIsEnabled;
    }

    // ------ Setter Methods ------ //

    /**
     * Sets the rollTime for the userSettings
     *
     * @param rollTime The time (in seconds) the user has to roll his dice in the game:
     * min = 10 (MIN_ROLL_TIME), max = 60 (MAX_ROLL_TIME), disabled = null
     */
    public void setRollTime(int rollTime) {
        if (MIN_ROLL_TIME <= rollTime && MAX_ROLL_TIME >= rollTime) {
            this.rollTime = rollTime;
        } else {
            throw new IllegalArgumentException("rollTime should be " + MIN_ROLL_TIME + " at minimum and " + MAX_ROLL_TIME + " at maximum");
        }
    }

    public void setRollTimeIsEnabled(boolean rollTimeIsEnabled) {
        this.rollTimeIsEnabled = rollTimeIsEnabled;
    }

    /**
     * Sets the buildTime for the userSettings
     *
     * @param buildTime The time (in seconds) the user has to place buildings in the game:
     * min = 30 (MIN_BUILD_TIME), max = 120 (MAX_BUILD_TIME), disabled = null
     */
    public void setBuildTime(int buildTime) {
        if (MIN_BUILD_TIME <= buildTime && MAX_BUILD_TIME >= buildTime) {
            this.buildTime = buildTime;
        } else {
            throw new IllegalArgumentException("buildTime should be " + MIN_BUILD_TIME + " at minimum and " + MAX_BUILD_TIME + " at maximum");
        }
    }

    public void setBuildTimeIsEnabled(boolean buildTimeIsEnabled) {
        this.buildTimeIsEnabled = buildTimeIsEnabled;
    }
    public boolean isKnightCardUsed() {
        return knightCardUsed;
    }

    public void setKnightCardUsed(boolean used) {
        this.knightCardUsed = used;}
}
