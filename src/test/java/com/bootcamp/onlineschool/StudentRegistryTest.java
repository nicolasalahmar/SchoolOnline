package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.comparator.StudentNameComparator;
import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for StudentRegistry class
 * Demonstrates:
 * - Testing collections
 * - Testing search and filter operations
 * - Testing sorting
 * - Testing edge cases
 */
@DisplayName("StudentRegistry Class Tests")
public class StudentRegistryTest {
    
    private StudentRegistry registry;
    private Student student1;
    private Student student2;
    private Student student3;
    
    @BeforeEach
    public void setUp() {
        registry = new StudentRegistry();
        student1 = new Student("STU001", "Alice Johnson", "alice@school.edu", 20, 3.8);
        student2 = new Student("STU002", "Bob Smith", "bob@school.edu", 20, 3.5);
        student3 = new Student("STU003", "Charlie Brown", "charlie@school.edu", 20, 3.9);
    }
    
    @Test
    @DisplayName("Should add students to registry")
    public void testAddStudent() {
        registry.addStudent(student1);
        assertEquals(1, registry.getStudentCount());
        
        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());
    }
    
    @Test
    @DisplayName("Should throw exception when adding null student")
    public void testAddNullStudent() {
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(null));
    }
    
    @Test
    @DisplayName("Should throw exception when adding student with invalid email")
    public void testAddStudentWithInvalidEmail() {
        Student invalidStudent = new Student("STU004", "Invalid", "invalid-email", 20);
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(invalidStudent));
    }
    
    @Test
    @DisplayName("Should find student by ID")
    public void testFindStudentById() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        
        Student found = registry.findStudentById("STU001");
        assertNotNull(found);
        assertEquals("Alice Johnson", found.getName());
        
        Student notFound = registry.findStudentById("STU999");
        assertNull(notFound);
    }
    
    @Test
    @DisplayName("Should find student by email, ignoring case")
    public void testFindStudentByEmail() {
        registry.addStudent(student1);
        registry.addStudent(student2);

        assertSame(student1, registry.findStudentByEmail("alice@school.edu"));
        assertSame(student2, registry.findStudentByEmail("BOB@School.EDU"));
        assertNull(registry.findStudentByEmail("nobody@school.edu"));
        assertNull(registry.findStudentByEmail(null));
        assertNull(registry.findStudentByEmail(""));
        assertNull(registry.findStudentByEmail("   "));
    }

    @Test
    @DisplayName("Should find students by name")
    public void testFindStudentsByName() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
        
        List<Student> results = registry.findStudentsByName("Charlie");
        assertEquals(1, results.size());
        assertEquals("Charlie Brown", results.get(0).getName());
        
        List<Student> allResults = registry.findStudentsByName("a");
        assertEquals(2, allResults.size()); // Alice and Charlie
    }
    
    @Test
    @DisplayName("Should remove student from registry")
    public void testRemoveStudent() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());
        
        boolean removed = registry.removeStudent("STU001");
        assertTrue(removed);
        assertEquals(1, registry.getStudentCount());
        
        boolean notRemoved = registry.removeStudent("STU999");
        assertFalse(notRemoved);
    }
    
    @Test
    @DisplayName("Should sort students by name")
    public void testSortByName() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
        
        List<Student> sorted = registry.getAllStudentsSortedByName();
        assertEquals(3, sorted.size());
        assertEquals("Alice Johnson", sorted.get(0).getName());
        assertEquals("Bob Smith", sorted.get(1).getName());
        assertEquals("Charlie Brown", sorted.get(2).getName());
    }
    
    @Test
    @DisplayName("Should sort students by GPA descending")
    public void testSortByGpa() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
        
        List<Student> sorted = registry.getAllStudentsSortedByGpa();
        assertEquals(3, sorted.size());
        assertEquals(3.9, sorted.get(0).getGpa());
        assertEquals(3.8, sorted.get(1).getGpa());
        assertEquals(3.5, sorted.get(2).getGpa());
    }
    
    @Test
    @DisplayName("Should sort students with a custom comparator")
    public void testGetAllStudentsSorted() {
        registry.addStudent(student2); // Bob 3.5
        registry.addStudent(student3); // Charlie 3.9
        registry.addStudent(student1); // Alice 3.8

        assertEquals(List.of(student1, student2, student3), registry.getAllStudentsSorted(new StudentNameComparator()));
        assertEquals(List.of(student3, student1, student2), registry.getAllStudentsSorted(new StudentGpaNameComparator()));
    }

    @Test
    @DisplayName("Should handle custom sorting edge cases")
    public void testGetAllStudentsSortedEdgeCases() {
        assertTrue(registry.getAllStudentsSorted(new StudentNameComparator()).isEmpty());
        registry.addStudent(student1);
        assertEquals(List.of(student1), registry.getAllStudentsSorted(new StudentNameComparator()));
        assertThrows(IllegalArgumentException.class, () -> registry.getAllStudentsSorted(null));
    }

    @Test
    @DisplayName("Should filter students by GPA threshold")
    public void testGetStudentsWithHighGpa() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
        
        List<Student> highGpa = registry.getStudentsWithHighGpa(3.7);
        assertEquals(2, highGpa.size());
        
        List<Student> veryHighGpa = registry.getStudentsWithHighGpa(3.9);
        assertEquals(1, veryHighGpa.size());
    }
    
    @Test
    @DisplayName("Should find students by GPA range with inclusive bounds")
    public void testFindStudentsByGpaRange() {
        registry.addStudent(student1); // 3.8
        registry.addStudent(student2); // 3.5
        registry.addStudent(student3); // 3.9

        List<Student> inclusive = registry.findStudentsByGpaRange(3.5, 3.8);
        assertEquals(2, inclusive.size());
        assertTrue(inclusive.containsAll(List.of(student1, student2)));

        assertEquals(3, registry.findStudentsByGpaRange(0.0, 4.0).size());
        assertEquals(1, registry.findStudentsByGpaRange(3.9, 3.9).size());
        assertTrue(registry.findStudentsByGpaRange(1.0, 2.0).isEmpty());
    }

    @Test
    @DisplayName("Should handle GPA range edge cases")
    public void testFindStudentsByGpaRangeEdgeCases() {
        assertTrue(registry.findStudentsByGpaRange(0.0, 4.0).isEmpty()); // empty registry
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByGpaRange(3.0, 2.0));
    }

    @Test
    @DisplayName("Should find students by email domain, ignoring case")
    public void testFindStudentsByEmailDomain() {
        registry.addStudent(student1);
        registry.addStudent(student2);

        assertEquals(2, registry.findStudentsByEmailDomain("school.edu").size());
        assertEquals(2, registry.findStudentsByEmailDomain("@SCHOOL.edu").size());
        assertTrue(registry.findStudentsByEmailDomain("gmail.com").isEmpty());
        assertTrue(registry.findStudentsByEmailDomain("edu").isEmpty());        // exact, not suffix
        assertTrue(registry.findStudentsByEmailDomain("myschool.edu").isEmpty());
    }

    @Test
    @DisplayName("Should handle email domain edge cases")
    public void testFindStudentsByEmailDomainEdgeCases() {
        assertTrue(registry.findStudentsByEmailDomain("school.edu").isEmpty()); // empty registry
        registry.addStudent(student1);
        assertTrue(registry.findStudentsByEmailDomain(null).isEmpty());
        assertTrue(registry.findStudentsByEmailDomain("  ").isEmpty());
    }

    @Test
    @DisplayName("Should calculate average GPA")
    public void testGetAverageGpa() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
        
        double average = registry.getAverageGpa();
        assertEquals((3.8 + 3.5 + 3.9) / 3, average, 0.01);
    }
    
    @Test
    @DisplayName("Should return 0 average GPA for empty registry")
    public void testGetAverageGpaEmpty() {
        assertEquals(0.0, registry.getAverageGpa());
    }
    
    private void addStudentsWithGpas(double... gpas) {
        for (int i = 0; i < gpas.length; i++) {
            registry.addStudent(new Student("S" + i, "Student " + i, "s" + i + "@school.edu", 20, gpas[i]));
        }
    }

    private static List<Double> gpasOf(List<Student> list) {
        return list.stream().map(Student::getGpa).toList();
    }

    @Test
    @DisplayName("Should count students per GPA band, including band boundaries")
    public void testGpaDistribution() {
        addStudentsWithGpas(4.0, 3.7, 3.69, 2.7, 2.69, 1.7, 1.69, 1.0, 0.99, 0.0);

        assertEquals(Map.of("A", 2, "B", 2, "C", 2, "D", 2, "F", 2), registry.getGpaDistribution());
        assertEquals(List.of("A", "B", "C", "D", "F"), List.copyOf(registry.getGpaDistribution().keySet()));
    }

    @Test
    @DisplayName("Should report zero counts for empty bands and empty registry")
    public void testGpaDistributionSkewedAndEmpty() {
        assertEquals(Map.of("A", 0, "B", 0, "C", 0, "D", 0, "F", 0), registry.getGpaDistribution());

        addStudentsWithGpas(3.9, 3.8, 0.5);
        assertEquals(Map.of("A", 2, "B", 0, "C", 0, "D", 0, "F", 1), registry.getGpaDistribution());
    }

    @Test
    @DisplayName("Should return top N students by GPA")
    public void testGetTopStudents() {
        addStudentsWithGpas(2.0, 3.5, 4.0, 3.0);

        assertEquals(List.of(4.0, 3.5), gpasOf(registry.getTopStudents(2)));
        assertEquals(List.of(4.0, 3.5, 3.0, 2.0), gpasOf(registry.getTopStudents(10)));
        assertTrue(registry.getTopStudents(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> registry.getTopStudents(-1));
    }

    @Test
    @DisplayName("Should break top N ties by name")
    public void testGetTopStudentsTies() {
        registry.addStudent(student2);                                                     // Bob 3.5
        registry.addStudent(new Student("STU005", "Aaron", "aaron@school.edu", 20, 3.5));
        registry.addStudent(student3);                                                     // Charlie 3.9

        List<Student> top = registry.getTopStudents(2);
        assertEquals(List.of("Charlie Brown", "Aaron"), top.stream().map(Student::getName).toList());
    }

    @Test
    @DisplayName("Should return students at or above a GPA percentile")
    public void testGetStudentsByGpaPercentile() {
        addStudentsWithGpas(1.0, 2.0, 3.0, 4.0); // percentiles 0, 25, 50, 75

        assertEquals(List.of(4.0, 3.0, 2.0, 1.0), gpasOf(registry.getStudentsByGpaPercentile(0)));
        assertEquals(List.of(4.0, 3.0), gpasOf(registry.getStudentsByGpaPercentile(50)));
        assertEquals(List.of(4.0), gpasOf(registry.getStudentsByGpaPercentile(75)));
        assertTrue(registry.getStudentsByGpaPercentile(100).isEmpty());
    }

    @Test
    @DisplayName("Should handle percentile edge cases")
    public void testGetStudentsByGpaPercentileEdgeCases() {
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty()); // empty registry
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(-1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(101));

        addStudentsWithGpas(3.0);                                     // single student
        assertEquals(1, registry.getStudentsByGpaPercentile(0).size());
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());

        registry.clear();
        addStudentsWithGpas(3.0, 3.0, 2.0, 2.0);                      // ties share a percentile
        assertEquals(List.of(3.0, 3.0), gpasOf(registry.getStudentsByGpaPercentile(50)));
    }

    @Test
    @DisplayName("Should clear all students")
    public void testClear() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());
        
        registry.clear();
        assertEquals(0, registry.getStudentCount());
    }
}
