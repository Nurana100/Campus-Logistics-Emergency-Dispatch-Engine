package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Incident;
import model.IncidentType;
import org.junit.jupiter.api.Test;

class ReportIncidentCommandTest {

    private Incident make(String id, int urgency, int distance, int createdAt) {
        return new Incident(id, IncidentType.MEDICAL, 101, urgency, distance, 0, createdAt);
    }

    @Test
    void executeAddsTheIncident() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        ReportIncidentCommand cmd = new ReportIncidentCommand(d, make("E001", 2, 5, 0));
        cmd.execute();
        assertEquals(1, d.size());
        assertEquals("E001", d.peekNext().getId());
    }

    @Test
    void undoRemovesOnlyThatIncident() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 4, 3, 0));
        d.report(make("E002", 5, 2, 1));
        ReportIncidentCommand cmd = new ReportIncidentCommand(d, make("E003", 1, 4, 2));
        cmd.execute();
        assertEquals("E003", d.peekNext().getId());
        cmd.undo();
        assertEquals(2, d.size());
        assertEquals("E001", d.dispatchNext().getId());
        assertEquals("E002", d.dispatchNext().getId());
    }

    @Test
    void undoOnAnEmptyDispatcherDoesNotCrash() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        ReportIncidentCommand cmd = new ReportIncidentCommand(d, make("E001", 2, 5, 0));
        cmd.undo();
        assertTrue(d.isEmpty());
    }

    @Test
    void redoPutsTheIncidentBackInOrder() {
        EmergencyDispatcher d = new EmergencyDispatcher();
        d.report(make("E001", 4, 3, 0));
        ReportIncidentCommand cmd = new ReportIncidentCommand(d, make("E003", 1, 4, 2));
        cmd.execute();
        cmd.undo();
        cmd.execute();
        assertEquals(2, d.size());
        assertEquals("E003", d.dispatchNext().getId());
    }

    @Test
    void describeNamesTheIncident() {
        ReportIncidentCommand cmd = new ReportIncidentCommand(new EmergencyDispatcher(), make("E009", 1, 1, 0));
        assertEquals("Report incident E009", cmd.describe());
    }
}
