package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Orders students by name, ignoring case. Students with a null name come last.
 */
public class StudentNameComparator implements Comparator<Student> {
    private static final Comparator<Student> ORDER =
            Comparator.comparing(Student::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    @Override
    public int compare(Student a, Student b) {
        return ORDER.compare(a, b);
    }
}
