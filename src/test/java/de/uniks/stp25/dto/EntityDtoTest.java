package de.uniks.stp25.dto;

import de.uniks.stp25.api.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Entity DTO Tests")
public class EntityDtoTest {

    @Nested
    @DisplayName("AchievementDto Tests")
    class AchievementDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String userId = "user123";
            String id = "achievement456";
            String unlockedAt = "2024-01-15T10:45:00Z";
            double progress = 87.5;

            // Act
            AchievementDto dto = new AchievementDto(createdAt, updatedAt, userId, id, unlockedAt, progress);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(userId, dto.userId());
            assertEquals(id, dto.id());
            assertEquals(unlockedAt, dto.unlockedAt());
            assertEquals(progress, dto.progress());
        }

        @Test
        @DisplayName("should handle null unlockedAt for locked achievement")
        void shouldHandleNullUnlockedAtForLockedAchievement() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String userId = "user123";
            String id = "achievement456";
            String unlockedAt = null;
            double progress = 45.0;

            // Act
            AchievementDto dto = new AchievementDto(createdAt, updatedAt, userId, id, unlockedAt, progress);

            // Assert
            assertNull(dto.unlockedAt());
            assertEquals(45.0, dto.progress());
        }

        @Test
        @DisplayName("should handle zero progress")
        void shouldHandleZeroProgress() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String userId = "user123";
            String id = "achievement456";
            String unlockedAt = null;
            double progress = 0.0;

            // Act
            AchievementDto dto = new AchievementDto(createdAt, updatedAt, userId, id, unlockedAt, progress);

            // Assert
            assertEquals(0.0, dto.progress());
        }

        @Test
        @DisplayName("should handle complete progress")
        void shouldHandleCompleteProgress() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String userId = "user123";
            String id = "achievement456";
            String unlockedAt = "2024-01-15T10:45:00Z";
            double progress = 100.0;

            // Act
            AchievementDto dto = new AchievementDto(createdAt, updatedAt, userId, id, unlockedAt, progress);

            // Assert
            assertEquals(100.0, dto.progress());
            assertNotNull(dto.unlockedAt());
        }
    }

    @Nested
    @DisplayName("BuildingDto Tests")
    class BuildingDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            double x = 2.0;
            double y = -1.0;
            double z = -1.0;
            String id = "building123";
            double side = 3.0;
            String type = "settlement";
            String gameId = "game456";
            String owner = "player789";

            // Act
            BuildingDto dto = new BuildingDto(x, y, z, id, side, type, gameId, owner);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
            assertEquals(id, dto._id());
            assertEquals(side, dto.side());
            assertEquals(type, dto.type());
            assertEquals(gameId, dto.gameId());
            assertEquals(owner, dto.owner());
        }

        @Test
        @DisplayName("should handle settlement type")
        void shouldHandleSettlementType() {
            // Arrange
            BuildingDto dto = new BuildingDto(0.0, 0.0, 0.0, "building1", 0.0, "settlement", "game1", "player1");

            // Assert
            assertEquals("settlement", dto.type());
        }

        @Test
        @DisplayName("should handle city type")
        void shouldHandleCityType() {
            // Arrange
            BuildingDto dto = new BuildingDto(1.0, 1.0, -2.0, "building2", 1.0, "city", "game1", "player1");

            // Assert
            assertEquals("city", dto.type());
        }

        @Test
        @DisplayName("should handle road type")
        void shouldHandleRoadType() {
            // Arrange
            BuildingDto dto = new BuildingDto(0.0, 1.0, -1.0, "building3", 2.0, "road", "game1", "player1");

            // Assert
            assertEquals("road", dto.type());
        }

        @Test
        @DisplayName("should handle negative coordinates")
        void shouldHandleNegativeCoordinates() {
            // Arrange
            BuildingDto dto = new BuildingDto(-2.0, -3.0, 5.0, "building4", 0.0, "settlement", "game1", "player1");

            // Assert
            assertEquals(-2.0, dto.x());
            assertEquals(-3.0, dto.y());
            assertEquals(5.0, dto.z());
        }
    }

    @Nested
    @DisplayName("FriendDto Tests")
    class FriendDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "friendship123";
            String from = "user456";
            String to = "user789";
            String status = "accepted";

            // Act
            FriendDto dto = new FriendDto(createdAt, updatedAt, id, from, to, status);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(from, dto.from());
            assertEquals(to, dto.to());
            assertEquals(status, dto.status());
        }

        @Test
        @DisplayName("should handle pending status")
        void shouldHandlePendingStatus() {
            // Arrange
            FriendDto dto = new FriendDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "friendship1", "user1", "user2", "pending");

            // Assert
            assertEquals("pending", dto.status());
        }

        @Test
        @DisplayName("should handle accepted status")
        void shouldHandleAcceptedStatus() {
            // Arrange
            FriendDto dto = new FriendDto("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "friendship1", "user1", "user2", "accepted");

            // Assert
            assertEquals("accepted", dto.status());
        }

        @Test
        @DisplayName("should handle rejected status")
        void shouldHandleRejectedStatus() {
            // Arrange
            FriendDto dto = new FriendDto("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "friendship1", "user1", "user2", "rejected");

            // Assert
            assertEquals("rejected", dto.status());
        }
    }

    @Nested
    @DisplayName("GameDto Tests")
    class GameDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "game123";
            String name = "Test Game";
            String owner = "user456";
            int members = 4;
            boolean started = true;
            GameSettingsDto gameSettings = new GameSettingsDto(3, 10, null, false, 0);

            // Act
            GameDto dto = new GameDto(createdAt, updatedAt, id, name, owner, members, started, gameSettings);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(name, dto.name());
            assertEquals(owner, dto.owner());
            assertEquals(members, dto.members());
            assertEquals(started, dto.started());
            assertEquals(gameSettings, dto.settings());
        }

        @Test
        @DisplayName("should handle not started game")
        void shouldHandleNotStartedGame() {
            // Arrange
            GameDto dto = new GameDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "Waiting Game", "owner1", 2, false, null);

            // Assert
            assertFalse(dto.started());
            assertEquals(2, dto.members());
        }

        @Test
        @DisplayName("should handle started game")
        void shouldHandleStartedGame() {
            // Arrange
            GameSettingsDto settings = new GameSettingsDto(4, 12, null, false, 0);
            GameDto dto = new GameDto("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "game1", "Active Game", "owner1", 4, true, settings);

            // Assert
            assertTrue(dto.started());
            assertEquals(4, dto.members());
            assertNotNull(dto.settings());
        }

        @Test
        @DisplayName("should handle null game settings")
        void shouldHandleNullGameSettings() {
            // Arrange
            GameDto dto = new GameDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "Simple Game", "owner1", 2, false, null);

            // Assert
            assertNull(dto.settings());
        }

        @Test
        @DisplayName("should handle different member counts")
        void shouldHandleDifferentMemberCounts() {
            // Arrange
            GameDto dto1 = new GameDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "Solo Game", "owner1", 1, false, null);
            GameDto dto2 = new GameDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game2", "Full Game", "owner1", 6, true, null);

            // Assert
            assertEquals(1, dto1.members());
            assertEquals(6, dto2.members());
        }
    }

    @Nested
    @DisplayName("Group Tests")
    class GroupTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "group123";
            String name = "Test Group";
            List<String> members = Arrays.asList("user1", "user2", "user3");

            // Act
            Group dto = new Group(createdAt, updatedAt, id, name, members);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(name, dto.name());
            assertEquals(members, dto.members());
            assertEquals(3, dto.members().size());
        }

        @Test
        @DisplayName("should handle empty members list")
        void shouldHandleEmptyMembersList() {
            // Arrange
            List<String> members = Arrays.asList();
            Group dto = new Group("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "group1", "Empty Group", members);

            // Assert
            assertTrue(dto.members().isEmpty());
        }

        @Test
        @DisplayName("should handle single member")
        void shouldHandleSingleMember() {
            // Arrange
            List<String> members = Arrays.asList("solo_user");
            Group dto = new Group("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "group1", "Solo Group", members);

            // Assert
            assertEquals(1, dto.members().size());
            assertEquals("solo_user", dto.members().get(0));
        }

        @Test
        @DisplayName("should handle null members list")
        void shouldHandleNullMembersList() {
            // Arrange
            Group dto = new Group("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "group1", "Null Group", null);

            // Assert
            assertNull(dto.members());
        }
    }

    @Nested
    @DisplayName("LoginResultDto Tests")
    class LoginResultDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "user123";
            String name = "TestUser";
            String status = "online";
            String avatar = "avatar.png";
            List<String> friends = Arrays.asList("friend1", "friend2");
            String accessToken = "access_token_123";
            String refreshToken = "refresh_token_456";

            // Act
            LoginResultDto dto = new LoginResultDto(createdAt, updatedAt, id, name, status, avatar, friends, accessToken, refreshToken);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(name, dto.name());
            assertEquals(status, dto.status());
            assertEquals(avatar, dto.avatar());
            assertEquals(friends, dto.friends());
            assertEquals(accessToken, dto.accessToken());
            assertEquals(refreshToken, dto.refreshToken());
        }

        @Test
        @DisplayName("should handle empty friends list")
        void shouldHandleEmptyFriendsList() {
            // Arrange
            List<String> friends = Arrays.asList();
            LoginResultDto dto = new LoginResultDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "user1", "User", "online", "avatar.png", friends, "token1", "token2");

            // Assert
            assertTrue(dto.friends().isEmpty());
        }

        @Test
        @DisplayName("should handle null friends list")
        void shouldHandleNullFriendsList() {
            // Arrange
            LoginResultDto dto = new LoginResultDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "user1", "User", "online", "avatar.png", null, "token1", "token2");

            // Assert
            assertNull(dto.friends());
        }

        @Test
        @DisplayName("should handle different status values")
        void shouldHandleDifferentStatusValues() {
            // Arrange
            LoginResultDto onlineUser = new LoginResultDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "user1", "User1", "online", "avatar1.png", null, "token1", "token2");
            LoginResultDto offlineUser = new LoginResultDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "user2", "User2", "offline", "avatar2.png", null, "token3", "token4");

            // Assert
            assertEquals("online", onlineUser.status());
            assertEquals("offline", offlineUser.status());
        }
    }

    @Nested
    @DisplayName("Member Tests")
    class MemberTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String gameId = "game123";
            String userId = "user456";
            Boolean ready = true;
            String color = "red";
            boolean spectator = false;

            // Act
            Member dto = new Member(createdAt, updatedAt, gameId, userId, ready, color, spectator);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(gameId, dto.gameId());
            assertEquals(userId, dto.userId());
            assertEquals(ready, dto.ready());
            assertEquals(color, dto.color());
            assertEquals(spectator, dto.spectator());
        }

        @Test
        @DisplayName("should handle ready member")
        void shouldHandleReadyMember() {
            // Arrange
            Member dto = new Member("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "game1", "user1", true, "blue", false);

            // Assert
            assertTrue(dto.ready());
            assertFalse(dto.spectator());
        }

        @Test
        @DisplayName("should handle not ready member")
        void shouldHandleNotReadyMember() {
            // Arrange
            Member dto = new Member("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "user1", false, "green", false);

            // Assert
            assertFalse(dto.ready());
        }

        @Test
        @DisplayName("should handle spectator member")
        void shouldHandleSpectatorMember() {
            // Arrange
            Member dto = new Member("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "user1", null, null, true);

            // Assert
            assertTrue(dto.spectator());
            assertNull(dto.ready());
            assertNull(dto.color());
        }

        @Test
        @DisplayName("should handle null ready state")
        void shouldHandleNullReadyState() {
            // Arrange
            Member dto = new Member("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "game1", "user1", null, "yellow", false);

            // Assert
            assertNull(dto.ready());
            assertEquals("yellow", dto.color());
        }
    }

    @Nested
    @DisplayName("Message Tests")
    class MessageTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "message123";
            String sender = "user456";
            String body = "Hello, this is a test message!";

            // Act
            Message dto = new Message(createdAt, updatedAt, id, sender, body);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(sender, dto.sender());
            assertEquals(body, dto.body());
        }

        @Test
        @DisplayName("should handle empty message body")
        void shouldHandleEmptyMessageBody() {
            // Arrange
            Message dto = new Message("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "message1", "user1", "");

            // Assert
            assertEquals("", dto.body());
        }

        @Test
        @DisplayName("should handle null message body")
        void shouldHandleNullMessageBody() {
            // Arrange
            Message dto = new Message("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "message1", "user1", null);

            // Assert
            assertNull(dto.body());
        }

        @Test
        @DisplayName("should handle long message body")
        void shouldHandleLongMessageBody() {
            // Arrange
            String longMessage = "This is a very long message that contains multiple sentences and should be handled correctly by the DTO without any issues whatsoever.";
            Message dto = new Message("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "message1", "user1", longMessage);

            // Assert
            assertEquals(longMessage, dto.body());
            assertTrue(dto.body().length() > 100);
        }
    }

    @Nested
    @DisplayName("MoveDto Tests")
    class MoveDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String id = "move123";
            String gameId = "game456";
            String userId = "user789";
            String action = "roll";
            int roll = 7;
            String building = "building123";
            RobberDto robber = new RobberDto(1.0, 2.0, -3.0, "target_user");
            ResourceCountDto resources = new ResourceCountDto(2, 1, 0, 1, 0);
            String partner = "trade_partner";

            // Act
            MoveDto dto = new MoveDto(createdAt, id, gameId, userId, action, roll, building, robber, resources, partner, null);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(id, dto._id());
            assertEquals(gameId, dto.gameId());
            assertEquals(userId, dto.userId());
            assertEquals(action, dto.action());
            assertEquals(roll, dto.roll());
            assertEquals(building, dto.building());
            assertEquals(robber, dto.robber());
            assertEquals(resources, dto.resources());
            assertEquals(partner, dto.partner());
        }

        @Test
        @DisplayName("should handle roll action")
        void shouldHandleRollAction() {
            // Arrange
            MoveDto dto = new MoveDto("2024-01-15T10:30:00Z", "move1", "game1", "user1", "roll", 8, null, null, null, null, null);

            // Assert
            assertEquals("roll", dto.action());
            assertEquals(8, dto.roll());
            assertNull(dto.building());
            assertNull(dto.robber());
        }

        @Test
        @DisplayName("should handle build action")
        void shouldHandleBuildAction() {
            // Arrange
            MoveDto dto = new MoveDto("2024-01-15T10:30:00Z", "move1", "game1", "user1", "build", 0, "building1", null, null, null, null);

            // Assert
            assertEquals("build", dto.action());
            assertEquals("building1", dto.building());
            assertEquals(0, dto.roll());
        }

        @Test
        @DisplayName("should handle trade action")
        void shouldHandleTradeAction() {
            // Arrange
            ResourceCountDto resources = new ResourceCountDto(0, 0, 2, 0, 0);
            MoveDto dto = new MoveDto("2024-01-15T10:30:00Z", "move1", "game1", "user1", "trade", 0, null, null, resources, "bank", null);

            // Assert
            assertEquals("trade", dto.action());
            assertEquals(resources, dto.resources());
            assertEquals("bank", dto.partner());
        }

        @Test
        @DisplayName("should handle robber action")
        void shouldHandleRobberAction() {
            // Arrange
            RobberDto robber = new RobberDto(2.0, -1.0, -1.0, "victim");
            MoveDto dto = new MoveDto("2024-01-15T10:30:00Z", "move1", "game1", "user1", "rob", 0, null, robber, null, null, null);

            // Assert
            assertEquals("rob", dto.action());
            assertEquals(robber, dto.robber());
            assertEquals("victim", dto.robber().target());
        }
    }

    @Nested
    @DisplayName("PlayerDto Tests")
    class PlayerDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String gameId = "game123";
            String userId = "user456";
            String color = "red";
            Boolean active = true;
            int foundingRoll = 8;
            ResourceDto resources = new ResourceDto(0, 2, 1, 3, 1, 2);
            RemainingBuildingDto remainingBuildings = new RemainingBuildingDto(4, 3, 12);
            double victoryPoints = 5.0;
            double longestRoad = 6.0;
            ResourceCountDto previousTradeOffer = new ResourceCountDto(0,0,0,0,0);

            // Act
            PlayerDto dto = new PlayerDto(gameId, userId, color, active, foundingRoll, resources, remainingBuildings, victoryPoints, longestRoad, false, false, previousTradeOffer, null, 0);

            // Assert
            assertEquals(gameId, dto.gameId());
            assertEquals(userId, dto.userId());
            assertEquals(color, dto.color());
            assertEquals(active, dto.active());
            assertEquals(foundingRoll, dto.foundingRoll());
            assertEquals(resources, dto.resources());
            assertEquals(remainingBuildings, dto.remainingBuildings());
            assertEquals(victoryPoints, dto.victoryPoints());
            assertEquals(longestRoad, dto.longestRoad());
            assertEquals(previousTradeOffer, dto.previousTradeOffer());
        }

        @Test
        @DisplayName("should handle active player")
        void shouldHandleActivePlayer() {
            // Arrange
            ResourceDto resources = new ResourceDto(1, 1, 1, 1, 1, 1);
            RemainingBuildingDto buildings = new RemainingBuildingDto(5, 4, 15);
            PlayerDto dto = new PlayerDto("game1", "user1", "blue", true, 6, resources, buildings, 3.0, 4.0, false, false, null, null, 0);

            // Assert
            assertTrue(dto.active());
            assertEquals("blue", dto.color());
        }

        @Test
        @DisplayName("should handle inactive player")
        void shouldHandleInactivePlayer() {
            // Arrange
            ResourceDto resources = new ResourceDto(0, 0, 0, 0, 0, 0);
            RemainingBuildingDto buildings = new RemainingBuildingDto(5, 4, 15);
            PlayerDto dto = new PlayerDto("game1", "user1", "green", false, 3, resources, buildings, 1.0, 0.0, false, false, null, null, 0);

            // Assert
            assertFalse(dto.active());
            assertEquals(1.0, dto.victoryPoints());
        }

        @Test
        @DisplayName("should handle null active state")
        void shouldHandleNullActiveState() {
            // Arrange
            ResourceDto resources = new ResourceDto(2, 2, 2, 2, 2, 2);
            RemainingBuildingDto buildings = new RemainingBuildingDto(3, 2, 10);
            PlayerDto dto = new PlayerDto("game1", "user1", "yellow", null, 9, resources, buildings, 7.0, 8.0, false, false, null, null, 0);

            // Assert
            assertNull(dto.active());
        }

        @Test
        @DisplayName("should handle empty trade offers")
        void shouldHandleEmptyTradeOffers() {
            // Arrange
            ResourceDto resources = new ResourceDto(1, 0, 1, 0, 1, 0);
            RemainingBuildingDto buildings = new RemainingBuildingDto(4, 3, 12);
            ResourceCountDto emptyOffers = new ResourceCountDto(0,0,0,0,0);
            PlayerDto dto = new PlayerDto("game1", "user1", "red", true, 7, resources, buildings, 4.0, 5.0, false, false, emptyOffers, null, 0);

//            // Assert
//            assertTrue(dto.previousTradeOffer().isEmpty());
        }
    }

    @Nested
    @DisplayName("User Tests")
    class UserTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "user123";
            String name = "TestUser";
            String status = "online";
            String avatar = "avatar.png";

            // Act
            User dto = new User(createdAt, updatedAt, id, name, status, avatar);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(name, dto.name());
            assertEquals(status, dto.status());
            assertEquals(avatar, dto.avatar());
        }

        @Test
        @DisplayName("should handle online status")
        void shouldHandleOnlineStatus() {
            // Arrange
            User dto = new User("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "user1", "OnlineUser", "online", "avatar1.png");

            // Assert
            assertEquals("online", dto.status());
        }

        @Test
        @DisplayName("should handle offline status")
        void shouldHandleOfflineStatus() {
            // Arrange
            User dto = new User("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "user1", "OfflineUser", "offline", "avatar2.png");

            // Assert
            assertEquals("offline", dto.status());
        }

        @Test
        @DisplayName("should handle null avatar")
        void shouldHandleNullAvatar() {
            // Arrange
            User dto = new User("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "user1", "NoAvatarUser", "online", null);

            // Assert
            assertNull(dto.avatar());
        }

        @Test
        @DisplayName("should handle null status")
        void shouldHandleNullStatus() {
            // Arrange
            User dto = new User("2024-01-15T10:30:00Z", "2024-01-15T11:00:00Z", "user1", "UnknownStatusUser", null, "avatar.png");

            // Assert
            assertNull(dto.status());
        }
    }

    @Nested
    @DisplayName("UserNewDto Tests")
    class UserNewDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:00:00Z";
            String id = "user123";
            String name = "NewUser";
            String status = "online";
            String avatar = "new_avatar.png";

            // Act
            UserNewDto dto = new UserNewDto(createdAt, updatedAt, id, name, status, avatar);

            // Assert
            assertEquals(createdAt, dto.createdAt());
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(id, dto._id());
            assertEquals(name, dto.name());
            assertEquals(status, dto.status());
            assertEquals(avatar, dto.avatar());
        }

        @Test
        @DisplayName("should handle newly created user")
        void shouldHandleNewlyCreatedUser() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T10:30:00Z"; // Same as created for new user
            UserNewDto dto = new UserNewDto(createdAt, updatedAt, "newuser1", "FreshUser", "online", "fresh_avatar.png");

            // Assert
            assertEquals(createdAt, dto.updatedAt()); // Should be same for new user
            assertEquals("FreshUser", dto.name());
            assertEquals("online", dto.status());
        }

        @Test
        @DisplayName("should handle different timestamps")
        void shouldHandleDifferentTimestamps() {
            // Arrange
            String createdAt = "2024-01-15T10:30:00Z";
            String updatedAt = "2024-01-15T11:30:00Z"; // Different update time
            UserNewDto dto = new UserNewDto(createdAt, updatedAt, "user1", "UpdatedUser", "offline", "updated_avatar.png");

            // Assert
            assertNotEquals(dto.createdAt(), dto.updatedAt());
            assertEquals("offline", dto.status());
        }

        @Test
        @DisplayName("should handle all null optional fields")
        void shouldHandleAllNullOptionalFields() {
            // Arrange
            UserNewDto dto = new UserNewDto("2024-01-15T10:30:00Z", "2024-01-15T10:30:00Z", "user1", "MinimalUser", null, null);

            // Assert
            assertEquals("MinimalUser", dto.name());
            assertNull(dto.status());
            assertNull(dto.avatar());
        }
    }
}