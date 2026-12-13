package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Inheritance and Polymorphism Tests")
public class UserTest {

    private final Student student = new Student("U001", "Sam Student", "sam@school.edu", 20);
    private final Teacher teacher = new Teacher("U002", "Tara Teacher", "tara@school.edu", "Math");

    @Test
    @DisplayName("Should call the right getRole() through a User reference")
    public void testPolymorphicRole() {
        List<User> users = List.of(student, teacher);

        assertEquals(List.of("Student", "Teacher"), users.stream().map(User::getRole).toList());
    }

    @Test
    @DisplayName("Should use overridden toString() through a User reference")
    public void testPolymorphicToString() {
        User asUser = student;
        assertTrue(asUser.toString().startsWith("Student{"));
        assertTrue(asUser.toString().contains("age=20"));
    }

    @Test
    @DisplayName("Should share inherited behaviour across subclasses")
    public void testInheritedBehaviour() {
        assertInstanceOf(User.class, student);
        assertInstanceOf(User.class, teacher);

        User user = teacher;
        user.setName("Renamed");
        user.setEmail("not-a-school-email@gmail.com");
        assertEquals("Renamed", teacher.getName());
        assertFalse(teacher.isValidEmail());
    }

    @Test
    @DisplayName("Should compare users by type and ID")
    public void testEqualsAcrossTypes() {
        Student sameIdStudent = new Student("U001", "Other", "other@school.edu", 30);
        Teacher sameIdAsStudent = new Teacher("U001", "Sam Student", "sam@school.edu", "Math");

        assertEquals(student, sameIdStudent);
        assertEquals(student.hashCode(), sameIdStudent.hashCode());
        assertNotEquals(student, sameIdAsStudent);
    }
}
