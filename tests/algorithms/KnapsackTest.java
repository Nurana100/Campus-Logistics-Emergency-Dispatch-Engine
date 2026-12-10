package algorithms;

import model.Parcel;
import model.ParcelStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class KnapsackTest {

    private Parcel createParcel(String id, int weight,int volume, int priority) {
        return new Parcel(id, "S1", weight, volume, priority, ParcelStatus.WAITING);
    }
    @Test
    public void testEmptyArray() {
        Parcel[] parcels = {};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(0, result.length);
    }

    @Test
    public void testSingleParcel() {
        Parcel p1 = createParcel("P1", 20, 10, 5);
        Parcel[] parcels = {p1};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(1, result.length);
        assertEquals(p1, result[0]);
    }

    @Test
    public void testWeightLimit() {
        Parcel p1 = createParcel("P1", 60, 10, 8);
        Parcel p2 = createParcel("P2", 50, 10, 5);
        Parcel[] parcels = {p1, p2};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(1, result.length);
        assertEquals(p1, result[0]);
    }

    @Test
    public void testVolumeLimit() {
        Parcel p1 = createParcel("P1", 20, 30, 9);
        Parcel p2 = createParcel("P2", 20, 30, 6);
        Parcel[] parcels = {p1, p2};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(1, result.length);
        assertEquals(p1, result[0]);
    }

    @Test
    public void testOptimalSelection() {
        Parcel p1 = createParcel("P1", 60, 30, 10);
        Parcel p2 = createParcel("P2", 50, 25, 7);
        Parcel p3 = createParcel("P3", 50, 25, 8);
        Parcel[] parcels = {p1, p2, p3};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(2, result.length);
        int totalPriority = 0;
        int totalWeight = 0;
        int totalVolume = 0;

        for (Parcel p : result) {
            totalPriority += p.getPriority();
            totalWeight += p.getWeight();
            totalVolume += p.getVolume();
        }

        assertEquals(15, totalPriority);
        assertTrue(totalWeight <= 100);
        assertTrue(totalVolume <= 50);
        assertNotSame(result[0], result[1]);
    }
    @Test
    public void testOverweightParcel() {
        Parcel p1 = createParcel("P1", 120, 20, 10);
        Parcel[] parcels = {p1};
        Parcel[] result = Knapsack.solve(parcels, 100, 50);
        assertEquals(0, result.length);
    }

    @Test
    public void testZeroCapacity() {
        Parcel p1 = createParcel("P1", 20, 10, 5);
        Parcel[] parcels = {p1};
        Parcel[] result = Knapsack.solve(parcels, 0, 0);
        assertEquals(0, result.length);
    }
}