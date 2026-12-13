package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Course Class Tests")
public class CourseTest {

    @Test
    @DisplayName("Should create course and update fields")
    public void testCreationAndSetters() {
        Course course = new Course("CS101", "Intro to CS", 3);
        assertEquals("CS101", course.getCourseId());
        assertEquals("Intro to CS", course.getName());
        assertEquals(3, course.getCredits());

        course.setName("Programming 1");
        course.setCredits(4);
        assertEquals("Programming 1", course.getName());
        assertEquals(4, course.getCredits());
    }

    @Test
    @DisplayName("Should reject non-positive credits")
    public void testInvalidCredits() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Intro", 0));
        Course course = new Course("CS101", "Intro", 3);
        assertThrows(IllegalArgumentException.class, () -> course.setCredits(-1));
        assertEquals(3, course.getCredits());
    }

    @Test
    @DisplayName("Should compare courses by ID")
    public void testEqualsAndHashCode() {
        Course a = new Course("CS101", "Intro", 3);
        Course sameId = new Course("CS101", "Other name", 5);
        Course other = new Course("CS102", "Intro", 3);

        assertEquals(a, sameId);
        assertEquals(a.hashCode(), sameId.hashCode());
        assertNotEquals(a, other);
    }

    @Test
    @DisplayName("Should include all fields in toString")
    public void testToString() {
        String result = new Course("CS101", "Intro to CS", 3).toString();
        assertTrue(result.contains("CS101"));
        assertTrue(result.contains("Intro to CS"));
        assertTrue(result.contains("credits=3"));
    }
}
