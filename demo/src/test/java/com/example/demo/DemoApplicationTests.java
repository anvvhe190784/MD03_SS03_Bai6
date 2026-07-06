package com.example.demo;

import com.example.demo.controller.CourseController;
import com.example.demo.controller.EnrollmentController;
import com.example.demo.controller.InstructorController;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.InstructorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class DemoApplicationTests {

    @Autowired
    private InstructorService instructorService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    private MockMvc mockInstructorMvc;
    private MockMvc mockCourseMvc;
    private MockMvc mockEnrollmentMvc;

    @BeforeEach
    void setUp() {
        mockInstructorMvc = MockMvcBuilders.standaloneSetup(new InstructorController(instructorService)).build();
        mockCourseMvc = MockMvcBuilders.standaloneSetup(new CourseController(courseService)).build();
        mockEnrollmentMvc = MockMvcBuilders.standaloneSetup(new EnrollmentController(enrollmentService)).build();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testInstructorCrud() throws Exception {
        // 1. Get all instructors
        mockInstructorMvc.perform(get("/instructors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Dr. John Doe"));

        // 2. Get instructor by ID (success and not found)
        mockInstructorMvc.perform(get("/instructors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Dr. John Doe"));

        mockInstructorMvc.perform(get("/instructors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").isEmpty());

        // 3. Create instructor (success and bad request)
        String newInstructor = """
                {
                    "name": "Prof. David Clark",
                    "email": "david.clark@example.com"
                }
                """;
        mockInstructorMvc.perform(post("/instructors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newInstructor))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.data.name").value("Prof. David Clark"));

        String badInstructor = """
                {
                    "name": "",
                    "email": "bad@example.com"
                }
                """;
        mockInstructorMvc.perform(post("/instructors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badInstructor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").isEmpty());

        // 4. Update instructor (success and not found)
        String updatedInstructor = """
                {
                    "name": "Dr. Johnathan Doe",
                    "email": "johnathan.doe@example.com"
                }
                """;
        mockInstructorMvc.perform(put("/instructors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedInstructor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Dr. Johnathan Doe"));

        mockInstructorMvc.perform(put("/instructors/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedInstructor))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        // 5. Delete instructor (success and not found)
        mockInstructorMvc.perform(delete("/instructors/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Prof. Jane Smith"));

        mockInstructorMvc.perform(delete("/instructors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testCourseCrud() throws Exception {
        // 1. Get all courses
        mockCourseMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));

        // 2. Get course by ID (success and not found)
        mockCourseMvc.perform(get("/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Spring Boot Framework"));

        mockCourseMvc.perform(get("/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        // 3. Create course (success and bad request)
        String newCourse = """
                {
                    "title": "Advanced Web Dev",
                    "status": "ACTIVE",
                    "instructorId": 1
                }
                """;
        mockCourseMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newCourse))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Advanced Web Dev"));

        String badCourse = """
                {
                    "title": "",
                    "status": "ACTIVE"
                }
                """;
        mockCourseMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badCourse))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testEnrollmentCrud() throws Exception {
        // 1. Get all enrollments
        mockEnrollmentMvc.perform(get("/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));

        // 2. Get enrollment by ID
        mockEnrollmentMvc.perform(get("/enrollments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.studentName").value("Alice Johnson"));

        // 3. Create enrollment (success and bad request)
        String newEnrollment = """
                {
                    "studentName": "Charlie Green",
                    "courseId": 2
                }
                """;
        mockEnrollmentMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newEnrollment))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.studentName").value("Charlie Green"));

        String badEnrollment = """
                {
                    "studentName": "",
                    "courseId": null
                }
                """;
        mockEnrollmentMvc.perform(post("/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badEnrollment))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testEnrollCourseBusinessLogic() throws Exception {
        // 1. Successful enrollment
        String successRequest = """
                {
                    "id": 100,
                    "studentName": "Student test",
                    "courseId": 1
                }
                """;
        mockEnrollmentMvc.perform(post("/enrollments/enroll-course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(successRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Enrollment successful"))
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.studentName").value("Student test"))
                .andExpect(jsonPath("$.data.course.id").value(1))
                .andExpect(jsonPath("$.data.course.title").value("Spring Boot Framework"));

        // 2. Failure: Inactive course
        // First make Course 2 INACTIVE
        String inactiveCourseUpdate = """
                {
                    "title": "Relational Database Design",
                    "status": "INACTIVE",
                    "instructorId": 2
                }
                """;
        mockCourseMvc.perform(put("/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inactiveCourseUpdate))
                .andExpect(status().isOk());

        // Then try to enroll in Course 2
        String enrollInactiveRequest = """
                {
                    "id": 101,
                    "studentName": "Student test",
                    "courseId": 2
                }
                """;
        mockEnrollmentMvc.perform(post("/enrollments/enroll-course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(enrollInactiveRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot enroll in an inactive course"))
                .andExpect(jsonPath("$.data").isEmpty());

        // 3. Failure: Course not found
        String enrollNonExistentRequest = """
                {
                    "id": 102,
                    "studentName": "Student test",
                    "courseId": 99
                }
                """;
        mockEnrollmentMvc.perform(post("/enrollments/enroll-course")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(enrollNonExistentRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Course not found"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void testInstructorDetailsBusinessQuery() throws Exception {
        // Ensure Course 2 is ACTIVE (it might have been changed to INACTIVE in other tests)
        String activeCourseUpdate = """
                {
                    "title": "Relational Database Design",
                    "status": "ACTIVE",
                    "instructorId": 2
                }
                """;
        mockCourseMvc.perform(put("/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(activeCourseUpdate))
                .andExpect(status().isOk());

        // Initially:
        // Course 1 is ACTIVE and has Enrollment 1 (Alice Johnson) -> Instructor 1 (Dr. John Doe) should have Course 1
        // Course 2 is ACTIVE and has Enrollment 2 (Bob Miller) -> Instructor 2 (Prof. Jane Smith) should have Course 2
        mockInstructorMvc.perform(get("/instructors/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].courses.length()").value(1))
                .andExpect(jsonPath("$.data[0].courses[0].id").value(1))
                .andExpect(jsonPath("$.data[1].courses.length()").value(1))
                .andExpect(jsonPath("$.data[1].courses[0].id").value(2));

        // 1. If Course 2 is made INACTIVE -> it should be filtered out
        String inactiveCourseUpdate = """
                {
                    "title": "Relational Database Design",
                    "status": "INACTIVE",
                    "instructorId": 2
                }
                """;
        mockCourseMvc.perform(put("/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inactiveCourseUpdate))
                .andExpect(status().isOk());

        mockInstructorMvc.perform(get("/instructors/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[1].courses.length()").value(0));

        // 2. If we add a new course "Course 3" under Instructor 1 with status ACTIVE but 0 enrollments -> it should NOT appear
        String newCourseWithoutEnrollment = """
                {
                    "title": "Active Course without Enrollments",
                    "status": "ACTIVE",
                    "instructorId": 1
                }
                """;
        mockCourseMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newCourseWithoutEnrollment))
                .andExpect(status().isCreated());

        mockInstructorMvc.perform(get("/instructors/details"))
                .andExpect(status().isOk())
                // Course 3 is ignored, so Instructor 1 still has only 1 course (Course 1)
                .andExpect(jsonPath("$.data[0].courses.length()").value(1))
                .andExpect(jsonPath("$.data[0].courses[0].id").value(1));
    }
}
