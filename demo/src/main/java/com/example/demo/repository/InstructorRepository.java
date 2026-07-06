package com.example.demo.repository;

import com.example.demo.model.Instructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InstructorRepository {
    private final List<Instructor> instructors = new CopyOnWriteArrayList<>();

    public InstructorRepository() {
        instructors.add(new Instructor(1L, "Dr. John Doe", "john.doe@example.com"));
        instructors.add(new Instructor(2L, "Prof. Jane Smith", "jane.smith@example.com"));
    }

    public List<Instructor> findAll() {
        return new ArrayList<>(instructors);
    }

    public Optional<Instructor> findById(Long id) {
        return instructors.stream()
                .filter(instructor -> instructor.getId().equals(id))
                .findFirst();
    }

    public Instructor create(Instructor instructor) {
        if (instructor.getId() == null) {
            long newId = instructors.stream().mapToLong(Instructor::getId).max().orElse(0) + 1;
            instructor.setId(newId);
        }
        instructors.add(instructor);
        return instructor;
    }

    public Instructor update(Long id, Instructor instructor) {
        findById(id).orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + id));
        for (int i = 0; i < instructors.size(); i++) {
            if (instructors.get(i).getId().equals(id)) {
                instructor.setId(id);
                instructors.set(i, instructor);
                return instructor;
            }
        }
        return instructor;
    }

    public Instructor deleteById(Long id) {
        Instructor existing = findById(id)
                .orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + id));
        instructors.remove(existing);
        return existing;
    }
}
