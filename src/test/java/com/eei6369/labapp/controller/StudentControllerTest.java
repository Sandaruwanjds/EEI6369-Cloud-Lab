package com.eei6369.labapp.controller;

import com.eei6369.labapp.dto.StudentRequest;
import com.eei6369.labapp.model.Student;
import com.eei6369.labapp.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    private StudentRepository repository;
    private StudentController controller;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        controller = new StudentController(repository);
    }

    @Test
    void createStudentSuccessfully() {
        StudentRequest request = new StudentRequest();
        request.setName("Test Student");
        request.setCourse("Software Engineering");

        when(repository.save(any(Student.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = controller.createStudent(request);

        assertEquals("Test Student", result.getName());
        assertEquals("Software Engineering", result.getCourse());

        verify(repository).save(any(Student.class));
    }

    @Test
    void updateStudentSuccessfully() {
        Student existing = new Student();
        existing.setId(1L);

        StudentRequest request = new StudentRequest();
        request.setName("Updated Student");
        request.setCourse("Cloud Computing");

        when(repository.findById(1L))
            .thenReturn(Optional.of(existing));

        when(repository.save(existing))
            .thenReturn(existing);

        var response = controller.updateStudent(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Updated Student", response.getBody().getName());
        assertEquals("Cloud Computing", response.getBody().getCourse());
    }

    @Test
    void updateStudentNotFound() {
        StudentRequest request = new StudentRequest();

        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        var response = controller.updateStudent(99L, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void createStudentDoesNotAcceptClientId() {
        StudentRequest request = new StudentRequest();
        request.setName("Test Student");
        request.setCourse("IT");

        when(repository.save(any(Student.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = controller.createStudent(request);

        assertNull(result.getId());
    }
}
