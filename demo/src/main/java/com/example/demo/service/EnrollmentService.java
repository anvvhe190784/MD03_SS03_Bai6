package com.example.demo.service;

import com.example.demo.dto.EnrollCourseRequest;
import com.example.demo.dto.EnrollmentDetail;
import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;
import com.example.demo.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final InstructorService instructorService;

    @Autowired
    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseService courseService,
                             InstructorService instructorService) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
        this.instructorService = instructorService;
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found with ID: " + id));
    }

    public Enrollment createEnrollment(Enrollment enrollment) {
        return enrollmentRepository.create(enrollment);
    }

    public Enrollment updateEnrollment(Long id, Enrollment enrollment) {
        return enrollmentRepository.update(id, enrollment);
    }

    public Enrollment deleteEnrollmentById(Long id) {
        return enrollmentRepository.deleteById(id);
    }

    public EnrollmentDetail enrollCourse(EnrollCourseRequest request) {
        // 1. Course must exist.
        Course course;
        try {
            course = courseService.getCourseById(request.getCourseId());
        } catch (RuntimeException e) {
            throw new RuntimeException("Course not found");
        }
        if (course == null) {
            throw new RuntimeException("Course not found");
        }

        // 2. Course status must be ACTIVE.
        if (!"ACTIVE".equalsIgnoreCase(course.getStatus())) {
            throw new RuntimeException("Cannot enroll in an inactive course");
        }

        // 3. Instructor of the course must exist.
        try {
            instructorService.getInstructorById(course.getInstructorId());
        } catch (RuntimeException e) {
            throw new RuntimeException("Instructor not found");
        }

        // 4. Save enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setId(request.getId());
        enrollment.setStudentName(request.getStudentName());
        enrollment.setCourseId(request.getCourseId());

        Enrollment created = enrollmentRepository.create(enrollment);

        // 5. Construct and return detail
        return new EnrollmentDetail(created.getId(), created.getStudentName(), course);
    }

    public List<Enrollment> getEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }
}
