package de.uniks.stp25.service;

import javafx.scene.image.Image;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import java.util.List;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for ResourceService.
 * Tests all static methods that load various images and resources.
 *
 * Note: This test class focuses on testing the behavior without mocking static methods
 * to avoid dependency on mockito-inline. Dice tests are simplified to test the logic
 * rather than the exact resource loading.
 */
@ExtendWith(ApplicationExtension.class)
@DisplayName("ResourceService Tests")
class ResourceServiceTest {

    @Test
    @DisplayName("Should load user image successfully")
    void testLoadUser() {
        // When
        Image userImage = ResourceService.loadUser();

        // Then
        assertNotNull(userImage, "User image should not be null");
        assertEquals(USER_PATH, userImage.getUrl(), "User image URL should match USER_PATH constant");
        assertTrue(userImage.isBackgroundLoading(), "User image should be loaded in background");
    }

    @Test
    @DisplayName("Should load ready image successfully")
    void testLoadReady() {
        // When
        Image readyImage = ResourceService.loadReady();

        // Then
        assertNotNull(readyImage, "Ready image should not be null");
        assertEquals(READY_PATH, readyImage.getUrl(), "Ready image URL should match READY_PATH constant");
        assertTrue(readyImage.isBackgroundLoading(), "Ready image should be loaded in background");
    }

    @Test
    @DisplayName("Should load player avatar for ID '1' (B_PATH)")
    void testLoadPlayerAvatarId1() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("1");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(B_PATH, avatarImage.getUrl(), "Avatar image URL should match B_PATH for ID '1'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load player avatar for ID '2' (F_PATH)")
    void testLoadPlayerAvatarId2() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("2");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(F_PATH, avatarImage.getUrl(), "Avatar image URL should match F_PATH for ID '2'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load player avatar for ID '3' (L_PATH)")
    void testLoadPlayerAvatarId3() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("3");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(L_PATH, avatarImage.getUrl(), "Avatar image URL should match L_PATH for ID '3'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load player avatar for ID '4' (R_PATH)")
    void testLoadPlayerAvatarId4() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("4");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(R_PATH, avatarImage.getUrl(), "Avatar image URL should match R_PATH for ID '4'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load player avatar for ID '5' (U_ICON)")
    void testLoadPlayerAvatarId5() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("5");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(U_ICON, avatarImage.getUrl(), "Avatar image URL should match U_ICON for ID '5'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load question mark avatar for ID '0'")
    void testLoadPlayerAvatarId0() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("0");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(QUESTION_PATH, avatarImage.getUrl(), "Avatar image URL should match QUESTION_PATH for ID '0'");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load question mark avatar for unknown ID")
    void testLoadPlayerAvatarUnknownId() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar("999");

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(QUESTION_PATH, avatarImage.getUrl(), "Avatar image URL should match QUESTION_PATH for unknown ID");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should load question mark avatar for null ID")
    void testLoadPlayerAvatarNullId() {
        // When
        Image avatarImage = ResourceService.loadPlayerAvatar(null);

        // Then
        assertNotNull(avatarImage, "Avatar image should not be null");
        assertEquals(QUESTION_PATH, avatarImage.getUrl(), "Avatar image URL should match QUESTION_PATH for null ID");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should be loaded in background");
    }

    @Test
    @DisplayName("Should return two dice images for valid roll of 2")
    void testLoadDiceRoll2() {
        // When
        List<Image> diceImages = ResourceService.loadDice(2);

        // Then
        assertNotNull(diceImages, "Dice images should not be null");
        assertEquals(2, diceImages.size(), "Should return exactly 2 dice images");

        // Verify both images are not null
        assertNotNull(diceImages.get(0), "First die image should not be null");
        assertNotNull(diceImages.get(1), "Second die image should not be null");

        // Both dice should contain "dice_one" in their URL (roll of 2 = 1+1)
        assertTrue(diceImages.get(0).getUrl().contains("dice_one"), "First die should show 'one'");
        assertTrue(diceImages.get(1).getUrl().contains("dice_one"), "Second die should show 'one'");
    }

