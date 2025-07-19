package de.uniks.stp25.dto;

import de.uniks.stp25.api.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Simple Data DTO Tests")
public class SimpleDataDtoTest {

    @Nested
    @DisplayName("AchievementSummaryDto Tests")
    class AchievementSummaryDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String id = "achievement_master";
            double started = 15.0;
            double unlocked = 8.0;
            double progress = 53.33;

            // Act
            AchievementSummaryDto dto = new AchievementSummaryDto(id, started, unlocked, progress);

            // Assert
            assertEquals(id, dto.id());
            assertEquals(started, dto.started());
            assertEquals(unlocked, dto.unlocked());
            assertEquals(progress, dto.progress());
        }

        @Test
        @DisplayName("should handle zero statistics")
        void shouldHandleZeroStatistics() {
            // Arrange
            AchievementSummaryDto dto = new AchievementSummaryDto("new_player", 0.0, 0.0, 0.0);

            // Assert
            assertEquals(0.0, dto.started());
            assertEquals(0.0, dto.unlocked());
            assertEquals(0.0, dto.progress());
        }

        @Test
        @DisplayName("should handle partial completion")
        void shouldHandlePartialCompletion() {
            // Arrange
            AchievementSummaryDto dto = new AchievementSummaryDto("progress_user", 10.0, 3.0, 30.0);

            // Assert
            assertTrue(dto.started() > dto.unlocked());
            assertEquals(30.0, dto.progress());
        }

        @Test
        @DisplayName("should handle complete achievement")
        void shouldHandleCompleteAchievement() {
            // Arrange
            AchievementSummaryDto dto = new AchievementSummaryDto("completionist", 20.0, 20.0, 100.0);

            // Assert
            assertEquals(dto.started(), dto.unlocked());
            assertEquals(100.0, dto.progress());
        }
    }

    @Nested
    @DisplayName("ExpectedMoveDto Tests")
    class ExpectedMoveDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String action = "build_settlement";
            List<String> players = Arrays.asList("player1", "player2");

            // Act
            ExpectedMoveDto dto = new ExpectedMoveDto(action, players);

            // Assert
            assertEquals(action, dto.action());
            assertEquals(players, dto.players());
            assertEquals(2, dto.players().size());
        }

        @Test
        @DisplayName("should handle single player action")
        void shouldHandleSinglePlayerAction() {
            // Arrange
            List<String> players = Arrays.asList("solo_player");
            ExpectedMoveDto dto = new ExpectedMoveDto("roll_dice", players);

            // Assert
            assertEquals("roll_dice", dto.action());
            assertEquals(1, dto.players().size());
            assertEquals("solo_player", dto.players().get(0));
        }

        @Test
        @DisplayName("should handle multiple players action")
        void shouldHandleMultiplePlayersAction() {
            // Arrange
            List<String> players = Arrays.asList("p1", "p2", "p3", "p4");
            ExpectedMoveDto dto = new ExpectedMoveDto("discard_cards", players);

            // Assert
            assertEquals("discard_cards", dto.action());
            assertEquals(4, dto.players().size());
        }

        @Test
        @DisplayName("should handle empty players list")
        void shouldHandleEmptyPlayersList() {
            // Arrange
            List<String> players = Arrays.asList();
            ExpectedMoveDto dto = new ExpectedMoveDto("game_end", players);

            // Assert
            assertEquals("game_end", dto.action());
            assertTrue(dto.players().isEmpty());
        }

        @Test
        @DisplayName("should handle null players list")
        void shouldHandleNullPlayersList() {
            // Arrange
            ExpectedMoveDto dto = new ExpectedMoveDto("system_action", null);

            // Assert
            assertEquals("system_action", dto.action());
            assertNull(dto.players());
        }
    }

    @Nested
    @DisplayName("FriendsStatusUpdateDto Tests")
    class FriendsStatusUpdateDtoTests {

        @Test
        @DisplayName("should create instance with status")
        void shouldCreateInstanceWithStatus() {
            // Arrange
            String status = "online";

            // Act
            FriendsStatusUpdateDto dto = new FriendsStatusUpdateDto(status);

            // Assert
            assertEquals(status, dto.status());
        }

        @Test
        @DisplayName("should handle online status")
        void shouldHandleOnlineStatus() {
            // Arrange
            FriendsStatusUpdateDto dto = new FriendsStatusUpdateDto("online");

            // Assert
            assertEquals("online", dto.status());
        }

        @Test
        @DisplayName("should handle offline status")
        void shouldHandleOfflineStatus() {
            // Arrange
            FriendsStatusUpdateDto dto = new FriendsStatusUpdateDto("offline");

            // Assert
            assertEquals("offline", dto.status());
        }

        @Test
        @DisplayName("should handle away status")
        void shouldHandleAwayStatus() {
            // Arrange
            FriendsStatusUpdateDto dto = new FriendsStatusUpdateDto("away");

            // Assert
            assertEquals("away", dto.status());
        }

        @Test
        @DisplayName("should handle null status")
        void shouldHandleNullStatus() {
            // Arrange
            FriendsStatusUpdateDto dto = new FriendsStatusUpdateDto(null);

            // Assert
            assertNull(dto.status());
        }
    }

    @Nested
    @DisplayName("GameSettingsDto Tests")
    class GameSettingsDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            int mapRadius = 3;
            int victoryPoints = 10;

            // Act
            GameSettingsDto dto = new GameSettingsDto(mapRadius, victoryPoints, null, false, 0);

            // Assert
            assertEquals(mapRadius, dto.mapRadius());
            assertEquals(victoryPoints, dto.victoryPoints());
        }

        @Test
        @DisplayName("should handle small map settings")
        void shouldHandleSmallMapSettings() {
            // Arrange
            GameSettingsDto dto = new GameSettingsDto(2, 8, null, false, 0);

            // Assert
            assertEquals(2, dto.mapRadius());
            assertEquals(8, dto.victoryPoints());
        }

        @Test
        @DisplayName("should handle large map settings")
        void shouldHandleLargeMapSettings() {
            // Arrange
            GameSettingsDto dto = new GameSettingsDto(5, 15, null, false, 0);

            // Assert
            assertEquals(5, dto.mapRadius());
            assertEquals(15, dto.victoryPoints());
        }

        @Test
        @DisplayName("should handle standard game settings")
        void shouldHandleStandardGameSettings() {
            // Arrange
            GameSettingsDto dto = new GameSettingsDto(3, 10, null, false, 0);

            // Assert
            assertEquals(3, dto.mapRadius());
            assertEquals(10, dto.victoryPoints());
        }

        @Test
        @DisplayName("should handle quick game settings")
        void shouldHandleQuickGameSettings() {
            // Arrange
            GameSettingsDto dto = new GameSettingsDto(2, 5, null, false, 0);

            // Assert
            assertEquals(2, dto.mapRadius());
            assertEquals(5, dto.victoryPoints());
        }
    }

    @Nested
    @DisplayName("HarborDto Tests")
    class HarborDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            double x = 2.0;
            double y = -1.0;
            double z = -1.0;
            String type = "generic";
            double side = 3.0;

            // Act
            HarborDto dto = new HarborDto(x, y, z, type, side);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
            assertEquals(type, dto.type());
            assertEquals(side, dto.side());
        }

        @Test
        @DisplayName("should handle generic harbor")
        void shouldHandleGenericHarbor() {
            // Arrange
            HarborDto dto = new HarborDto(0.0, 0.0, 0.0, "generic", 0.0);

            // Assert
            assertEquals("generic", dto.type());
        }

        @Test
        @DisplayName("should handle resource specific harbors")
        void shouldHandleResourceSpecificHarbors() {
            // Arrange
            HarborDto wheatHarbor = new HarborDto(1.0, 1.0, -2.0, "wheat", 1.0);
            HarborDto oreHarbor = new HarborDto(2.0, -1.0, -1.0, "ore", 2.0);
            HarborDto brickHarbor = new HarborDto(-1.0, 2.0, -1.0, "brick", 3.0);

            // Assert
            assertEquals("wheat", wheatHarbor.type());
            assertEquals("ore", oreHarbor.type());
            assertEquals("brick", brickHarbor.type());
        }

        @Test
        @DisplayName("should handle different side positions")
        void shouldHandleDifferentSidePositions() {
            // Arrange
            HarborDto dto1 = new HarborDto(0.0, 1.0, -1.0, "lumber", 0.0);
            HarborDto dto2 = new HarborDto(1.0, 0.0, -1.0, "wool", 5.0);

            // Assert
            assertEquals(0.0, dto1.side());
            assertEquals(5.0, dto2.side());
        }

        @Test
        @DisplayName("should handle negative coordinates")
        void shouldHandleNegativeCoordinates() {
            // Arrange
            HarborDto dto = new HarborDto(-2.0, -3.0, 5.0, "generic", 4.0);

            // Assert
            assertEquals(-2.0, dto.x());
            assertEquals(-3.0, dto.y());
            assertEquals(5.0, dto.z());
        }
    }

    @Nested
    @DisplayName("MapDto Tests")
    class MapDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String gameId = "game123";
            List<TileDto> tiles = Arrays.asList(
                    new TileDto(0.0, 0.0, 0.0, "desert", 0),
                    new TileDto(1.0, 0.0, -1.0, "wheat", 6)
            );
            List<HarborDto> harbors = Arrays.asList(
                    new HarborDto(2.0, -1.0, -1.0, "generic", 0.0)
            );

            // Act
            MapDto dto = new MapDto(gameId, tiles, harbors);

            // Assert
            assertEquals(gameId, dto.gameId());
            assertEquals(tiles, dto.tiles());
            assertEquals(harbors, dto.harbors());
            assertEquals(2, dto.tiles().size());
            assertEquals(1, dto.harbors().size());
        }

        @Test
        @DisplayName("should handle empty tiles and harbors")
        void shouldHandleEmptyTilesAndHarbors() {
            // Arrange
            List<TileDto> emptyTiles = Arrays.asList();
            List<HarborDto> emptyHarbors = Arrays.asList();
            MapDto dto = new MapDto("empty_game", emptyTiles, emptyHarbors);

            // Assert
            assertTrue(dto.tiles().isEmpty());
            assertTrue(dto.harbors().isEmpty());
        }

        @Test
        @DisplayName("should handle null tiles and harbors")
        void shouldHandleNullTilesAndHarbors() {
            // Arrange
            MapDto dto = new MapDto("null_game", null, null);

            // Assert
            assertNull(dto.tiles());
            assertNull(dto.harbors());
        }

        @Test
        @DisplayName("should handle large map with many tiles")
        void shouldHandleLargeMapWithManyTiles() {
            // Arrange
            List<TileDto> manyTiles = Arrays.asList(
                    new TileDto(0.0, 0.0, 0.0, "desert", 0),
                    new TileDto(1.0, 0.0, -1.0, "wheat", 6),
                    new TileDto(0.0, 1.0, -1.0, "ore", 8),
                    new TileDto(-1.0, 1.0, 0.0, "brick", 4),
                    new TileDto(-1.0, 0.0, 1.0, "lumber", 9)
            );
            MapDto dto = new MapDto("large_game", manyTiles, Arrays.asList());

            // Assert
            assertEquals(5, dto.tiles().size());
            assertEquals("large_game", dto.gameId());
        }
    }

    @Nested
    @DisplayName("Point3D Tests")
    class Point3DTests {

        @Test
        @DisplayName("should create instance with all coordinates")
        void shouldCreateInstanceWithAllCoordinates() {
            // Arrange
            double x = 1.5;
            double y = -2.7;
            double z = 3.14;

            // Act
            Point3D dto = new Point3D(x, y, z);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
        }

        @Test
        @DisplayName("should handle origin point")
        void shouldHandleOriginPoint() {
            // Arrange
            Point3D dto = new Point3D(0.0, 0.0, 0.0);

            // Assert
            assertEquals(0.0, dto.x());
            assertEquals(0.0, dto.y());
            assertEquals(0.0, dto.z());
        }

        @Test
        @DisplayName("should handle negative coordinates")
        void shouldHandleNegativeCoordinates() {
            // Arrange
            Point3D dto = new Point3D(-1.0, -2.0, -3.0);

            // Assert
            assertEquals(-1.0, dto.x());
            assertEquals(-2.0, dto.y());
            assertEquals(-3.0, dto.z());
        }

        @Test
        @DisplayName("should handle mixed positive and negative coordinates")
        void shouldHandleMixedCoordinates() {
            // Arrange
            Point3D dto = new Point3D(5.0, -3.0, 2.0);

            // Assert
            assertEquals(5.0, dto.x());
            assertEquals(-3.0, dto.y());
            assertEquals(2.0, dto.z());
        }

        @Test
        @DisplayName("should handle decimal coordinates")
        void shouldHandleDecimalCoordinates() {
            // Arrange
            Point3D dto = new Point3D(1.234, 5.678, -9.012);

            // Assert
            assertEquals(1.234, dto.x(), 0.001);
            assertEquals(5.678, dto.y(), 0.001);
            assertEquals(-9.012, dto.z(), 0.001);
        }
    }

    @Nested
    @DisplayName("RefreshDto Tests")
    class RefreshDtoTests {

        @Test
        @DisplayName("should create instance with refresh token")
        void shouldCreateInstanceWithRefreshToken() {
            // Arrange
            String refreshToken = "refresh_token_123456789";

            // Act
            RefreshDto dto = new RefreshDto(refreshToken);

            // Assert
            assertEquals(refreshToken, dto.refreshToken());
        }

        @Test
        @DisplayName("should handle long refresh token")
        void shouldHandleLongRefreshToken() {
            // Arrange
            String longToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ";
            RefreshDto dto = new RefreshDto(longToken);

            // Assert
            assertEquals(longToken, dto.refreshToken());
            assertTrue(dto.refreshToken().length() > 50);
        }

        @Test
        @DisplayName("should handle empty refresh token")
        void shouldHandleEmptyRefreshToken() {
            // Arrange
            RefreshDto dto = new RefreshDto("");

            // Assert
            assertEquals("", dto.refreshToken());
        }

        @Test
        @DisplayName("should handle null refresh token")
        void shouldHandleNullRefreshToken() {
            // Arrange
            RefreshDto dto = new RefreshDto(null);

            // Assert
            assertNull(dto.refreshToken());
        }
    }

    @Nested
    @DisplayName("RemainingBuildingDto Tests")
    class RemainingBuildingDtoTests {

        @Test
        @DisplayName("should create instance with all building counts")
        void shouldCreateInstanceWithAllBuildingCounts() {
            // Arrange
            int settlement = 5;
            int city = 4;
            int road = 15;

            // Act
            RemainingBuildingDto dto = new RemainingBuildingDto(settlement, city, road);

            // Assert
            assertEquals(settlement, dto.settlement());
            assertEquals(city, dto.city());
            assertEquals(road, dto.road());
        }

        @Test
        @DisplayName("should handle starting building counts")
        void shouldHandleStartingBuildingCounts() {
            // Arrange
            RemainingBuildingDto dto = new RemainingBuildingDto(5, 4, 15);

            // Assert
            assertEquals(5, dto.settlement());
            assertEquals(4, dto.city());
            assertEquals(15, dto.road());
        }

        @Test
        @DisplayName("should handle partially used buildings")
        void shouldHandlePartiallyUsedBuildings() {
            // Arrange
            RemainingBuildingDto dto = new RemainingBuildingDto(3, 2, 8);

            // Assert
            assertEquals(3, dto.settlement());
            assertEquals(2, dto.city());
            assertEquals(8, dto.road());
        }

        @Test
        @DisplayName("should handle depleted building types")
        void shouldHandleDepletedBuildingTypes() {
            // Arrange
            RemainingBuildingDto dto = new RemainingBuildingDto(0, 0, 5);

            // Assert
            assertEquals(0, dto.settlement());
            assertEquals(0, dto.city());
            assertEquals(5, dto.road());
        }

        @Test
        @DisplayName("should handle all buildings used")
        void shouldHandleAllBuildingsUsed() {
            // Arrange
            RemainingBuildingDto dto = new RemainingBuildingDto(0, 0, 0);

            // Assert
            assertEquals(0, dto.settlement());
            assertEquals(0, dto.city());
            assertEquals(0, dto.road());
        }
    }

    @Nested
    @DisplayName("ResourceDto Tests")
    class ResourceDtoTests {

        @Test
        @DisplayName("should create instance with all resource types")
        void shouldCreateInstanceWithAllResourceTypes() {
            // Arrange
            int unknown = 2;
            int grain = 3;
            int brick = 1;
            int ore = 4;
            int lumber = 2;
            int wool = 5;

            // Act
            ResourceDto dto = new ResourceDto(unknown, grain, brick, ore, lumber, wool);

            // Assert
            assertEquals(unknown, dto.unknown());
            assertEquals(grain, dto.grain());
            assertEquals(brick, dto.brick());
            assertEquals(ore, dto.ore());
            assertEquals(lumber, dto.lumber());
            assertEquals(wool, dto.wool());
        }

        @Test
        @DisplayName("should handle no resources")
        void shouldHandleNoResources() {
            // Arrange
            ResourceDto dto = new ResourceDto(0, 0, 0, 0, 0, 0);

            // Assert
            assertEquals(0, dto.unknown());
            assertEquals(0, dto.grain());
            assertEquals(0, dto.brick());
            assertEquals(0, dto.ore());
            assertEquals(0, dto.lumber());
            assertEquals(0, dto.wool());
        }

        @Test
        @DisplayName("should handle single resource type")
        void shouldHandleSingleResourceType() {
            // Arrange
            ResourceDto dto = new ResourceDto(0, 5, 0, 0, 0, 0);

            // Assert
            assertEquals(5, dto.grain());
            assertEquals(0, dto.brick());
            assertEquals(0, dto.ore());
        }

        @Test
        @DisplayName("should handle large resource amounts")
        void shouldHandleLargeResourceAmounts() {
            // Arrange
            ResourceDto dto = new ResourceDto(10, 15, 8, 12, 20, 18);

            // Assert
            assertEquals(10, dto.unknown());
            assertEquals(15, dto.grain());
            assertEquals(8, dto.brick());
            assertEquals(12, dto.ore());
            assertEquals(20, dto.lumber());
            assertEquals(18, dto.wool());
        }

        @Test
        @DisplayName("should handle mixed resource distribution")
        void shouldHandleMixedResourceDistribution() {
            // Arrange
            ResourceDto dto = new ResourceDto(1, 0, 3, 2, 0, 1);

            // Assert
            assertEquals(1, dto.unknown());
            assertEquals(0, dto.grain());
            assertEquals(3, dto.brick());
            assertEquals(2, dto.ore());
            assertEquals(0, dto.lumber());
            assertEquals(1, dto.wool());
        }
    }

    @Nested
    @DisplayName("RobberDto Tests")
    class RobberDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            double x = 2.0;
            double y = -1.0;
            double z = -1.0;
            String target = "player123";

            // Act
            RobberDto dto = new RobberDto(x, y, z, target);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
            assertEquals(target, dto.target());
        }

        @Test
        @DisplayName("should handle robber on desert")
        void shouldHandleRobberOnDesert() {
            // Arrange
            RobberDto dto = new RobberDto(0.0, 0.0, 0.0, null);

            // Assert
            assertEquals(0.0, dto.x());
            assertEquals(0.0, dto.y());
            assertEquals(0.0, dto.z());
            assertNull(dto.target());
        }

        @Test
        @DisplayName("should handle robber with target")
        void shouldHandleRobberWithTarget() {
            // Arrange
            RobberDto dto = new RobberDto(1.0, 1.0, -2.0, "victim_player");

            // Assert
            assertEquals("victim_player", dto.target());
        }

        @Test
        @DisplayName("should handle robber without target")
        void shouldHandleRobberWithoutTarget() {
            // Arrange
            RobberDto dto = new RobberDto(2.0, -1.0, -1.0, null);

            // Assert
            assertNull(dto.target());
        }

        @Test
        @DisplayName("should handle different robber positions")
        void shouldHandleDifferentRobberPositions() {
            // Arrange
            RobberDto dto1 = new RobberDto(-1.0, 2.0, -1.0, "player1");
            RobberDto dto2 = new RobberDto(3.0, -2.0, -1.0, "player2");

            // Assert
            assertEquals(-1.0, dto1.x());
            assertEquals(2.0, dto1.y());
            assertEquals(3.0, dto2.x());
            assertEquals(-2.0, dto2.y());
        }
    }

    @Nested
    @DisplayName("StateDto Tests")
    class StateDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String updatedAt = "2024-01-15T11:00:00Z";
            String gameId = "game123";
            List<ExpectedMoveDto> expectedMoves = Arrays.asList(
                    new ExpectedMoveDto("roll", Arrays.asList("player1")),
                    new ExpectedMoveDto("build", Arrays.asList("player2"))
            );
            Point3D robberPosition = new Point3D(0.0, 0.0, 0.0);
            String winner = null;

            // Act
            StateDto dto = new StateDto(updatedAt, gameId, expectedMoves, robberPosition, winner);

            // Assert
            assertEquals(updatedAt, dto.updatedAt());
            assertEquals(gameId, dto.gameId());
            assertEquals(expectedMoves, dto.expectedMoves());
            assertEquals(robberPosition, dto.robber());
            assertEquals(winner, dto.winner());
        }

        @Test
        @DisplayName("should handle ongoing game state")
        void shouldHandleOngoingGameState() {
            // Arrange
            List<ExpectedMoveDto> moves = Arrays.asList(new ExpectedMoveDto("trade", Arrays.asList("active_player")));
            StateDto dto = new StateDto("2024-01-15T11:00:00Z", "ongoing_game", moves, new Point3D(1.0, 0.0, -1.0), null);

            // Assert
            assertNull(dto.winner());
            assertFalse(dto.expectedMoves().isEmpty());
        }

        @Test
        @DisplayName("should handle finished game state")
        void shouldHandleFinishedGameState() {
            // Arrange
            StateDto dto = new StateDto("2024-01-15T12:00:00Z", "finished_game", Arrays.asList(), new Point3D(2.0, -1.0, -1.0), "champion_player");

            // Assert
            assertEquals("champion_player", dto.winner());
            assertTrue(dto.expectedMoves().isEmpty());
        }

        @Test
        @DisplayName("should handle empty expected moves")
        void shouldHandleEmptyExpectedMoves() {
            // Arrange
            StateDto dto = new StateDto("2024-01-15T11:00:00Z", "game1", Arrays.asList(), new Point3D(0.0, 0.0, 0.0), null);

            // Assert
            assertTrue(dto.expectedMoves().isEmpty());
        }

        @Test
        @DisplayName("should handle null expected moves")
        void shouldHandleNullExpectedMoves() {
            // Arrange
            StateDto dto = new StateDto("2024-01-15T11:00:00Z", "game1", null, new Point3D(0.0, 0.0, 0.0), null);

            // Assert
            assertNull(dto.expectedMoves());
        }
    }

    @Nested
    @DisplayName("TileDto Tests")
    class TileDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            double x = 1.0;
            double y = 0.0;
            double z = -1.0;
            String type = "wheat";
            int numberToken = 6;

            // Act
            TileDto dto = new TileDto(x, y, z, type, numberToken);

            // Assert
            assertEquals(x, dto.x());
            assertEquals(y, dto.y());
            assertEquals(z, dto.z());
            assertEquals(type, dto.type());
            assertEquals(numberToken, dto.numberToken());
        }

        @Test
        @DisplayName("should handle desert tile")
        void shouldHandleDesertTile() {
            // Arrange
            TileDto dto = new TileDto(0.0, 0.0, 0.0, "desert", 0);

            // Assert
            assertEquals("desert", dto.type());
            assertEquals(0, dto.numberToken());
        }

        @Test
        @DisplayName("should handle resource tiles")
        void shouldHandleResourceTiles() {
            // Arrange
            TileDto wheat = new TileDto(1.0, 0.0, -1.0, "wheat", 6);
            TileDto ore = new TileDto(0.0, 1.0, -1.0, "ore", 8);
            TileDto brick = new TileDto(-1.0, 1.0, 0.0, "brick", 4);
            TileDto lumber = new TileDto(-1.0, 0.0, 1.0, "lumber", 9);
            TileDto wool = new TileDto(0.0, -1.0, 1.0, "wool", 11);

            // Assert
            assertEquals("wheat", wheat.type());
            assertEquals(6, wheat.numberToken());
            assertEquals("ore", ore.type());
            assertEquals(8, ore.numberToken());
            assertEquals("brick", brick.type());
            assertEquals("lumber", lumber.type());
            assertEquals("wool", wool.type());
        }

        @Test
        @DisplayName("should handle different number tokens")
        void shouldHandleDifferentNumberTokens() {
            // Arrange
            TileDto tile2 = new TileDto(1.0, 1.0, -2.0, "wheat", 2);
            TileDto tile12 = new TileDto(2.0, 0.0, -2.0, "ore", 12);
            TileDto tile7 = new TileDto(1.0, -1.0, 0.0, "brick", 7);

            // Assert
            assertEquals(2, tile2.numberToken());
            assertEquals(12, tile12.numberToken());
            assertEquals(7, tile7.numberToken());
        }

        @Test
        @DisplayName("should handle negative coordinates")
        void shouldHandleNegativeCoordinates() {
            // Arrange
            TileDto dto = new TileDto(-2.0, -1.0, 3.0, "lumber", 5);

            // Assert
            assertEquals(-2.0, dto.x());
            assertEquals(-1.0, dto.y());
            assertEquals(3.0, dto.z());
        }
    }

    @Nested
    @DisplayName("UserDto Tests")
    class UserDtoTests {

        @Test
        @DisplayName("should create instance with all fields")
        void shouldCreateInstanceWithAllFields() {
            // Arrange
            String name = "TestUser";
            String avatar = "avatar_image.png";
            String password = "secure_password123";

            // Act
            UserDto dto = new UserDto(name, avatar, password);

            // Assert
            assertEquals(name, dto.name());
            assertEquals(avatar, dto.avatar());
            assertEquals(password, dto.password());
        }

        @Test
        @DisplayName("should handle simple user creation")
        void shouldHandleSimpleUserCreation() {
            // Arrange
            UserDto dto = new UserDto("SimpleUser", "simple.png", "password");

            // Assert
            assertEquals("SimpleUser", dto.name());
            assertEquals("simple.png", dto.avatar());
            assertEquals("password", dto.password());
        }

        @Test
        @DisplayName("should handle user with long name")
        void shouldHandleUserWithLongName() {
            // Arrange
            UserDto dto = new UserDto("VeryLongUserNameThatExceedsNormalLength", "long_user.png", "longpass123");

            // Assert
            assertTrue(dto.name().length() > 20);
            assertEquals("long_user.png", dto.avatar());
        }

        @Test
        @DisplayName("should handle null avatar")
        void shouldHandleNullAvatar() {
            // Arrange
            UserDto dto = new UserDto("NoAvatarUser", null, "password123");

            // Assert
            assertEquals("NoAvatarUser", dto.name());
            assertNull(dto.avatar());
            assertEquals("password123", dto.password());
        }

        @Test
        @DisplayName("should handle different avatar formats")
        void shouldHandleDifferentAvatarFormats() {
            // Arrange
            UserDto pngUser = new UserDto("PngUser", "avatar.png", "pass1");
            UserDto jpgUser = new UserDto("JpgUser", "avatar.jpg", "pass2");
            UserDto urlUser = new UserDto("UrlUser", "https://example.com/avatar.png", "pass3");

            // Assert
            assertTrue(pngUser.avatar().endsWith(".png"));
            assertTrue(jpgUser.avatar().endsWith(".jpg"));
            assertTrue(urlUser.avatar().startsWith("https://"));
        }
    }
}