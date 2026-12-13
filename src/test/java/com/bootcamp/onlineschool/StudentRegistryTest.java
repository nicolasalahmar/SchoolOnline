package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentRegistry Tests")
public class StudentRegistryTest {

    private StudentRegistry registry;

    @BeforeEach
    public void setUp() {
        registry = new StudentRegistry();
        registry.addStudent(new Student("STU001", "Charlie Brown", "charlie@school.edu", 3.2));
        registry.addStudent(new Student("STU002", "Alice Johnson", "alice@school.edu", 3.9));
        registry.addStudent(new Student("STU003", "Bob Smith", "bob@school.edu", 3.5));
    }

    @Nested
    @DisplayName("Search Tests")
    class SearchTests {

        @Test
        @DisplayName("Should find student by ID")
        public void testFindById() {
            assertEquals("Alice Johnson", registry.findStudentById("STU002").getName());
        }

        @Test
        @DisplayName("Should find students by name, case-insensitive")
        public void testFindByNameCaseInsensitive() {
            List<Student> results = registry.findStudentsByName("BOB");
            assertEquals(1, results.size());
            assertEquals("STU003", results.get(0).getStudentId());
        }

        @Test
        @DisplayName("Should return empty list when no name matches")
        public void testFindByNameNoMatch() {
            assertTrue(registry.findStudentsByName("Zed").isEmpty());
        }

        @Test
        @DisplayName("Should filter students by GPA threshold (inclusive)")
        public void testHighGpaInclusive() {
            List<Student> results = registry.getStudentsWithHighGpa(3.5);
            assertEquals(2, results.size());
            assertTrue(results.stream().allMatch(s -> s.getGpa() >= 3.5));
        }
    }

    @Nested
    @DisplayName("Sorting Tests")
    class SortingTests {

        @Test
        @DisplayName("Should sort by name alphabetically")
        public void testSortByName() {
            List<String> names = registry.getAllStudentsSortedByName().stream().map(Student::getName).toList();
            assertEquals(List.of("Alice Johnson", "Bob Smith", "Charlie Brown"), names);
        }

        @Test
        @DisplayName("Should sort by GPA descending")
        public void testSortByGpa() {
            List<Double> gpas = registry.getAllStudentsSortedByGpa().stream().map(Student::getGpa).toList();
            assertEquals(List.of(3.9, 3.5, 3.2), gpas);
        }

        @Test
        @DisplayName("Sorting should not modify registry contents")
        public void testSortingIsNonDestructive() {
            registry.getAllStudentsSortedByName();
            assertEquals(3, registry.getStudentCount());
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should count students")
        public void testStudentCount() {
            assertEquals(3, registry.getStudentCount());
        }

        @Test
        @DisplayName("Should compute average GPA")
        public void testAverageGpa() {
            assertEquals((3.2 + 3.9 + 3.5) / 3, registry.getAverageGpa(), 0.0001);
        }

        @Test
        @DisplayName("Should return 0.0 average after clear")
        public void testAverageGpaAfterClear() {
            registry.clear();
            assertAll(
                () -> assertEquals(0, registry.getStudentCount()),
                () -> assertEquals(0.0, registry.getAverageGpa())
            );
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should reject null student")
        public void testAddNull() {
            assertThrows(IllegalArgumentException.class, () -> registry.addStudent(null));
        }

        @Test
        @DisplayName("Should reject student with invalid email")
        public void testAddInvalidEmail() {
            Student bad = new Student("STU009", "Bad", "no-at-sign");
            assertThrows(IllegalArgumentException.class, () -> registry.addStudent(bad));
            assertEquals(3, registry.getStudentCount());
        }

        @Test
        @DisplayName("Should return false when removing unknown ID")
        public void testRemoveUnknown() {
            assertFalse(registry.removeStudent("NOPE"));
            assertEquals(3, registry.getStudentCount());
        }

        @ParameterizedTest(name = "email \"{0}\" is rejected")
        @NullAndEmptySource
        @ValueSource(strings = {"plain", "no-dot@school", "no-at.school.edu", "   "})
        @DisplayName("Should reject every malformed email")
        public void testRejectsMalformedEmails(String email) {
            Student bad = new Student("STU010", "Bad", email);
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> registry.addStudent(bad));
            assertEquals("Invalid email format", ex.getMessage());
        }

        @Test
        @DisplayName("Should handle invalid inputs without corrupting state")
        public void testInvalidInputHandling() {
            Student valid = registry.findStudentById("STU001");
            assertAll(
                () -> assertEquals("Student cannot be null",
                        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(null)).getMessage()),
                () -> assertThrows(IllegalArgumentException.class, () -> valid.setGpa(-0.5)),
                () -> assertThrows(IllegalArgumentException.class, () -> valid.setGpa(4.5)),
                () -> assertFalse(registry.removeStudent(null)),
                () -> assertNull(registry.findStudentById(null)),
                () -> assertTrue(registry.getStudentsWithHighGpa(5.0).isEmpty()),
                () -> assertDoesNotThrow(() -> new StudentRegistry().getAverageGpa())
            );
            // nothing above should have changed the registry
            assertAll(
                () -> assertEquals(3, registry.getStudentCount()),
                () -> assertEquals(3.2, valid.getGpa())
            );
        }
    }
}
