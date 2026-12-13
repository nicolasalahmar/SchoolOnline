package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Student class demonstrating:
 * - Encapsulation (private fields, public getters/setters)
 * - Constructor overloading
 * - toString() method
 * - equals() and hashCode() methods
 */
public class Student {
    private String studentId;
    private String name;
    private String email;
    private double gpa;
    private int age;
    private final List<Course> enrolledCourses = new ArrayList<>();

    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 100;
    
    // Constructor with required fields
    public Student(String studentId, String name, String email, int age) {
        this(studentId, name, email, age, 0.0);
    }
    
    // Constructor with all fields
    public Student(String studentId, String name, String email, int age, double gpa) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.gpa = gpa;
        setAge(age);
    }
    
    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public double getGpa() {
        return gpa;
    }
    
    public void setGpa(double gpa) {
        if (gpa >= 0.0 && gpa <= 4.0) {
            this.gpa = gpa;
        } else {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
    }
    
    public int getAge() {
        return age;
    }

    /**
     * Sets the student's age.
     *
     * @param age age in years, must be between {@value #MIN_AGE} and {@value #MAX_AGE} inclusive
     * @throws IllegalArgumentException if age is out of range
     */
    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE);
        }
        this.age = age;
    }
    
    /**
     * Enrolls the student in a course.
     *
     * @param course the course to enroll in
     * @return true if enrolled, false if already enrolled in a course with the same ID
     * @throws IllegalArgumentException if course is null
     */
    public boolean enrollInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (enrolledCourses.contains(course)) {
            return false;
        }
        return enrolledCourses.add(course);
    }

    /**
     * Drops the course with the given ID.
     *
     * @param courseId the ID of the course to drop
     * @return true if the course was dropped, false if the student was not enrolled in it
     */
    public boolean dropCourse(String courseId) {
        for (int i = 0; i < enrolledCourses.size(); i++) {
            if (Objects.equals(enrolledCourses.get(i).getCourseId(), courseId)) {
                enrolledCourses.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * @return a read-only view of the enrolled courses
     */
    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    /**
     * @return the sum of credits of all enrolled courses
     */
    public int getTotalCredits() {
        return enrolledCourses.stream().mapToInt(Course::getCredits).sum();
    }

    private static final Map<String, Double> GRADE_POINTS =
            Map.of("A", 4.0, "B", 3.0, "C", 2.0, "D", 1.0, "F", 0.0);

    /**
     * Calculates the credit-weighted GPA from letter grades and stores it as this student's GPA.
     * Grades are case-insensitive (A, B, C, D, F). If any grade is invalid, nothing is changed.
     *
     * @param grades letter grade per course
     * @return the calculated GPA, or 0.0 for an empty map
     * @throws IllegalArgumentException if grades is null or contains a null course or invalid grade
     */
    public double calculateGpa(Map<Course, String> grades) {
        if (grades == null) {
            throw new IllegalArgumentException("Grades cannot be null");
        }
        double weightedPoints = 0.0;
        int totalCredits = 0;
        for (Map.Entry<Course, String> entry : grades.entrySet()) {
            Course course = entry.getKey();
            String grade = entry.getValue();
            Double points = grade == null ? null : GRADE_POINTS.get(grade.trim().toUpperCase());
            if (course == null || points == null) {
                throw new IllegalArgumentException("Invalid grade '" + grade + "' for course " + course);
            }
            weightedPoints += points * course.getCredits();
            totalCredits += course.getCredits();
        }
        double result = totalCredits == 0 ? 0.0 : weightedPoints / totalCredits;
        setGpa(result);
        return result;
    }

    public static final String EMAIL_DOMAIN = "@school.edu";

    /**
     * Checks that the email has a non-empty local part and ends with {@value #EMAIL_DOMAIN}
     * (case-insensitive). The suffix check also guarantees the email contains "@" and ".".
     *
     * @return true if the email is a valid school email
     */
    public boolean isValidEmail() {
        return email != null
                && email.contains("@")
                && email.contains(".")
                && email.length() > EMAIL_DOMAIN.length()
                && email.toLowerCase().endsWith(EMAIL_DOMAIN);
    }
    
    @Override
    public String toString() {
        return String.format("Student{id='%s', name='%s', email='%s', age=%d, gpa=%.2f}",
                studentId, name, email, age, gpa);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}
