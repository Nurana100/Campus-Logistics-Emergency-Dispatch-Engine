package system;

import static org.junit.jupiter.api.Assertions.*;

import model.LogEntry;
import model.LogType;
import org.junit.jupiter.api.Test;

class AuditLogTest {

    @Test
    void newLogIsEmpty() {
        AuditLog log = new AuditLog();
        assertEquals(0, log.size());
        assertEquals(0, log.findAll().length);
    }

    @Test
    void addStoresTimeTypeAndMessage() {
        AuditLog log = new AuditLog();
        log.add(5, LogType.DISPATCH, "V06 sent to E001");
        LogEntry entry = log.findAll()[0];
        assertEquals(5, entry.getTime());
        assertEquals(LogType.DISPATCH, entry.getType());
        assertEquals("V06 sent to E001", entry.getMessage());
        assertEquals(1, log.size());
    }

    @Test
    void entriesStayInChronologicalOrder() {
        AuditLog log = new AuditLog();
        log.add(0, LogType.INFO, "System started");
        log.add(5, LogType.DISPATCH, "V06 sent to E001");
        log.add(10, LogType.ROUTE, "Road 101-106 blocked");
        LogEntry[] all = log.findAll();
        assertEquals(0, all[0].getTime());
        assertEquals(5, all[1].getTime());
        assertEquals(10, all[2].getTime());
    }

    @Test
    void entriesAtSameTimeKeepTheirOrder() {
        AuditLog log = new AuditLog();
        log.add(5, LogType.DISPATCH, "first");
        log.add(5, LogType.ROUTE, "second");
        LogEntry[] all = log.findAll();
        assertEquals("first", all[0].getMessage());
        assertEquals("second", all[1].getMessage());
    }

    @Test
    void undoAddsEntryInsteadOfDeleting() {
        AuditLog log = new AuditLog();
        log.add(5, LogType.DISPATCH, "V06 sent to E001");
        log.add(10, LogType.UNDO, "Undid dispatch of V06");
        LogEntry[] all = log.findAll();
        assertEquals(2, all.length);
        assertEquals(LogType.DISPATCH, all[0].getType());
        assertEquals(LogType.UNDO, all[1].getType());
    }

    @Test
    void changingReturnedArrayDoesNotChangeLog() {
        AuditLog log = new AuditLog();
        log.add(5, LogType.ERROR, "No free ambulance");
        LogEntry[] copy = log.findAll();
        copy[0] = null;
        assertNotNull(log.findAll()[0]);
        assertEquals("No free ambulance", log.findAll()[0].getMessage());
    }
}