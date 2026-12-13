package com.bootcamp.onlineschool.model;

import java.util.Objects;

/**
 * A course a student can enroll in. Two courses are equal when they share a courseId.
 */
public class Course {
    private String courseId;
    private String name;
    private int credits;

    public Course(String courseId, String name, int credits) {
        this.courseId = courseId;
        this.name = name;
        setCredits(credits);
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCredits() {
        return credits;
    }

    /**
     * Sets the course credits.
     *
     * @param credits number of credits, must be positive
     * @throws IllegalArgumentException if credits is zero or negative
     */
    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be positive");
        }
        this.credits = credits;
    }

    @Override
    public String toString() {
        return String.format("Course{id='%s', name='%s', credits=%d}", courseId, name, credits);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(courseId, ((Course) o).courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
