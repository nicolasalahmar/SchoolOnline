package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.model.Student;
import java.util.*;

/**
 * StudentRegistry class demonstrating:
 * - Collections (ArrayList, HashMap)
 * - Iteration (for-each, Iterator)
 * - Streams API
 * - Lambda expressions
 * - Sorting
 */
public class StudentRegistry {
    private List<Student> students;
    private Map<String, Student> studentMap;
    
    public StudentRegistry() {
        this.students = new ArrayList<>();
        this.studentMap = new HashMap<>();
    }
    
    /**
     * Add a student to the registry
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (!student.isValidEmail()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        students.add(student);
        studentMap.put(student.getId(), student);
    }
    
    /**
     * Remove a student by ID
     */
    public boolean removeStudent(String studentId) {
        Student student = studentMap.remove(studentId);
        if (student != null) {
            students.remove(student);
            return true;
        }
        return false;
    }
    
    /**
     * Find a student by ID
     */
    public Student findStudentById(String studentId) {
        return studentMap.get(studentId);
    }
    
    /**
     * Find a student by email (case-insensitive, surrounding whitespace ignored).
     *
     * @param email the email to search for
     * @return the matching student, or null if not found or email is null/blank
     */
    public Student findStudentByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String target = email.trim();
        return students.stream()
                .filter(s -> target.equalsIgnoreCase(s.getEmail()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Find students by name (partial match)
     */
    public List<Student> findStudentsByName(String name) {
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }
    
    /**
     * Get all students sorted by name
     */
    public List<Student> getAllStudentsSortedByName() {
        return students.stream()
                .sorted(Comparator.comparing(Student::getName))
                .toList();
    }
    
    /**
     * Get all students sorted by GPA (descending)
     */
    public List<Student> getAllStudentsSortedByGpa() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
                .toList();
    }
    
    /**
     * Get all students sorted with the given comparator. The registry itself is not reordered.
     *
     * @param comparator the ordering to apply
     * @return a sorted copy of all students
     * @throws IllegalArgumentException if comparator is null
     */
    public List<Student> getAllStudentsSorted(Comparator<Student> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        return students.stream()
                .sorted(comparator)
                .toList();
    }

    /**
     * Get students with GPA above threshold
     */
    public List<Student> getStudentsWithHighGpa(double threshold) {
        return students.stream()
                .filter(s -> s.getGpa() >= threshold)
                .toList();
    }
    
    /**
     * Find students whose GPA is within the given range (both bounds inclusive).
     *
     * @param min lowest GPA to include
     * @param max highest GPA to include
     * @return matching students, empty if none
     * @throws IllegalArgumentException if min is greater than max
     */
    public List<Student> findStudentsByGpaRange(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") cannot be greater than max (" + max + ")");
        }
        return students.stream()
                .filter(s -> s.getGpa() >= min && s.getGpa() <= max)
                .toList();
    }

    /**
     * Find students whose email domain (the part after "@") equals the given domain, ignoring case.
     * A leading "@" is optional, so "school.edu" and "@school.edu" behave the same.
     *
     * @param domain the email domain to match
     * @return matching students, empty if none or if domain is null/blank
     */
    public List<Student> findStudentsByEmailDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return List.of();
        }
        String target = domain.trim().startsWith("@") ? domain.trim().substring(1) : domain.trim();
        return students.stream()
                .filter(s -> target.equalsIgnoreCase(s.getEmailDomain()))
                .toList();
    }

    /**
     * Display all students
     */
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in registry");
            return;
        }
        students.forEach(System.out::println);
    }
    
    /**
     * Get total number of students
     */
    public int getStudentCount() {
        return students.size();
    }
    
    /**
     * Get average GPA
     */
    public double getAverageGpa() {
        if (students.isEmpty()) {
            return 0.0;
        }
        return students.stream()
                .mapToDouble(Student::getGpa)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Count students per letter grade band: A (3.7-4.0), B (2.7-3.69), C (1.7-2.69),
     * D (1.0-1.69), F (0.0-0.99). Every band is present, in A-F order, even when its count is 0.
     *
     * @return number of students per letter grade
     */
    public Map<String, Integer> getGpaDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (String letter : List.of("A", "B", "C", "D", "F")) {
            distribution.put(letter, 0);
        }
        students.stream()
                .map(s -> letterGrade(s.getGpa()))
                .forEach(letter -> distribution.merge(letter, 1, Integer::sum));
        return distribution;
    }

    private static String letterGrade(double gpa) {
        if (gpa >= 3.7) return "A";
        if (gpa >= 2.7) return "B";
        if (gpa >= 1.7) return "C";
        if (gpa >= 1.0) return "D";
        return "F";
    }

    /**
     * Get the top N students by GPA (highest first). Equal GPAs are ordered by name, so the
     * result always has exactly min(n, total) students.
     *
     * @param n how many students to return
     * @return up to n students, highest GPA first
     * @throws IllegalArgumentException if n is negative
     */
    public List<Student> getTopStudents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n cannot be negative");
        }
        return students.stream()
                .sorted(new StudentGpaNameComparator())
                .limit(n)
                .toList();
    }

    /**
     * Get students at or above the given percentile, highest GPA first. A student's percentile
     * is the percentage of students with a strictly lower GPA, so tied students share a percentile.
     * The 0th percentile returns everyone; the 100th returns no one, because nobody can have a
     * lower GPA than every student including themselves.
     *
     * @param percentile value from 0 to 100
     * @return matching students, highest GPA first
     * @throws IllegalArgumentException if percentile is outside 0-100
     */
    public List<Student> getStudentsByGpaPercentile(double percentile) {
        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }
        double[] gpas = students.stream().mapToDouble(Student::getGpa).sorted().toArray();
        int start = (int) Math.ceil(percentile * gpas.length / 100);
        // A student tied with the one before them shares that lower percentile, so skip the tie group.
        while (start > 0 && start < gpas.length && gpas[start] == gpas[start - 1]) {
            start++;
        }
        if (start == gpas.length) {
            return List.of();
        }
        double threshold = gpas[start];
        return students.stream()
                .filter(s -> s.getGpa() >= threshold)
                .sorted(new StudentGpaNameComparator())
                .toList();
    }

    /**
     * Clear all students
     */
    public void clear() {
        students.clear();
        studentMap.clear();
    }
}
