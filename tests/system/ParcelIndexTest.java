package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Parcel;
import model.ParcelStatus;
import org.junit.jupiter.api.Test;

class ParcelIndexTest {

    private Parcel parcel(String id) {
        return new Parcel(id, "S001", 10, 5, 7, ParcelStatus.WAITING);
    }

    @Test
    void addAndFindById() {
        ParcelIndex index = new ParcelIndex();
        index.add(parcel("P001"));
        assertEquals("P001", index.findById("P001").getId());
        assertEquals(1, index.size());
    }

    @Test
    void addRejectsDuplicateAndNull() {
        ParcelIndex index = new ParcelIndex();
        assertTrue(index.add(parcel("P001")));
        assertFalse(index.add(parcel("P001")));
        assertFalse(index.add(null));
        assertEquals(1, index.size());
    }

    @Test
    void removeReturnsTheParcel() {
        ParcelIndex index = new ParcelIndex();
        index.add(parcel("P001"));
        assertEquals("P001", index.remove("P001").getId());
        assertNull(index.findById("P001"));
        assertNull(index.findById(null));
    }

    @Test
    void findAllIsSortedById() {
        ParcelIndex index = new ParcelIndex();
        index.add(parcel("P002"));
        index.add(parcel("P003"));
        index.add(parcel("P001"));
        Parcel[] all = index.findAll();
        assertEquals("P001", all[0].getId());
        assertEquals("P002", all[1].getId());
        assertEquals("P003", all[2].getId());
    }
}