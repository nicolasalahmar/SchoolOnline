package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for Student class
 * Demonstrates:
 * - Test setup with @BeforeEach
 * - Assertions (assertEquals, assertTrue, assertThrows, etc.)
 * - Test naming conventions
 * - Test organization
 */
@DisplayName("Student Class Tests")
public class StudentTest {
    
    private Student student;
    
    @BeforeEach
    public void setUp() {
        student = new Student("STU001", "John Doe", "john@school.edu", 20);
    }
    
    @Test
    @DisplayName("Should create student with valid data")
    public void testStudentCreation() {
        assertNotNull(student);
        assertEquals("STU001", student.getStudentId());
        assertEquals("John Doe", student.getName());
        assertEquals("john@school.edu", student.getEmail());
        assertEquals(0.0, student.getGpa());
    }
    
    @Test
    @DisplayName("Should validate email format")
    public void testEmailValidation() {
        assertTrue(student.isValidEmail());
        
        Student invalidStudent = new Student("STU002", "Jane Doe", "invalid-email", 20);
        assertFalse(invalidStudent.isValidEmail());
    }
    
    @Test
    @DisplayName("Should accept only @school.edu emails")
    public void testEmailDomainValidation() {
        for (String email : new String[]{"student@school.edu", "john.doe@school.edu"}) {
            student.setEmail(email);
            assertTrue(student.isValidEmail(), email);
        }
        for (String email : new String[]{"student@gmail.com", "student@school.com", "invalid", "@school.edu", null}) {
            student.setEmail(email);
            assertFalse(student.isValidEmail(), String.valueOf(email));
        }
    }

    @Test
    @DisplayName("Should set and get GPA correctly")
    public void testGpaSetterGetter() {
        student.setGpa(3.5);
        assertEquals(3.5, student.getGpa());
        
        student.setGpa(4.0);
        assertEquals(4.0, student.getGpa());
        
        student.setGpa(0.0);
        assertEquals(0.0, student.getGpa());
    }
    
    @Test
    @DisplayName("Should throw exception for invalid GPA")
    public void testInvalidGpa() {
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(4.5));
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(-1.0));
    }
    
    @Test
    @DisplayName("Should accept valid ages")
    public void testValidAge() {
        for (int age : new int[]{16, 50, 100}) {
            assertEquals(age, new Student("STU010", "Kid", "kid@school.edu", age).getAge());
        }
    }

    @Test
    @DisplayName("Should reject invalid ages in constructor and setter")
    public void testInvalidAge() {
        for (int age : new int[]{15, 101, -5}) {
            assertThrows(IllegalArgumentException.class, () -> new Student("STU010", "Kid", "kid@school.edu", age));
            assertThrows(IllegalArgumentException.class, () -> student.setAge(age));
            assertEquals(20, student.getAge());
        }
    }

    @Test
    @DisplayName("Should update age through setter")
    public void testAgeSetter() {
        student.setAge(30);
        assertEquals(30, student.getAge());
    }

    @Test
    @DisplayName("Should enroll in courses and sum credits")
    public void testEnrollAndTotalCredits() {
        assertEquals(0, student.getTotalCredits());

        assertTrue(student.enrollInCourse(new Course("CS101", "Intro", 3)));
        assertTrue(student.enrollInCourse(new Course("MA201", "Calculus", 4)));

        assertEquals(2, student.getEnrolledCourses().size());
        assertEquals(7, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should prevent duplicate enrollment and null courses")
    public void testDuplicateAndNullEnrollment() {
        student.enrollInCourse(new Course("CS101", "Intro", 3));

        assertFalse(student.enrollInCourse(new Course("CS101", "Intro again", 5)));
        assertEquals(1, student.getEnrolledCourses().size());
        assertEquals(3, student.getTotalCredits());
        assertThrows(IllegalArgumentException.class, () -> student.enrollInCourse(null));
    }

    @Test
    @DisplayName("Should drop courses by ID")
    public void testDropCourse() {
        student.enrollInCourse(new Course("CS101", "Intro", 3));
        student.enrollInCourse(new Course("MA201", "Calculus", 4));

        assertTrue(student.dropCourse("CS101"));
        assertEquals(4, student.getTotalCredits());
        assertFalse(student.dropCourse("CS101"));
        assertFalse(student.dropCourse("XX999"));
        assertEquals(1, student.getEnrolledCourses().size());
    }

    @Test
    @DisplayName("Should not allow modifying enrolled courses from outside")
    public void testEnrolledCoursesReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> student.getEnrolledCourses().add(new Course("CS101", "Intro", 3)));
    }

    @Test
    @DisplayName("Should calculate perfect GPA")
    public void testPerfectGpa() {
        Map<Course, String> grades = Map.of(
                new Course("CS101", "Intro", 3), "A",
                new Course("MA201", "Calculus", 4), "a");

        assertEquals(4.0, student.calculateGpa(grades), 0.001);
        assertEquals(4.0, student.getGpa(), 0.001);
    }

    @Test
    @DisplayName("Should weight mixed grades by credits")
    public void testWeightedMixedGpa() {
        Map<Course, String> grades = Map.of(
                new Course("CS101", "Intro", 4), "A",     // 16 points
                new Course("MA201", "Calculus", 3), "C",  //  6 points
                new Course("PE100", "Gym", 1), "F");      //  0 points

        // 22 points / 8 credits = 2.75 (unweighted average would be 2.0)
        assertEquals(2.75, student.calculateGpa(grades), 0.001);
        assertEquals(2.75, student.getGpa(), 0.001);
    }

    @Test
    @DisplayName("Should reject invalid grades and leave GPA unchanged")
    public void testInvalidGrade() {
        student.setGpa(3.0);
        for (String bad : new String[]{"E", "A+", "", null}) {
            Map<Course, String> grades = new HashMap<>();
            grades.put(new Course("CS101", "Intro", 3), "A");
            grades.put(new Course("MA201", "Calculus", 4), bad);

            assertThrows(IllegalArgumentException.class, () -> student.calculateGpa(grades), String.valueOf(bad));
            assertEquals(3.0, student.getGpa(), 0.001);
        }
        assertThrows(IllegalArgumentException.class, () -> student.calculateGpa(null));
    }

    @Test
    @DisplayName("Should return 0.0 for empty grade map")
    public void testEmptyGrades() {
        student.setGpa(3.0);
        assertEquals(0.0, student.calculateGpa(Map.of()), 0.001);
        assertEquals(0.0, student.getGpa(), 0.001);
    }

    @Test
    @DisplayName("Should update student information")
    public void testUpdateStudentInfo() {
        student.setName("Jane Doe");
        student.setEmail("jane@school.edu");
        
        assertEquals("Jane Doe", student.getName());
        assertEquals("jane@school.edu", student.getEmail());
    }
    
    @Test
    @DisplayName("Should generate correct toString representation")
    public void testToString() {
        student.setGpa(3.8);
        String result = student.toString();
        
        assertTrue(result.contains("STU001"));
        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("john@school.edu"));
        assertTrue(result.contains("3.80"));
        assertTrue(result.contains("age=20"));
    }
    
    @Test
    @DisplayName("Should compare students by ID")
    public void testEqualsAndHashCode() {
        Student student2 = new Student("STU001", "Different Name", "different@school.edu", 20);
        Student student3 = new Student("STU002", "John Doe", "john@school.edu", 20);
        
        assertEquals(student, student2);
        assertNotEquals(student, student3);
        assertEquals(student.hashCode(), student2.hashCode());
    }
}
