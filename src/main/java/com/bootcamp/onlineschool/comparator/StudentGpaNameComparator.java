package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Orders students by GPA (highest first), then by name (case-insensitive) when GPAs are equal.
 */
public class StudentGpaNameComparator implements Comparator<Student> {
    private static final Comparator<Student> ORDER =
            Comparator.comparingDouble(Student::getGpa).reversed()
                    .thenComparing(new StudentNameComparator());

    @Override
    public int compare(Student a, Student b) {
        return ORDER.compare(a, b);
    }
}
