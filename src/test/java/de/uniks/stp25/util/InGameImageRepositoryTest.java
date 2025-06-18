package de.uniks.stp25.util;

import de.uniks.stp25.controller.ControllerTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;
import static de.uniks.stp25.util.InGameImageRepository.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class InGameImageRepositoryTest extends ControllerTest {
    InGameImageRepository repo;
    String style = "";

    @Test
    public void getTileTest() {
        repo = new InGameImageRepository();
        style = TWO_D_STYLE;
        assertEquals(repo.TWO_D_DESERT, repo.getTile(DESERT_TILE, style));
        assertEquals(repo.TWO_D_FIELDS, repo.getTile(FIELDS_TILE, style));
        assertEquals(repo.TWO_D_FOREST, repo.getTile(FOREST_TILE, style));
        assertEquals(repo.TWO_D_HILLS, repo.getTile(HILLS_TILE, style));
        assertEquals(repo.TWO_D_MOUNTAINS, repo.getTile(MOUNTAINS_TILE, style));
        assertEquals(repo.TWO_D_PASTURE, repo.getTile(PASTURE_TILE, style));

        style = THREE_D_STYLE;
        assertEquals(repo.THREE_D_DESERT, repo.getTile(DESERT_TILE, style));
        assertEquals(repo.THREE_D_FIELDS, repo.getTile(FIELDS_TILE, style));
        assertEquals(repo.THREE_D_FOREST, repo.getTile(FOREST_TILE, style));
        assertEquals(repo.THREE_D_HILLS, repo.getTile(HILLS_TILE, style));
        assertEquals(repo.THREE_D_MOUNTAINS, repo.getTile(MOUNTAINS_TILE, style));
        assertEquals(repo.THREE_D_PASTURE, repo.getTile(PASTURE_TILE, style));
    }

    @Test
    public void getBuildingTest() {
        repo = new InGameImageRepository();
        style = TWO_D_STYLE;
        assertEquals(repo.TWO_D_CITY, repo.getBuilding(CITY_BUILDING, style));
        assertEquals(repo.TWO_D_ROAD, repo.getBuilding(ROAD_BUILDING, style));
        assertEquals(repo.TWO_D_SETTLEMENT, repo.getBuilding(SETTLEMENT_BUILDING, style));

        style = THREE_D_STYLE;
        assertEquals(repo.THREE_D_CITY, repo.getBuilding(CITY_BUILDING, style));
        assertEquals(repo.THREE_D_ROAD, repo.getBuilding(ROAD_BUILDING, style));
        assertEquals(repo.THREE_D_SETTLEMENT, repo.getBuilding(SETTLEMENT_BUILDING, style));
    }

    @Test
    public void getResourceTest() {
        repo = new InGameImageRepository();
        style = TWO_D_STYLE;
        assertEquals(repo.TWO_D_BRICK, repo.getResource(BRICK_RESOURCE, style));
        assertEquals(repo.TWO_D_GRAIN, repo.getResource(GRAIN_RESOURCE, style));
        assertEquals(repo.TWO_D_LUMBER, repo.getResource(LUMBER_RESOURCE, style));
        assertEquals(repo.TWO_D_ORE, repo.getResource(ORE_RESOURCE, style));
        assertEquals(repo.TWO_D_WOOL, repo.getResource(WOOL_RESOURCE, style));

        style = THREE_D_STYLE;
        assertEquals(repo.THREE_D_BRICK, repo.getResource(BRICK_RESOURCE, style));
        assertEquals(repo.THREE_D_GRAIN, repo.getResource(GRAIN_RESOURCE, style));
        assertEquals(repo.THREE_D_LUMBER, repo.getResource(LUMBER_RESOURCE, style));
        assertEquals(repo.THREE_D_ORE, repo.getResource(ORE_RESOURCE, style));
        assertEquals(repo.THREE_D_WOOL, repo.getResource(WOOL_RESOURCE, style));
    }

    @Test
    public void getBackgroundTest() {
        repo = new InGameImageRepository();
        style = TWO_D_STYLE;
        assertEquals(repo.TWO_D_BACKGROUND, repo.getBackground(style));

        style = THREE_D_STYLE;
        assertEquals(repo.THREE_D_BACKGROUND, repo.getBackground(style));
    }
}
