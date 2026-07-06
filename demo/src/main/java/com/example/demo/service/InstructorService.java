package com.example.demo.service;

import com.example.demo.dto.InstructorDetail;
import com.example.demo.model.Course;
import com.example.demo.model.Instructor;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.InstructorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InstructorService {
    private final InstructorRepository instructorRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Autowired
    public InstructorService(InstructorRepository instructorRepository,
                             CourseRepository courseRepository,
                             EnrollmentRepository enrollmentRepository) {
        this.instructorRepository = instructorRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Instructor> getAllInstructors() {
        return instructorRepository.findAll();
    }

    public Instructor getInstructorById(Long id) {
        return instructorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Instructor not found with ID: " + id));
    }

    public Instructor createInstructor(Instructor instructor) {
        return instructorRepository.create(instructor);
    }

    public Instructor updateInstructor(Long id, Instructor instructor) {
        return instructorRepository.update(id, instructor);
    }

    public Instructor deleteInstructorById(Long id) {
        return instructorRepository.deleteById(id);
    }

    public List<InstructorDetail> getDetailedInstructors() {
        List<Instructor> instructors = instructorRepository.findAll();
        List<InstructorDetail> details = new ArrayList<>();

        for (Instructor instructor : instructors) {
            List<Course> courses = courseRepository.findByInstructorId(instructor.getId());
            List<Course> filteredCourses = courses.stream()
                    .filter(course -> "ACTIVE".equalsIgnoreCase(course.getStatus()))
                    .filter(course -> !enrollmentRepository.findByCourseId(course.getId()).isEmpty())
                    .toList();

            details.add(new InstructorDetail(
                    instructor.getId(),
                    instructor.getName(),
                    instructor.getEmail(),
                    filteredCourses
            ));
        }

        return details;
    }
}
