package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Advanced JUnit 5 tests for Course class
 * Demonstrates:
 * - Nested test classes
 * - Parameterized tests
 * - Test display names
 * - Test organization
 */
@DisplayName("Course Class Tests")
public class CourseTest {
    
    private Course course;
    
    @BeforeEach
    public void setUp() {
        course = new Course("CS101", "Introduction to Java", 3, "Dr. Smith", 30);
    }

    // ---- custom assertions / helpers ----

    private static void enroll(Course c, int times) {
        for (int i = 0; i < times; i++) {
            assertTrue(c.enrollStudent(), "enrollment " + (i + 1) + " should succeed");
        }
    }

    private static void assertCourseIsFull(Course c) {
        assertAll("course " + c.getCourseId() + " should be full",
            () -> assertTrue(c.isFull()),
            () -> assertEquals(0, c.getAvailableSeats()),
            () -> assertEquals(c.getMaxStudents(), c.getEnrolledStudents()),
            () -> assertFalse(c.enrollStudent(), "full course must reject enrollment")
        );
    }

    private static void assertEnrollment(Course c, int expectedEnrolled) {
        assertAll("course " + c.getCourseId() + " enrollment",
            () -> assertEquals(expectedEnrolled, c.getEnrolledStudents()),
            () -> assertEquals(c.getMaxStudents() - expectedEnrolled, c.getAvailableSeats()),
            () -> assertEquals(expectedEnrolled >= c.getMaxStudents(), c.isFull())
        );
    }
    
    @Test
    @DisplayName("Should create course with valid data")
    public void testCourseCreation() {
        assertNotNull(course);
        assertEquals("CS101", course.getCourseId());
        assertEquals("Introduction to Java", course.getCourseName());
        assertEquals(3, course.getCredits());
        assertEquals("Dr. Smith", course.getInstructor());
        assertEquals(30, course.getMaxStudents());
        assertEnrollment(course, 0);
    }
    
    @Nested
    @DisplayName("Enrollment Tests")
    class EnrollmentTests {
        
        @Test
        @DisplayName("Should enroll student successfully")
        public void testEnrollStudent() {
            assertTrue(course.enrollStudent());
            assertEnrollment(course, 1);
        }
        
        @Test
        @DisplayName("Should not enroll when course is full")
        public void testEnrollWhenFull() {
            enroll(course, 30);
            assertCourseIsFull(course);
        }
        
        @Test
        @DisplayName("Should unenroll student successfully")
        public void testUnenrollStudent() {
            enroll(course, 1);
            assertTrue(course.unenrollStudent());
            assertEnrollment(course, 0);
        }
        
        @Test
        @DisplayName("Should not unenroll when no students enrolled")
        public void testUnenrollWhenEmpty() {
            assertFalse(course.unenrollStudent());
            assertEnrollment(course, 0);
        }
        
        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 15, 20, 25, 29})
        @DisplayName("Should correctly report available seats")
        public void testAvailableSeats(int enrollments) {
            enroll(course, enrollments);
            assertEnrollment(course, enrollments);
        }
    }
    
    @Nested
    @DisplayName("Course Status Tests")
    class CourseStatusTests {
        
        @Test
        @DisplayName("Should report course not full initially")
        public void testNotFullInitially() {
            assertFalse(course.isFull());
        }
        
        @Test
        @DisplayName("Should report course full when at capacity")
        public void testFullWhenAtCapacity() {
            enroll(course, 30);
            assertCourseIsFull(course);
        }
        
        @ParameterizedTest
        @CsvSource({
            "0, false",
            "15, false",
            "29, false",
            "30, true"
        })
        @DisplayName("Should correctly report full status")
        public void testFullStatus(int enrollments, boolean expectedFull) {
            enroll(course, enrollments);
            assertEquals(expectedFull, course.isFull());
        }
    }
    
    @Nested
    @DisplayName("Course Information Tests")
    class CourseInformationTests {
        
        @Test
        @DisplayName("Should update instructor")
        public void testUpdateInstructor() {
            course.setInstructor("Dr. Johnson");
            assertEquals("Dr. Johnson", course.getInstructor());
        }
        
        @Test
        @DisplayName("Should generate correct toString")
        public void testToString() {
            course.enrollStudent();
            course.enrollStudent();
            String result = course.toString();
            
            assertTrue(result.contains("CS101"));
            assertTrue(result.contains("Introduction to Java"));
            assertTrue(result.contains("2/30"));
        }
        
        @Test
        @DisplayName("Should compare courses by ID")
        public void testEqualsAndHashCode() {
            Course course2 = new Course("CS101", "Different Name", 4, "Dr. Brown", 25);
            Course course3 = new Course("CS102", "Introduction to Java", 3, "Dr. Smith", 30);
            
            assertEquals(course, course2);
            assertNotEquals(course, course3);
            assertEquals(course.hashCode(), course2.hashCode());
        }
    }
    
    @Nested
    @DisplayName("Edge Cases and Boundary Tests")
    class EdgeCaseTests {
        
        @Test
        @DisplayName("Should handle single seat course")
        public void testSingleSeatCourse() {
            Course singleSeat = new Course("CS999", "Special Topic", 1, "Dr. X", 1);
            
            enroll(singleSeat, 1);
            assertCourseIsFull(singleSeat);
        }
        
        @Test
        @DisplayName("Should handle large enrollment numbers")
        public void testLargeEnrollment() {
            Course largeCourse = new Course("CS500", "Popular Course", 3, "Dr. Popular", 500);
            
            enroll(largeCourse, 500);
            assertCourseIsFull(largeCourse);
        }
        
        @Test
        @DisplayName("Should handle rapid enrollment and unenrollment")
        public void testRapidEnrollmentCycles() {
            for (int cycle = 0; cycle < 10; cycle++) {
                assertTrue(course.enrollStudent());
                assertTrue(course.unenrollStudent());
            }
            
            assertEnrollment(course, 0);
        }
    }

    @Nested
    @DisplayName("Concurrency Tests")
    class ConcurrencyTests {

        @RepeatedTest(value = 10, name = "{displayName} {currentRepetition}/{totalRepetitions}")
        @DisplayName("Concurrent enrollment never exceeds capacity")
        public void testConcurrentEnrollment(RepetitionInfo info) throws InterruptedException {
            int capacity = 50;
            int threads = 200 + info.getCurrentRepetition() * 10; // vary contention per repetition
            Course c = new Course("CS200", "Concurrency", 3, "Dr. Lock", capacity);
            AtomicInteger successes = new AtomicInteger();
            CountDownLatch start = new CountDownLatch(1);
            ExecutorService pool = Executors.newFixedThreadPool(16);

            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    start.await();
                    if (c.enrollStudent()) successes.incrementAndGet();
                    return null;
                });
            }
            start.countDown();
            pool.shutdown();
            assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS), "enrollment threads did not finish");

            assertEquals(capacity, successes.get(), "exactly capacity enrollments should succeed");
            assertCourseIsFull(c);
        }
    }
}
