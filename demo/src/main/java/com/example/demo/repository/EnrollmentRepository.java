package com.example.demo.repository;

import com.example.demo.model.Enrollment;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class EnrollmentRepository {
    private final List<Enrollment> enrollments = new CopyOnWriteArrayList<>();

    public EnrollmentRepository() {
        enrollments.add(new Enrollment(1L, "Alice Johnson", 1L));
        enrollments.add(new Enrollment(2L, "Bob Miller", 2L));
    }

    public List<Enrollment> findAll() {
        return new ArrayList<>(enrollments);
    }

    public Optional<Enrollment> findById(Long id) {
        return enrollments.stream()
                .filter(enrollment -> enrollment.getId().equals(id))
                .findFirst();
    }

    public List<Enrollment> findByCourseId(Long courseId) {
        return enrollments.stream()
                .filter(enrollment -> enrollment.getCourseId().equals(courseId))
                .toList();
    }

    public Enrollment create(Enrollment enrollment) {
        if (enrollment.getId() == null) {
            long newId = enrollments.stream().mapToLong(Enrollment::getId).max().orElse(0) + 1;
            enrollment.setId(newId);
        }
        enrollments.add(enrollment);
        return enrollment;
    }

    public Enrollment update(Long id, Enrollment enrollment) {
        findById(id).orElseThrow(() -> new RuntimeException("Enrollment not found with ID: " + id));
        for (int i = 0; i < enrollments.size(); i++) {
            if (enrollments.get(i).getId().equals(id)) {
                enrollment.setId(id);
                enrollments.set(i, enrollment);
                return enrollment;
            }
        }
        return enrollment;
    }

    public Enrollment deleteById(Long id) {
        Enrollment existing = findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found with ID: " + id));
        enrollments.remove(existing);
        return existing;
    }
}
