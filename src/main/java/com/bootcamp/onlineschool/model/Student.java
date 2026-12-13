package com.bootcamp.onlineschool.model;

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
