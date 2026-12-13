package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Orders students by email domain (case-insensitive), then by name (case-insensitive).
 * Students without an email domain come last.
 */
public class StudentEmailDomainComparator implements Comparator<Student> {
    private static final Comparator<Student> ORDER =
            Comparator.comparing(Student::getEmailDomain, Comparator.nullsLast(Comparator.<String>naturalOrder()))
                    .thenComparing(new StudentNameComparator());

    @Override
    public int compare(Student a, Student b) {
        return ORDER.compare(a, b);
    }
}
