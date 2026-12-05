package system;

import model.LogEntry;
import model.LogType;
import structures.DoublyLinkedList;

public class AuditLog {

    private DoublyLinkedList<LogEntry> entries;

    public AuditLog() {
        entries = new DoublyLinkedList<>();
    }

    public void add(int time, LogType type, String message) {
        entries.addLast(new LogEntry(time, type, message));
    }
    public LogEntry[] findAll() {
        LogEntry[] result = new LogEntry[entries.size()];
        DoublyLinkedList.Node<LogEntry> node = entries.getFirstNode();
        int i = 0;
        while (node != null) {
            result[i] = node.getData();
            i++;
            node = node.getNext();
        }
        return result;
    }

    public int size() {
        return entries.size();
    }
}