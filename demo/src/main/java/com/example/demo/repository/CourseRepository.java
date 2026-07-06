package com.example.demo.repository;

import com.example.demo.model.Course;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class CourseRepository {
    private final List<Course> courses = new CopyOnWriteArrayList<>();

    public CourseRepository() {
        courses.add(new Course(1L, "Spring Boot Framework", "ACTIVE", 1L));
        courses.add(new Course(2L, "Relational Database Design", "ACTIVE", 2L));
    }

    public List<Course> findAll() {
        return new ArrayList<>(courses);
    }

    public Optional<Course> findById(Long id) {
        return courses.stream()
                .filter(course -> course.getId().equals(id))
                .findFirst();
    }

    public List<Course> findByInstructorId(Long instructorId) {
        return courses.stream()
                .filter(course -> course.getInstructorId().equals(instructorId))
                .toList();
    }

    public Course create(Course course) {
        if (course.getId() == null) {
            long newId = courses.stream().mapToLong(Course::getId).max().orElse(0) + 1;
            course.setId(newId);
        }
        courses.add(course);
        return course;
    }

    public Course update(Long id, Course course) {
        findById(id).orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(id)) {
                course.setId(id);
                courses.set(i, course);
                return course;
            }
        }
        return course;
    }

    public Course deleteById(Long id) {
        Course existing = findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + id));
        courses.remove(existing);
        return existing;
    }
}
