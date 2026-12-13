package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Comparator Tests")
public class StudentComparatorsTest {

    private static Student student(String id, String name, String email, double gpa) {
        return new Student(id, name, email, 20, gpa);
    }

    private static List<String> namesSortedBy(Comparator<Student> comparator, Student... students) {
        List<Student> list = new ArrayList<>(Arrays.asList(students));
        list.sort(comparator);
        return list.stream().map(Student::getName).toList();
    }

    @Test
    @DisplayName("Name comparator should ignore case")
    public void testNameIgnoresCase() {
        assertEquals(List.of("alice", "Bob", "charlie"), namesSortedBy(new StudentNameComparator(),
                student("1", "charlie", "c@school.edu", 3.0),
                student("2", "Bob", "b@school.edu", 3.0),
                student("3", "alice", "a@school.edu", 3.0)));
    }

    @Test
    @DisplayName("Name comparator should treat same name in different case as a tie and put null names last")
    public void testNameTiesAndNulls() {
        Comparator<Student> c = new StudentNameComparator();
        assertEquals(0, c.compare(student("1", "ALICE", "a@school.edu", 3.0), student("2", "alice", "b@school.edu", 3.0)));

        List<String> sorted = namesSortedBy(c,
                student("1", null, "x@school.edu", 3.0),
                student("2", "Zed", "z@school.edu", 3.0));
        assertEquals("Zed", sorted.get(0));
        assertNull(sorted.get(1));
    }

    @Test
    @DisplayName("GPA/name comparator should sort GPA descending and break ties by name")
    public void testGpaThenName() {
        assertEquals(List.of("Dana", "alex", "Bea", "Cal"), namesSortedBy(new StudentGpaNameComparator(),
                student("1", "Cal", "c@school.edu", 2.5),
                student("2", "Bea", "b@school.edu", 3.5),
                student("3", "Dana", "d@school.edu", 4.0),
                student("4", "alex", "a@school.edu", 3.5)));
    }

    @Test
    @DisplayName("Email domain comparator should sort by domain, then by name")
    public void testEmailDomainThenName() {
        assertEquals(List.of("Amy", "Zoe", "Ben", "Kim", "NoEmail"), namesSortedBy(new StudentEmailDomainComparator(),
                student("1", "Kim", "kim@school.edu", 3.0),
                student("2", "NoEmail", null, 3.0),
                student("3", "Zoe", "zoe@Gmail.com", 3.0),
                student("4", "Ben", "ben@school.edu", 3.0),
                student("5", "Amy", "amy@gmail.com", 3.0)));
    }

    @Test
    @DisplayName("Comparators should handle empty and single-element lists")
    public void testEmptyAndSingle() {
        assertEquals(List.of(), namesSortedBy(new StudentGpaNameComparator()));
        assertEquals(List.of("Solo"), namesSortedBy(new StudentEmailDomainComparator(),
                student("1", "Solo", "solo@school.edu", 3.0)));
    }
}
