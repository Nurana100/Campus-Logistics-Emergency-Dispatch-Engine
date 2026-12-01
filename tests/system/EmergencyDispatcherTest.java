package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Incident;
import model.IncidentType;
import org.junit.jupiter.api.Test;

class EmergencyDispatcherTest {

    private Incident make(String id, int urgency, int distance, int createdAt) {
        return new Incident(id, IncidentType.MEDICAL, 101, urgency, distance, 0, createdAt);
    }

    @Test
    void priorityUsesTheFormula() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        assertEquals(30, d.priorityOf(make("E001", 1, 20, 0)));
        assertEquals(52, d.priorityOf(make("E002", 5, 2, 0)));
    }

    @Test
    void reportStoresThePriorityInTheIncident() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        Incident e = make("E001", 2, 7, 0);
        d.report(e);
        assertEquals(27, e.getPriority());
    }

    @Test
    void dispatchOnEmptyReturnsNull() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        assertTrue(d.isEmpty());
        assertNull(d.dispatchNext());
        assertNull(d.peekNext());
    }

    @Test
    void mostUrgentIsServedFirst() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 5, 1, 0));
        d.report(make("E002", 1, 20, 1));
        d.report(make("E003", 3, 5, 2));
        assertEquals("E002", d.dispatchNext().getId());
        assertEquals("E003", d.dispatchNext().getId());
        assertEquals("E001", d.dispatchNext().getId());
        assertTrue(d.isEmpty());
    }

    @Test
    void newCriticalIncidentJumpsAheadOfWaitingOnes() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 4, 3, 0));
        d.report(make("E002", 5, 2, 1));
        d.report(make("E003", 1, 4, 2));
        assertEquals("E003", d.dispatchNext().getId());
        assertEquals(2, d.size());
    }

    @Test
    void closerIncidentWinsWhenUrgencyIsTheSame() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 2, 15, 0));
        d.report(make("E002", 2, 4, 1));
        assertEquals("E002", d.dispatchNext().getId());
    }

    @Test
    void equalPriorityGoesToTheOlderIncident() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 2, 10, 5));
        d.report(make("E002", 3, 0, 2));
        assertEquals("E002", d.dispatchNext().getId());
        assertEquals("E001", d.dispatchNext().getId());
    }

    @Test
    void peekDoesNotRemove() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 2, 3, 0));
        assertEquals("E001", d.peekNext().getId());
        assertEquals(1, d.size());
    }
}
