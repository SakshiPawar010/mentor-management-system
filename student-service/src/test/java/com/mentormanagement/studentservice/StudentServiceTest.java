package com.mentormanagement.studentservice;

import com.mentormanagement.studentservice.entity.Student;
import com.mentormanagement.studentservice.repository.StudentRepository;
import com.mentormanagement.studentservice.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        sampleStudent = new Student(10L, "Computer Science", "2nd Year");
        sampleStudent.setId(1L);
    }

    // --- createStudent ---

    @Test
    void createStudent_success() {
        when(studentRepository.findByUserId(10L)).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenReturn(sampleStudent);

        Student result = studentService.createStudent(10L, "Computer Science", "2nd Year");

        assertNotNull(result);
        assertEquals(10L, result.getUserId());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_alreadyExists_throwsException() {
        when(studentRepository.findByUserId(10L)).thenReturn(Optional.of(sampleStudent));

        assertThrows(RuntimeException.class, () ->
                studentService.createStudent(10L, "CS", "1st Year"));

        verify(studentRepository, never()).save(any());
    }

    // --- getAllStudents ---

    @Test
    void getAllStudents_returnsList() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> result = studentService.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Computer Science", result.get(0).getCourse());
    }

    // --- saveStudent ---

    @Test
    void saveStudent_persistsAndReturns() {
        when(studentRepository.save(sampleStudent)).thenReturn(sampleStudent);

        Student result = studentService.saveStudent(sampleStudent);

        assertEquals(sampleStudent, result);
    }

    // --- deleteStudent ---

    @Test
    void deleteStudent_existingId_deletesSuccessfully() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        doNothing().when(studentRepository).deleteById(1L);

        assertDoesNotThrow(() -> studentService.deleteStudent(1L));

        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudent_notFound_throwsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> studentService.deleteStudent(99L));

        verify(studentRepository, never()).deleteById(any());
    }
}
