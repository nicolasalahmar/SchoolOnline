package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A teacher who belongs to a department and teaches courses.
 */
public class Teacher extends User {
    private String department;
    private final List<Course> coursesTaught = new ArrayList<>();

    public Teacher(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * Assigns a course to this teacher.
     *
     * @param course the course to assign
     * @return true if assigned, false if a course with the same ID is already assigned
     * @throws IllegalArgumentException if course is null
     */
    public boolean assignCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (coursesTaught.contains(course)) {
            return false;
        }
        return coursesTaught.add(course);
    }

    /**
     * Removes the course with the given ID from this teacher.
     *
     * @param courseId the ID of the course to remove
     * @return true if removed, false if the teacher was not teaching it
     */
    public boolean removeCourse(String courseId) {
        for (int i = 0; i < coursesTaught.size(); i++) {
            if (Objects.equals(coursesTaught.get(i).getCourseId(), courseId)) {
                coursesTaught.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * @return a read-only view of the courses this teacher teaches
     */
    public List<Course> getCoursesTaught() {
        return Collections.unmodifiableList(coursesTaught);
    }

    @Override
    public String toString() {
        return String.format("Teacher{id='%s', name='%s', email='%s', department='%s', courses=%d}",
                getId(), getName(), getEmail(), department, coursesTaught.size());
    }
}
