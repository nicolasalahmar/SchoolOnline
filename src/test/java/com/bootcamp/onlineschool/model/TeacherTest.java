package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Teacher Class Tests")
public class TeacherTest {

    private Teacher teacher;

    @BeforeEach
    public void setUp() {
        teacher = new Teacher("TCH001", "Ada Lovelace", "ada@school.edu", "Computer Science");
    }

    @Test
    @DisplayName("Should create teacher with inherited and own fields")
    public void testCreation() {
        assertEquals("TCH001", teacher.getId());
        assertEquals("Ada Lovelace", teacher.getName());
        assertEquals("ada@school.edu", teacher.getEmail());
        assertEquals("Computer Science", teacher.getDepartment());
        assertEquals("Teacher", teacher.getRole());
        assertTrue(teacher.isValidEmail());
        assertTrue(teacher.getCoursesTaught().isEmpty());
    }

    @Test
    @DisplayName("Should assign courses and prevent duplicates")
    public void testAssignCourse() {
        assertTrue(teacher.assignCourse(new Course("CS101", "Intro", 3)));
        assertTrue(teacher.assignCourse(new Course("CS201", "Data Structures", 4)));
        assertFalse(teacher.assignCourse(new Course("CS101", "Intro again", 3)));

        assertEquals(2, teacher.getCoursesTaught().size());
        assertThrows(IllegalArgumentException.class, () -> teacher.assignCourse(null));
    }

    @Test
    @DisplayName("Should remove courses by ID")
    public void testRemoveCourse() {
        teacher.assignCourse(new Course("CS101", "Intro", 3));

        assertTrue(teacher.removeCourse("CS101"));
        assertFalse(teacher.removeCourse("CS101"));
        assertTrue(teacher.getCoursesTaught().isEmpty());
    }

    @Test
    @DisplayName("Should not allow modifying courses taught from outside")
    public void testCoursesTaughtReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> teacher.getCoursesTaught().add(new Course("CS101", "Intro", 3)));
    }

    @Test
    @DisplayName("Should include department in toString")
    public void testToString() {
        String result = teacher.toString();
        assertTrue(result.startsWith("Teacher{"));
        assertTrue(result.contains("Computer Science"));
    }
}
