package de.uniks.stp25.dto;

import de.uniks.stp25.api.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Create DTO Tests")
public class CreateDtoTest {

    @Nested
    @DisplayName("CreateAchievementDto Tests")
    class CreateAchievementDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String unlockedAt = "2024-01-15T10:30:00Z";
            double progress = 75.5;

            // Act
            CreateAchievementDto dto = new CreateAchievementDto(unlockedAt, progress);

            // Assert
            assertEquals(unlockedAt, dto.unlockedAt());
            assertEquals(progress, dto.progress());
        }

        @Test
        @DisplayName("should handle null unlockedAt")
        void shouldHandleNullUnlockedAt() {
            // Arrange
            String unlockedAt = null;
            double progress = 50.0;

            // Act
            CreateAchievementDto dto = new CreateAchievementDto(unlockedAt, progress);

            // Assert
            assertNull(dto.unlockedAt());
            assertEquals(progress, dto.progress());
        }

        @Test
        @DisplayName("should handle zero progress")
        void shouldHandleZeroProgress() {
            // Arrange
            String unlockedAt = "2024-01-15T10:30:00Z";
            double progress = 0.0;

            // Act
            CreateAchievementDto dto = new CreateAchievementDto(unlockedAt, progress);

            // Assert
            assertEquals(unlockedAt, dto.unlockedAt());
            assertEquals(0.0, dto.progress());
        }

        @Test
        @DisplayName("should handle complete progress")
        void shouldHandleCompleteProgress() {
            // Arrange
            String unlockedAt = "2024-01-15T10:30:00Z";
            double progress = 100.0;

            // Act
            CreateAchievementDto dto = new CreateAchievementDto(unlockedAt, progress);

            // Assert
            assertEquals(unlockedAt, dto.unlockedAt());
            assertEquals(100.0, dto.progress());
        }
    }

    @Nested
    @DisplayName("CreateBuildingDto Tests")
    class CreateBuildingDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            int x = 2;
            int y = -1;
            int z = -1;
            int side = 3;
            String type = "settlement";

            // Act
            CreateBuildingDto dto = new CreateBuildingDto(x, y, z, side, type);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
            assertEquals(side, dto.side());
            assertEquals(type, dto.type());
        }

        @Test
        @DisplayName("should handle negative coordinates")
        void shouldHandleNegativeCoordinates() {
            // Arrange
            int x = -2;
            int y = -3;
            int z = 5;
            int side = 0;
            String type = "road";

            // Act
            CreateBuildingDto dto = new CreateBuildingDto(x, y, z, side, type);

            // Assert
            assertEquals(-2, dto.x());
            assertEquals(-3, dto.y());
            assertEquals(5, dto.z());
            assertEquals(0, dto.side());
            assertEquals("road", dto.type());
        }

        @Test
        @DisplayName("should handle city type")
        void shouldHandleCityType() {
            // Arrange
            int x = 0;
            int y = 0;
            int z = 0;
            int side = 1;
            String type = "city";

            // Act
            CreateBuildingDto dto = new CreateBuildingDto(x, y, z, side, type);

            // Assert
            assertEquals("city", dto.type());
        }

        @Test
        @DisplayName("should handle null type")
        void shouldHandleNullType() {
            // Arrange
            int x = 1;
            int y = 1;
            int z = -2;
            int side = 2;
            String type = null;

            // Act
            CreateBuildingDto dto = new CreateBuildingDto(x, y, z, side, type);

            // Assert
            assertNull(dto.type());
        }
    }

    @Nested
    @DisplayName("CreateGameDto Tests")
    class CreateGameDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "Test Game";
            boolean started = false;
            GameSettingsDto settings = new GameSettingsDto(3, 10, null, false, 0);
            String password = "secret123";

            // Act
            CreateGameDto dto = new CreateGameDto(name, started, settings, password);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(started, dto.started());
            assertEquals(settings, dto.settings());
            assertEquals(password, dto.password());
        }

        @Test
        @DisplayName("should handle started game")
        void shouldHandleStartedGame() {
            // Arrange
            String name = "Started Game";
            boolean started = true;
            GameSettingsDto settings = new GameSettingsDto(4, 12, null, false, 0);
            String password = null;

            // Act
            CreateGameDto dto = new CreateGameDto(name, started, settings, password);

            // Assert
            assertEquals("Started Game", dto.name());
            assertTrue(dto.started());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle null password")
        void shouldHandleNullPassword() {
            // Arrange
            String name = "Public Game";
            boolean started = false;
            GameSettingsDto settings = new GameSettingsDto(2, 8, null, false, 0);
            String password = null;

            // Act
            CreateGameDto dto = new CreateGameDto(name, started, settings, password);

            // Assert
            assertEquals("Public Game", dto.name());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle null settings")
        void shouldHandleNullSettings() {
            // Arrange
            String name = "Default Game";
            boolean started = false;
            GameSettingsDto settings = null;
            String password = "test";

            // Act
            CreateGameDto dto = new CreateGameDto(name, started, settings, password);

            // Assert
            assertEquals("Default Game", dto.name());
            assertNull(dto.settings());
        }
    }

    @Nested
    @DisplayName("CreateGroupDto Tests")
    class CreateGroupDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "Test Group";
            List<String> members = Arrays.asList("user1", "user2", "user3");

            // Act
            CreateGroupDto dto = new CreateGroupDto(name, members);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(members, dto.members());
            assertEquals(3, dto.members().size());
        }

        @Test
        @DisplayName("should handle empty members list")
        void shouldHandleEmptyMembersList() {
            // Arrange
            String name = "Empty Group";
            List<String> members = List.of();

            // Act
            CreateGroupDto dto = new CreateGroupDto(name, members);

            // Assert
            assertEquals("Empty Group", dto.name());
            assertTrue(dto.members().isEmpty());
        }

        @Test
        @DisplayName("should handle null members list")
        void shouldHandleNullMembersList() {
            // Arrange
            String name = "Null Members Group";
            List<String> members = null;

            // Act
            CreateGroupDto dto = new CreateGroupDto(name, members);

            // Assert
            assertEquals("Null Members Group", dto.name());
            assertNull(dto.members());
        }

        @Test
        @DisplayName("should handle single member")
        void shouldHandleSingleMember() {
            // Arrange
            String name = "Solo Group";
            List<String> members = List.of("solo_user");

            // Act
            CreateGroupDto dto = new CreateGroupDto(name, members);

            // Assert
            assertEquals("Solo Group", dto.name());
            assertEquals(1, dto.members().size());
            assertEquals("solo_user", dto.members().getFirst());
        }
    }

    @Nested
    @DisplayName("CreateMemberDto Tests")
    class CreateMemberDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            Boolean ready = true;
            String color = "red";
            Boolean spectator = false;
            String password = "member123";

            // Act
            CreateMemberDto dto = new CreateMemberDto(ready, color, spectator, password);

            // Assert
            assertEquals(ready, dto.ready());
            assertEquals(color, dto.color());
            assertEquals(spectator, dto.spectator());
            assertEquals(password, dto.password());
        }

        @Test
        @DisplayName("should handle spectator member")
        void shouldHandleSpectatorMember() {
            // Arrange
            Boolean ready = null;
            String color = null;
            Boolean spectator = true;
            String password = "spectator_pass";

            // Act
            CreateMemberDto dto = new CreateMemberDto(ready, color, spectator, password);

            // Assert
            assertNull(dto.ready());
            assertNull(dto.color());
            assertTrue(dto.spectator());
            assertEquals("spectator_pass", dto.password());
        }

        @Test
        @DisplayName("should handle not ready member")
        void shouldHandleNotReadyMember() {
            // Arrange
            Boolean ready = false;
            String color = "blue";
            Boolean spectator = false;
            String password = null;

            // Act
            CreateMemberDto dto = new CreateMemberDto(ready, color, spectator, password);

            // Assert
            assertFalse(dto.ready());
            assertEquals("blue", dto.color());
            assertFalse(dto.spectator());
            assertNull(dto.password());
        }

        @Test
        @DisplayName("should handle all null values")
        void shouldHandleAllNullValues() {
            // Arrange
            Boolean ready = null;
            String color = null;
            Boolean spectator = null;
            String password = null;

            // Act
            CreateMemberDto dto = new CreateMemberDto(ready, color, spectator, password);

            // Assert
            assertNull(dto.ready());
            assertNull(dto.color());
            assertNull(dto.spectator());
            assertNull(dto.password());
        }
    }

    @Nested
    @DisplayName("CreateMessageDto Tests")
    class CreateMessageDtoTests {

        @Test
        @DisplayName("should create instance with body")
        void shouldCreateInstanceWithBody() {
            // Arrange
            String body = "Hello, this is a test message!";

            // Act
            CreateMessageDto dto = new CreateMessageDto(body);

            // Assert
            assertEquals(body, dto.body());
        }

        @Test
        @DisplayName("should handle empty body")
        void shouldHandleEmptyBody() {
            // Arrange
            String body = "";

            // Act
            CreateMessageDto dto = new CreateMessageDto(body);

            // Assert
            assertEquals("", dto.body());
        }

        @Test
        @DisplayName("should handle null body")
        void shouldHandleNullBody() {
            // Arrange
            String body = null;

            // Act
            CreateMessageDto dto = new CreateMessageDto(body);

            // Assert
            assertNull(dto.body());
        }

        @Test
        @DisplayName("should handle long message body")
        void shouldHandleLongMessageBody() {
            // Arrange
            String body = "This is a very long message body that contains multiple sentences and should be handled correctly by the DTO without any issues.";

            // Act
            CreateMessageDto dto = new CreateMessageDto(body);

            // Assert
            assertEquals(body, dto.body());
            assertTrue(dto.body().length() > 100);
        }

        @Test
        @DisplayName("should handle special characters in body")
        void shouldHandleSpecialCharactersInBody() {
            // Arrange
            String body = "Special chars: !@#$%^&*()_+-={}|[]\\:;\"'<>?,./";

            // Act
            CreateMessageDto dto = new CreateMessageDto(body);

            // Assert
            assertEquals(body, dto.body());
        }
    }

    @Nested
    @DisplayName("CreateMoveDto Tests")
    class CreateMoveDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String action = "build";
            RobberDto rob = new RobberDto(1.0, 2.0, -3.0, "player1");
            ResourceCountDto resources = new ResourceCountDto(2, 1, 0, 1, 0);
            String partner = "player2";
            CreateBuildingDto building = new CreateBuildingDto(0, 1, -1, 2, "settlement");

            // Act
            CreateMoveDto dto = new CreateMoveDto(action, rob, resources, partner, building, null);

            // Assert
            assertEquals(action, dto.action());
            assertEquals(rob, dto.rob());
            assertEquals(resources, dto.resources());
            assertEquals(partner, dto.partner());
            assertEquals(building, dto.building());
        }

        @Test
        @DisplayName("should handle roll action")
        void shouldHandleRollAction() {
            // Arrange
            String action = "roll";
            RobberDto rob = null;
            ResourceCountDto resources = null;
            String partner = null;
            CreateBuildingDto building = null;

            // Act
            CreateMoveDto dto = new CreateMoveDto(action, rob, resources, partner, building, null);

            // Assert
            assertEquals("roll", dto.action());
            assertNull(dto.rob());
            assertNull(dto.resources());
            assertNull(dto.partner());
            assertNull(dto.building());
        }

        @Test
        @DisplayName("should handle trade action")
        void shouldHandleTradeAction() {
            // Arrange
            String action = "trade";
            RobberDto rob = null;
            ResourceCountDto resources = new ResourceCountDto(0, 0, 2, 0, 0);
            String partner = "bank";
            CreateBuildingDto building = null;

            // Act
            CreateMoveDto dto = new CreateMoveDto(action, rob, resources, partner, building, null);

            // Assert
            assertEquals("trade", dto.action());
            assertNull(dto.rob());
            assertEquals(resources, dto.resources());
            assertEquals("bank", dto.partner());
            assertNull(dto.building());
        }

        @Test
        @DisplayName("should handle rob move action")
        void shouldHandleRobberMoveAction() {
            // Arrange
            String action = "rob";
            RobberDto rob = new RobberDto(2.0, -1.0, -1.0, "target_player");
            ResourceCountDto resources = null;
            String partner = null;
            CreateBuildingDto building = null;

            // Act
            CreateMoveDto dto = new CreateMoveDto(action, rob, resources, partner, building, null);

            // Assert
            assertEquals("rob", dto.action());
            assertEquals(rob, dto.rob());
            assertEquals("target_player", dto.rob().target());
            assertNull(dto.resources());
            assertNull(dto.partner());
            assertNull(dto.building());
        }

        @Test
        @DisplayName("should handle all null values except action")
        void shouldHandleAllNullValuesExceptAction() {
            // Arrange
            String action = "end_turn";
            RobberDto rob = null;
            ResourceCountDto resources = null;
            String partner = null;
            CreateBuildingDto building = null;

            // Act
            CreateMoveDto dto = new CreateMoveDto(action, rob, resources, partner, building, null);

            // Assert
            assertEquals("end_turn", dto.action());
            assertNull(dto.rob());
            assertNull(dto.resources());
            assertNull(dto.partner());
            assertNull(dto.building());
        }
    }
}