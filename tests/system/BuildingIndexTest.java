package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Building;
import org.junit.jupiter.api.Test;

class BuildingIndexTest {

    private BuildingIndex makeIndex() {
        BuildingIndex index = new BuildingIndex();
        index.add(new Building(301, "Logistics Depot", "Services", 60, 120));
        index.add(new Building(101, "Building A", "Academic", 200, 200));
        index.add(new Building(202, "Dorm B", "Dorms", 360, 90));
        index.add(new Building(106, "Library (L)", "Academic", 240, 120));
        index.add(new Building(201, "Dorm A", "Dorms", 300, 60));
        return index;
    }

    @Test
    void addAndFindById() {
        BuildingIndex index = makeIndex();
        assertEquals("Dorm A", index.findById(201).getName());
        assertNull(index.findById(999));
        assertEquals(5, index.size());
    }

    @Test
    void addRejectsDuplicateAndNull() {
        BuildingIndex index = makeIndex();
        assertFalse(index.add(new Building(201, "Copy", "Dorms", 0, 0)));
        assertFalse(index.add(null));
        assertEquals(5, index.size());
    }

    @Test
    void findInRangeReturnsOnlyDorms() {
        BuildingIndex index = makeIndex();
        Building[] dorms = index.findInRange(200, 299);
        assertEquals(2, dorms.length);
        assertEquals(201, dorms[0].getId());
        assertEquals(202, dorms[1].getId());
    }

    @Test
    void findInRangeWithNoMatchesIsEmpty() {
        BuildingIndex index = makeIndex();
        assertEquals(0, index.findInRange(400, 499).length);
    }

    @Test
    void findAllIsSortedById() {
        BuildingIndex index = makeIndex();
        Building[] all = index.findAll();
        assertEquals(5, all.length);
        assertEquals(101, all[0].getId());
        assertEquals(106, all[1].getId());
        assertEquals(201, all[2].getId());
        assertEquals(202, all[3].getId());
        assertEquals(301, all[4].getId());
    }
}