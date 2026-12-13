package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Class Tests")
public class StudentTest {

    private Student student;

    @BeforeEach
    public void setUp() {
        student = new Student("STU001", "Alice", "alice@school.edu");
    }

    @ParameterizedTest(name = "GPA {0} is accepted")
    @ValueSource(doubles = {0.0, 2.0, 3.5, 4.0})
    @DisplayName("Should accept valid GPA values")
    public void testValidGpaValues(double gpa) {
        student.setGpa(gpa);
        assertEquals(gpa, student.getGpa());
    }

    @ParameterizedTest(name = "GPA {0} is rejected")
    @ValueSource(doubles = {-0.1, -1.0, 4.01, 5.0})
    @DisplayName("Should reject GPA values outside 0.0-4.0")
    public void testInvalidGpaValues(double gpa) {
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(gpa));
        assertEquals(0.0, student.getGpa(), "GPA should be unchanged after rejected update");
    }
}
