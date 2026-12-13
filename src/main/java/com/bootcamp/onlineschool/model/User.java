package com.bootcamp.onlineschool.model;

import java.util.Objects;

/**
 * Base class for everyone in the school. Two users are equal when they are the same
 * concrete type and share an id, so a Student and a Teacher with the same id are not equal.
 */
public abstract class User {
    public static final String EMAIL_DOMAIN = "@school.edu";

    private String id;
    private String name;
    private String email;

    protected User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * @return the user's role, e.g. "Student" or "Teacher"
     */
    public abstract String getRole();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    /**
     * @return the lowercased part of the email after the last "@", or null if there is no email or no "@"
     */
    public String getEmailDomain() {
        if (email == null || !email.contains("@")) {
            return null;
        }
        return email.substring(email.lastIndexOf('@') + 1).toLowerCase();
    }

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
        return String.format("%s{id='%s', name='%s', email='%s'}", getRole(), id, name, email);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((User) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
