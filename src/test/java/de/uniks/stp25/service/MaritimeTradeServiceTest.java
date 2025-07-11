package de.uniks.stp25.service;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.HarborDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MaritimeTradeServiceTest {

    MaritimeTradeService service;

    @BeforeEach
    void setUp() {
        service = new MaritimeTradeService();
    }

    @Test
    void testHarborSide1() {
        HarborDto harbor = new HarborDto(0, 0, 0, "brick", 1);

        BuildingDto b1 = new BuildingDto(0, 0, 0, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(1, 0, -1, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("brick"));
    }

    @Test
    void testHarborSide3() {
        HarborDto harbor = new HarborDto(0, 0, 0, "grain", 3);

        BuildingDto b1 = new BuildingDto(0, -1, 1, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(1, 0, -1, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("grain"));
    }

    @Test
    void testHarborSide5() {
        HarborDto harbor = new HarborDto(0, 0, 0, "ore", 5);

        BuildingDto b1 = new BuildingDto(0, -1, 1, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(0, 0, 0, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("ore"));
    }

    @Test
    void testHarborSide7() {
        HarborDto harbor = new HarborDto(0, 0, 0, "lumber", 7);

        BuildingDto b1 = new BuildingDto(-1, 0, 1, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(0, 0, 0, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("lumber"));
    }

    @Test
    void testHarborSide9() {
        HarborDto harbor = new HarborDto(0, 0, 0, "wool", 9);

        BuildingDto b1 = new BuildingDto(-1, 0, 1, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(0, 1, -1, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("wool"));
    }

    @Test
    void testHarborSide11() {
        HarborDto harbor = new HarborDto(0, 0, 0, "any", 11);

        BuildingDto b1 = new BuildingDto(0, 0, 0, "1", 0, "settlement", "g", "p");
        BuildingDto b2 = new BuildingDto(0, 1, -1, "2", 6, "city", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b1, b2));
        assertTrue(result.contains("any"));
    }

    @Test
    void testNoMatchingBuilding() {
        HarborDto harbor = new HarborDto(0, 0, 0, "none", 1);
        BuildingDto b = new BuildingDto(10, 10, 10, "1", 0, "settlement", "g", "p");

        HashSet<String> result = service.getValidHarbors(List.of(harbor), List.of(b));
        assertFalse(result.contains("none"));
        assertTrue(result.isEmpty());
    }

    @Test
    void testEmptyLists() {
        HashSet<String> result = service.getValidHarbors(List.of(), List.of());
        assertTrue(result.isEmpty());
    }
}
