package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Student;
import org.junit.jupiter.api.Test;

class StudentIndexTest {

    @Test
    void addAndFindById() {
        StudentIndex index = new StudentIndex();
        index.add(new Student("S001", "Aysel Mammadova", 201));
        assertEquals("Aysel Mammadova", index.findById("S001").getName());
        assertEquals(1, index.size());
    }

    @Test
    void addRejectsDuplicateAndNull() {
        StudentIndex index = new StudentIndex();
        assertTrue(index.add(new Student("S001", "Aysel Mammadova", 201)));
        assertFalse(index.add(new Student("S001", "Someone Else", 202)));
        assertFalse(index.add(null));
        assertEquals("Aysel Mammadova", index.findById("S001").getName());
        assertEquals(1, index.size());
    }

    @Test
    void removeReturnsTheStudent() {
        StudentIndex index = new StudentIndex();
        index.add(new Student("S001", "Aysel Mammadova", 201));
        assertEquals("S001", index.remove("S001").getId());
        assertNull(index.findById("S001"));
        assertEquals(0, index.size());
    }

    @Test
    void missingOrNullIdReturnsNull() {
        StudentIndex index = new StudentIndex();
        index.add(new Student("S001", "Aysel Mammadova", 201));
        assertNull(index.findById("S999"));
        assertNull(index.findById(null));
        assertNull(index.remove("S999"));
    }

    @Test
    void findAllIsSortedById() {
        StudentIndex index = new StudentIndex();
        index.add(new Student("S003", "Leyla Huseynova", 202));
        index.add(new Student("S001", "Aysel Mammadova", 201));
        index.add(new Student("S002", "Murad Aliyev", 201));
        Student[] all = index.findAll();
        assertEquals(3, all.length);
        assertEquals("S001", all[0].getId());
        assertEquals("S002", all[1].getId());
        assertEquals("S003", all[2].getId());
    }
}