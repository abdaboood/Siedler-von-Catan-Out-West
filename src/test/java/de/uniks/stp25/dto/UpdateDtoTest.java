package de.uniks.stp25.dto;

import de.uniks.stp25.api.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Update DTO Tests")
public class UpdateDtoTest {

    @Nested
    @DisplayName("UpdateAchievementDto Tests")
    class UpdateAchievementDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String unlockedAt = "2024-01-15T10:45:00Z";
            double progress = 85.5;

            // Act
            UpdateAchievementDto dto = new UpdateAchievementDto(unlockedAt, progress);

            // Assert
            assertEquals(unlockedAt, dto.unlockedAt());
            assertEquals(progress, dto.progress());
        }

        @Test
        @DisplayName("should handle unlock achievement")
        void shouldHandleUnlockAchievement() {
            // Arrange
            UpdateAchievementDto dto = new UpdateAchievementDto("2024-01-15T12:00:00Z", 100.0);

            // Assert
            assertNotNull(dto.unlockedAt());
            assertEquals(100.0, dto.progress());
        }

        @Test
        @DisplayName("should handle progress update without unlock")
        void shouldHandleProgressUpdateWithoutUnlock() {
            // Arrange
            UpdateAchievementDto dto = new UpdateAchievementDto(null, 75.0);

            // Assert
            assertNull(dto.unlockedAt());
            assertEquals(75.0, dto.progress());
        }

        @Test
        @DisplayName("should handle partial progress update")
        void shouldHandlePartialProgressUpdate() {
            // Arrange
            UpdateAchievementDto dto = new UpdateAchievementDto(null, 33.33);

            // Assert
            assertNull(dto.unlockedAt());
            assertEquals(33.33, dto.progress(), 0.01);
        }

        @Test
        @DisplayName("should handle reset progress")
        void shouldHandleResetProgress() {
            // Arrange
            UpdateAchievementDto dto = new UpdateAchievementDto(null, 0.0);

            // Assert
            assertNull(dto.unlockedAt());
            assertEquals(0.0, dto.progress());
        }
    }

    @Nested
    @DisplayName("UpdateGameDto Tests")
    class UpdateGameDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "Updated Game Name";
            String owner = "new_owner_123";
            Boolean started = true;
            GameSettingsDto gameSettings = new GameSettingsDto(4, 12, null, false, 0);
            String password = "new_password";

            // Act
            UpdateGameDto dto = new UpdateGameDto(name, owner, started, gameSettings, password);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(owner, dto.owner());
            assertEquals(started, dto.started());
            assertEquals(gameSettings, dto.settings());
            assertEquals(password, dto.password());
        }

        @Test
        @DisplayName("should handle partial update with null fields")
        void shouldHandlePartialUpdateWithNullFields() {
            // Arrange
            UpdateGameDto dto = new UpdateGameDto("Only Name Update", null, null, null, null);

            // Assert
            assertEquals("Only Name Update", dto.name());
            assertNull(dto.owner());
            assertNull(dto.started());
            assertNull(dto.settings());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle start game update")
        void shouldHandleStartGameUpdate() {
            // Arrange
            UpdateGameDto dto = new UpdateGameDto(null, null, true, null, null);

            // Assert
            assertTrue(dto.started());
            assertNull(dto.name());
            assertNull(dto.owner());
        }

        @Test
        @DisplayName("should handle owner transfer")
        void shouldHandleOwnerTransfer() {
            // Arrange
            UpdateGameDto dto = new UpdateGameDto(null, "new_owner_456", null, null, null);

            // Assert
            assertEquals("new_owner_456", dto.owner());
            assertNull(dto.name());
            assertNull(dto.started());
        }

        @Test
        @DisplayName("should handle password update")
        void shouldHandlePasswordUpdate() {
            // Arrange
            UpdateGameDto dto = new UpdateGameDto(null, null, null, null, "super_secret_123");

            // Assert
            assertEquals("super_secret_123", dto.password());
        }

        @Test
        @DisplayName("should handle password removal")
        void shouldHandlePasswordRemoval() {
            // Arrange
            UpdateGameDto dto = new UpdateGameDto(null, null, null, null, "");

            // Assert
            assertEquals("", dto.password());
        }

        @Test
        @DisplayName("should handle settings update only")
        void shouldHandleSettingsUpdateOnly() {
            // Arrange
            GameSettingsDto newSettings = new GameSettingsDto(5, 15, null, false, 0);
            UpdateGameDto dto = new UpdateGameDto(null, null, null, newSettings, null);

            // Assert
            assertEquals(newSettings, dto.settings());
            assertEquals(5, dto.settings().mapRadius());
            assertEquals(15, dto.settings().victoryPoints());
        }
    }

    @Nested
    @DisplayName("UpdateGroupDto Tests")
    class UpdateGroupDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "Updated Group Name";
            List<String> members = Arrays.asList("user1", "user2", "user3", "user4");

            // Act
            UpdateGroupDto dto = new UpdateGroupDto(name, members);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(members, dto.members());
            assertEquals(4, dto.members().size());
        }

        @Test
        @DisplayName("should handle name update only")
        void shouldHandleNameUpdateOnly() {
            // Arrange
            UpdateGroupDto dto = new UpdateGroupDto("New Group Name", null);

            // Assert
            assertEquals("New Group Name", dto.name());
            assertNull(dto.members());
        }

        @Test
        @DisplayName("should handle members update only")
        void shouldHandleMembersUpdateOnly() {
            // Arrange
            List<String> newMembers = Arrays.asList("member1", "member2");
            UpdateGroupDto dto = new UpdateGroupDto(null, newMembers);

            // Assert
            assertNull(dto.name());
            assertEquals(newMembers, dto.members());
            assertEquals(2, dto.members().size());
        }

        @Test
        @DisplayName("should handle adding members")
        void shouldHandleAddingMembers() {
            // Arrange
            List<String> expandedMembers = Arrays.asList("existing1", "existing2", "new1", "new2", "new3");
            UpdateGroupDto dto = new UpdateGroupDto(null, expandedMembers);

            // Assert
            assertEquals(5, dto.members().size());
            assertTrue(dto.members().contains("new1"));
            assertTrue(dto.members().contains("existing1"));
        }

        @Test
        @DisplayName("should handle removing members")
        void shouldHandleRemovingMembers() {
            // Arrange
            List<String> reducedMembers = Arrays.asList("remaining_member");
            UpdateGroupDto dto = new UpdateGroupDto(null, reducedMembers);

            // Assert
            assertEquals(1, dto.members().size());
            assertEquals("remaining_member", dto.members().get(0));
        }

        @Test
        @DisplayName("should handle empty members list")
        void shouldHandleEmptyMembersList() {
            // Arrange
            List<String> emptyMembers = Arrays.asList();
            UpdateGroupDto dto = new UpdateGroupDto("Empty Group", emptyMembers);

            // Assert
            assertEquals("Empty Group", dto.name());
            assertTrue(dto.members().isEmpty());
        }

        @Test
        @DisplayName("should handle complete group restructure")
        void shouldHandleCompleteGroupRestructure() {
            // Arrange
            List<String> newMembers = Arrays.asList("admin", "moderator1", "moderator2");
            UpdateGroupDto dto = new UpdateGroupDto("Restructured Group", newMembers);

            // Assert
            assertEquals("Restructured Group", dto.name());
            assertEquals(3, dto.members().size());
            assertTrue(dto.members().contains("admin"));
        }
    }

    @Nested
    @DisplayName("UpdateMemberDto Tests")
    class UpdateMemberDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            Boolean ready = true;
            String color = "blue";
            boolean spectator = false;

            // Act
            UpdateMemberDto dto = new UpdateMemberDto(ready, color, spectator);

            // Assert
            assertEquals(ready, dto.ready());
            assertEquals(color, dto.color());
            assertEquals(spectator, dto.spectator());
        }

        @Test
        @DisplayName("should handle ready state change")
        void shouldHandleReadyStateChange() {
            // Arrange
            UpdateMemberDto readyDto = new UpdateMemberDto(true, null, false);
            UpdateMemberDto notReadyDto = new UpdateMemberDto(false, null, false);

            // Assert
            assertTrue(readyDto.ready());
            assertFalse(notReadyDto.ready());
            assertNull(readyDto.color());
        }

        @Test
        @DisplayName("should handle color change")
        void shouldHandleColorChange() {
            // Arrange
            UpdateMemberDto redPlayer = new UpdateMemberDto(null, "red", false);
            UpdateMemberDto greenPlayer = new UpdateMemberDto(null, "green", false);

            // Assert
            assertEquals("red", redPlayer.color());
            assertEquals("green", greenPlayer.color());
            assertNull(redPlayer.ready());
        }

        @Test
        @DisplayName("should handle spectator mode change")
        void shouldHandleSpectatorModeChange() {
            // Arrange
            UpdateMemberDto becomeSpectator = new UpdateMemberDto(null, null, true);
            UpdateMemberDto becomePlayer = new UpdateMemberDto(true, "yellow", false);

            // Assert
            assertTrue(becomeSpectator.spectator());
            assertNull(becomeSpectator.ready());
            assertNull(becomeSpectator.color());

            assertFalse(becomePlayer.spectator());
            assertTrue(becomePlayer.ready());
            assertEquals("yellow", becomePlayer.color());
        }

        @Test
        @DisplayName("should handle partial updates")
        void shouldHandlePartialUpdates() {
            // Arrange
            UpdateMemberDto onlyReady = new UpdateMemberDto(true, null, false);
            UpdateMemberDto onlyColor = new UpdateMemberDto(null, "purple", false);

            // Assert
            assertTrue(onlyReady.ready());
            assertNull(onlyReady.color());

            assertNull(onlyColor.ready());
            assertEquals("purple", onlyColor.color());
        }

        @Test
        @DisplayName("should handle all null values for JsonInclude")
        void shouldHandleAllNullValuesForJsonInclude() {
            // Arrange
            UpdateMemberDto dto = new UpdateMemberDto(null, null, false);

            // Assert
            assertNull(dto.ready());
            assertNull(dto.color());
            assertFalse(dto.spectator());
        }

        @Test
        @DisplayName("should handle different color options")
        void shouldHandleDifferentColorOptions() {
            // Arrange
            UpdateMemberDto blue = new UpdateMemberDto(true, "blue", false);
            UpdateMemberDto red = new UpdateMemberDto(true, "red", false);
            UpdateMemberDto green = new UpdateMemberDto(true, "green", false);
            UpdateMemberDto yellow = new UpdateMemberDto(true, "yellow", false);

            // Assert
            assertEquals("blue", blue.color());
            assertEquals("red", red.color());
            assertEquals("green", green.color());
            assertEquals("yellow", yellow.color());
        }
    }

    @Nested
    @DisplayName("UpdateMessageDto Tests")
    class UpdateMessageDtoTests {

        @Test
        @DisplayName("should create instance with body")
        void shouldCreateInstanceWithBody() {
            // Arrange
            String body = "This is an updated message content.";

            // Act
            UpdateMessageDto dto = new UpdateMessageDto(body);

            // Assert
            assertEquals(body, dto.body());
        }

        @Test
        @DisplayName("should handle message edit")
        void shouldHandleMessageEdit() {
            // Arrange
            UpdateMessageDto dto = new UpdateMessageDto("Edited: This message was corrected.");

            // Assert
            assertTrue(dto.body().startsWith("Edited:"));
            assertTrue(dto.body().contains("corrected"));
        }

        @Test
        @DisplayName("should handle message correction")
        void shouldHandleMessageCorrection() {
            // Arrange
            String originalMessage = "Hello, this message had a typo.";
            String correctedMessage = "Hello, this message had no typos.";
            UpdateMessageDto dto = new UpdateMessageDto(correctedMessage);

            // Assert
            assertEquals(correctedMessage, dto.body());
            assertNotEquals(originalMessage, dto.body());
        }

        @Test
        @DisplayName("should handle empty message update")
        void shouldHandleEmptyMessageUpdate() {
            // Arrange
            UpdateMessageDto dto = new UpdateMessageDto("");

            // Assert
            assertEquals("", dto.body());
        }

        @Test
        @DisplayName("should handle null message update")
        void shouldHandleNullMessageUpdate() {
            // Arrange
            UpdateMessageDto dto = new UpdateMessageDto(null);

            // Assert
            assertNull(dto.body());
        }

        @Test
        @DisplayName("should handle long message update")
        void shouldHandleLongMessageUpdate() {
            // Arrange
            String longMessage = "This is a very long updated message that contains multiple sentences and demonstrates that the DTO can handle extensive text content without any issues during serialization or deserialization processes.";
            UpdateMessageDto dto = new UpdateMessageDto(longMessage);

            // Assert
            assertEquals(longMessage, dto.body());
            assertTrue(dto.body().length() > 150);
        }

        @Test
        @DisplayName("should handle special characters in update")
        void shouldHandleSpecialCharactersInUpdate() {
            // Arrange
            String specialMessage = "Updated with special chars: !@#$%^&*()_+-={}|[]\\:;\"'<>?,./";
            UpdateMessageDto dto = new UpdateMessageDto(specialMessage);

            // Assert
            assertEquals(specialMessage, dto.body());
            assertTrue(dto.body().contains("!@#$"));
        }
    }

    @Nested
    @DisplayName("UpdatePlayerDto Tests")
    class UpdatePlayerDtoTests {

        @Test
        @DisplayName("should create instance with active state")
        void shouldCreateInstanceWithActiveState() {
            // Arrange
            Boolean active = true;

            // Act
            UpdatePlayerDto dto = new UpdatePlayerDto(active);

            // Assert
            assertEquals(active, dto.active());
        }

        @Test
        @DisplayName("should handle activate player")
        void shouldHandleActivatePlayer() {
            // Arrange
            UpdatePlayerDto dto = new UpdatePlayerDto(true);

            // Assert
            assertTrue(dto.active());
        }

        @Test
        @DisplayName("should handle deactivate player")
        void shouldHandleDeactivatePlayer() {
            // Arrange
            UpdatePlayerDto dto = new UpdatePlayerDto(false);

            // Assert
            assertFalse(dto.active());
        }

        @Test
        @DisplayName("should handle null active state")
        void shouldHandleNullActiveState() {
            // Arrange
            UpdatePlayerDto dto = new UpdatePlayerDto(null);

            // Assert
            assertNull(dto.active());
        }

        @Test
        @DisplayName("should handle player turn activation")
        void shouldHandlePlayerTurnActivation() {
            // Arrange
            UpdatePlayerDto activePlayer = new UpdatePlayerDto(true);
            UpdatePlayerDto inactivePlayer = new UpdatePlayerDto(false);

            // Assert
            assertTrue(activePlayer.active());
            assertFalse(inactivePlayer.active());
        }

        @Test
        @DisplayName("should handle end turn deactivation")
        void shouldHandleEndTurnDeactivation() {
            // Arrange
            UpdatePlayerDto endTurn = new UpdatePlayerDto(false);

            // Assert
            assertFalse(endTurn.active());
        }
    }

    @Nested
    @DisplayName("UpdateUserDto Tests")
    class UpdateUserDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "UpdatedUsername";
            String status = "away";
            String avatar = "new_avatar.png";
            String password = "new_secure_password";

            // Act
            UpdateUserDto dto = new UpdateUserDto(name, status, avatar, password);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(status, dto.status());
            assertEquals(avatar, dto.avatar());
            assertEquals(password, dto.password());
        }

        @Test
        @DisplayName("should handle username change")
        void shouldHandleUsernameChange() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto("NewCoolName", null, null, null);

            // Assert
            assertEquals("NewCoolName", dto.name());
            assertNull(dto.status());
            assertNull(dto.avatar());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle status change")
        void shouldHandleStatusChange() {
            // Arrange
            UpdateUserDto onlineDto = new UpdateUserDto(null, "online", null, null);
            UpdateUserDto offlineDto = new UpdateUserDto(null, "offline", null, null);
            UpdateUserDto awayDto = new UpdateUserDto(null, "away", null, null);

            // Assert
            assertEquals("online", onlineDto.status());
            assertEquals("offline", offlineDto.status());
            assertEquals("away", awayDto.status());
        }

        @Test
        @DisplayName("should handle avatar change")
        void shouldHandleAvatarChange() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto(null, null, "cool_new_avatar.jpg", null);

            // Assert
            assertEquals("cool_new_avatar.jpg", dto.avatar());
            assertNull(dto.name());
        }

        @Test
        @DisplayName("should handle password change")
        void shouldHandlePasswordChange() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto(null, null, null, "super_secure_new_pass_123");

            // Assert
            assertEquals("super_secure_new_pass_123", dto.password());
            assertNull(dto.name());
            assertNull(dto.status());
            assertNull(dto.avatar());
        }

        @Test
        @DisplayName("should handle multiple field updates")
        void shouldHandleMultipleFieldUpdates() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto("NewName", "online", "avatar.png", null);

            // Assert
            assertEquals("NewName", dto.name());
            assertEquals("online", dto.status());
            assertEquals("avatar.png", dto.avatar());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle avatar removal")
        void shouldHandleAvatarRemoval() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto(null, null, "", null);

            // Assert
            assertEquals("", dto.avatar());
        }

        @Test
        @DisplayName("should handle complete profile update")
        void shouldHandleCompleteProfileUpdate() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto("CompletelyNewUser", "online", "fresh_avatar.png", "brand_new_password");

            // Assert
            assertEquals("CompletelyNewUser", dto.name());
            assertEquals("online", dto.status());
            assertEquals("fresh_avatar.png", dto.avatar());
            assertEquals("brand_new_password", dto.password());
        }

        @Test
        @DisplayName("should handle all null fields")
        void shouldHandleAllNullFields() {
            // Arrange
            UpdateUserDto dto = new UpdateUserDto(null, null, null, null);

            // Assert
            assertNull(dto.name());
            assertNull(dto.status());
            assertNull(dto.avatar());
            assertNull(dto.password());
        }
    }

    @Nested
    @DisplayName("MessageDto Tests")
    class MessageDtoTests {

        @Test
        @DisplayName("should create empty instance")
        void shouldCreateEmptyInstance() {
            // Act
            MessageDto dto = new MessageDto();

            // Assert
            assertNotNull(dto);
        }

        @Test
        @DisplayName("should handle multiple empty instances")
        void shouldHandleMultipleEmptyInstances() {
            // Arrange
            MessageDto dto1 = new MessageDto();
            MessageDto dto2 = new MessageDto();

            // Assert
            assertNotNull(dto1);
            assertNotNull(dto2);
            assertEquals(dto1.getClass(), dto2.getClass());
        }

        @Test
        @DisplayName("should be usable in collections")
        void shouldBeUsableInCollections() {
            // Arrange
            List<MessageDto> dtos = Arrays.asList(new MessageDto(), new MessageDto(), new MessageDto());

            // Assert
            assertEquals(3, dtos.size());
            assertNotNull(dtos.get(0));
            assertNotNull(dtos.get(1));
            assertNotNull(dtos.get(2));
        }

        @Test
        @DisplayName("should support equality comparison")
        void shouldSupportEqualityComparison() {
            // Arrange
            MessageDto dto1 = new MessageDto();
            MessageDto dto2 = new MessageDto();

            // Assert
            assertEquals(dto1, dto2);
            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        @DisplayName("should have toString representation")
        void shouldHaveToStringRepresentation() {
            // Arrange
            MessageDto dto = new MessageDto();

            // Act
            String toString = dto.toString();

            // Assert
            assertNotNull(toString);
            assertTrue(toString.contains("MessageDto"));
        }
    }
}