    @Test
    @DisplayName("Should return two dice images for valid roll of 3")
    void testLoadDiceRoll3() {
        // When
        List<Image> diceImages = ResourceService.loadDice(3);

        // Then
        assertNotNull(diceImages, "Dice images should not be null");
        assertEquals(2, diceImages.size(), "Should return exactly 2 dice images");

        // Verify both images are not null
        assertNotNull(diceImages.get(0), "First die image should not be null");
        assertNotNull(diceImages.get(1), "Second die image should not be null");

        // Roll of 3 = 1+2
        assertTrue(diceImages.get(0).getUrl().contains("dice_one"), "First die should show 'one'");
        assertTrue(diceImages.get(1).getUrl().contains("dice_two"), "Second die should show 'two'");
    }

    @Test
    @DisplayName("Should return two dice images for valid roll of 4")
    void testLoadDiceRoll4() {
        // When
        List<Image> diceImages = ResourceService.loadDice(4);

        // Then
        assertNotNull(diceImages, "Dice images should not be null");
        assertEquals(2, diceImages.size(), "Should return exactly 2 dice images");

        // Verify both images are not null
        assertNotNull(diceImages.get(0), "First die image should not be null");
        assertNotNull(diceImages.get(1), "Second die image should not be null");

        // Roll of 4 = 2+2
        assertTrue(diceImages.get(0).getUrl().contains("dice_two"), "First die should show 'two'");
        assertTrue(diceImages.get(1).getUrl().contains("dice_two"), "Second die should show 'two'");
    }

    @Test
    @DisplayName("Should return two dice images for valid roll of 12")
    void testLoadDiceRoll12() {
        // When
        List<Image> diceImages = ResourceService.loadDice(12);

        // Then
        assertNotNull(diceImages, "Dice images should not be null");
        assertEquals(2, diceImages.size(), "Should return exactly 2 dice images");

        // Verify both images are not null
        assertNotNull(diceImages.get(0), "First die image should not be null");
        assertNotNull(diceImages.get(1), "Second die image should not be null");

        // Roll of 12 = 6+6
        assertTrue(diceImages.get(0).getUrl().contains("dice_six"), "First die should show 'six'");
        assertTrue(diceImages.get(1).getUrl().contains("dice_six"), "Second die should show 'six'");
    }

    @Test
    @DisplayName("Should return null for invalid dice roll below 2")
    void testLoadDiceInvalidRollTooLow() {
        // When
        List<Image> diceImages = ResourceService.loadDice(1); // Invalid roll (minimum is 2)

        // Then
        assertNull(diceImages, "Should return null for invalid dice roll below 2");
    }

    @Test
    @DisplayName("Should return null for dice roll above 12")
    void testLoadDiceRollTooHigh() {
        // When
        List<Image> diceImages = ResourceService.loadDice(13); // Invalid roll (maximum is 12)

        // Then
        assertNull(diceImages, "Should return null for dice roll above 12");
    }

    @Test
    @DisplayName("Should test all avatar IDs systematically")
    void testAllAvatarIds() {
        // Test data: avatar ID -> expected path
        String[][] testCases = {
                {"0", QUESTION_PATH},
                {"1", B_PATH},
                {"2", F_PATH},
                {"3", L_PATH},
                {"4", R_PATH},
                {"5", U_ICON},
                {"6", QUESTION_PATH}, // Unknown ID should default to QUESTION_PATH
                {"unknown", QUESTION_PATH},
                {null, QUESTION_PATH}
        };

        for (String[] testCase : testCases) {
            String avatarId = testCase[0];
            String expectedPath = testCase[1];

            // When
            Image avatarImage = ResourceService.loadPlayerAvatar(avatarId);

            // Then
            assertNotNull(avatarImage, "Avatar image should not be null for ID: " + avatarId);
            assertEquals(expectedPath, avatarImage.getUrl(),
                    "Avatar image URL should match expected path for ID: " + avatarId);
            assertTrue(avatarImage.isBackgroundLoading(),
                    "Avatar image should be loaded in background for ID: " + avatarId);
        }
    }

    @Test
    @DisplayName("Should verify all dice combinations from 2 to 12 return valid results")
    void testAllDiceCombinations() {
        // Test all valid dice rolls (2-12)
        for (int roll = 2; roll <= 12; roll++) {
            // When
            List<Image> diceImages = ResourceService.loadDice(roll);

            // Then
            assertNotNull(diceImages, "Dice images should not be null for roll: " + roll);
            assertEquals(2, diceImages.size(), "Should return exactly 2 dice images for roll: " + roll);

            // Verify both images are not null
            assertNotNull(diceImages.get(0), "First die image should not be null for roll: " + roll);
            assertNotNull(diceImages.get(1), "Second die image should not be null for roll: " + roll);

            // Verify URLs contain dice resource path
            assertTrue(diceImages.get(0).getUrl().contains("dice_"),
                    "First die URL should contain 'dice_' for roll: " + roll);
            assertTrue(diceImages.get(1).getUrl().contains("dice_"),
                    "Second die URL should contain 'dice_' for roll: " + roll);
        }
    }

    @Test
    @DisplayName("Should verify image properties are set correctly")
    void testImageProperties() {
        // Test that all loaded images have background loading enabled
        Image userImage = ResourceService.loadUser();
        Image readyImage = ResourceService.loadReady();
        Image avatarImage = ResourceService.loadPlayerAvatar("1");

        assertTrue(userImage.isBackgroundLoading(), "User image should have background loading enabled");
        assertTrue(readyImage.isBackgroundLoading(), "Ready image should have background loading enabled");
        assertTrue(avatarImage.isBackgroundLoading(), "Avatar image should have background loading enabled");

        // Test URLs are not empty
        assertFalse(userImage.getUrl().isEmpty(), "User image URL should not be empty");
        assertFalse(readyImage.getUrl().isEmpty(), "Ready image URL should not be empty");
        assertFalse(avatarImage.getUrl().isEmpty(), "Avatar image URL should not be empty");
    }

    @Test
    @DisplayName("Should handle edge cases for dice loading")
    void testDiceEdgeCases() {
        // Test boundary values
        assertNull(ResourceService.loadDice(0), "Should return null for roll 0");
        assertNull(ResourceService.loadDice(-1), "Should return null for negative roll");
        assertNull(ResourceService.loadDice(100), "Should return null for very high roll");

        // Test valid boundaries
        assertNotNull(ResourceService.loadDice(2), "Should not return null for minimum valid roll (2)");
        assertNotNull(ResourceService.loadDice(12), "Should not return null for maximum valid roll (12)");
    }

    @Test
    @DisplayName("Should verify consistent behavior for repeated calls")
    void testConsistentBehavior() {
        // Test that multiple calls return equivalent results
        Image avatar1First = ResourceService.loadPlayerAvatar("1");
        Image avatar1Second = ResourceService.loadPlayerAvatar("1");

        assertEquals(avatar1First.getUrl(), avatar1Second.getUrl(),
                "Multiple calls should return images with same URL");
        assertEquals(avatar1First.isBackgroundLoading(), avatar1Second.isBackgroundLoading(),
                "Multiple calls should return images with same background loading setting");

        // Test dice consistency
        List<Image> dice7First = ResourceService.loadDice(7);
        List<Image> dice7Second = ResourceService.loadDice(7);

        if (dice7First != null && dice7Second != null) {
            assertEquals(dice7First.size(), dice7Second.size(),
                    "Multiple dice calls should return same number of images");
            assertEquals(dice7First.get(0).getUrl(), dice7Second.get(0).getUrl(),
                    "Multiple dice calls should return same first die URL");
            assertEquals(dice7First.get(1).getUrl(), dice7Second.get(1).getUrl(),
                    "Multiple dice calls should return same second die URL");
        }
    }

    @Test
    @DisplayName("Should verify all constants are properly used")
    void testConstantUsage() {
        // Verify that the service uses the correct constant values
        assertEquals(USER_PATH, ResourceService.loadUser().getUrl());
        assertEquals(READY_PATH, ResourceService.loadReady().getUrl());
        assertEquals(B_PATH, ResourceService.loadPlayerAvatar("1").getUrl());
        assertEquals(F_PATH, ResourceService.loadPlayerAvatar("2").getUrl());
        assertEquals(L_PATH, ResourceService.loadPlayerAvatar("3").getUrl());
        assertEquals(R_PATH, ResourceService.loadPlayerAvatar("4").getUrl());
        assertEquals(U_ICON, ResourceService.loadPlayerAvatar("5").getUrl());
        assertEquals(QUESTION_PATH, ResourceService.loadPlayerAvatar("0").getUrl());
        assertEquals(QUESTION_PATH, ResourceService.loadPlayerAvatar("unknown").getUrl());
    }
}