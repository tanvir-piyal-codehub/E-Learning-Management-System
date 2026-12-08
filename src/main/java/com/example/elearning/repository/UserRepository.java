package com.example.elearning.repository;

import com.example.elearning.model.Instructor;
import com.example.elearning.model.Student;
import com.example.elearning.model.Admin;
import com.example.elearning.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository for User, Student, Instructor, and Admin database operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT s FROM Student s")
    List<Student> findAllStudents();

    @Query("SELECT i FROM Instructor i")
    List<Instructor> findAllInstructors();

    @Query("SELECT a FROM Admin a")
    List<Admin> findAllAdmins();

    @Query("SELECT COUNT(s) FROM Student s")
    long countStudents();

    @Query("SELECT COUNT(i) FROM Instructor i")
    long countInstructors();

    @Query("SELECT COUNT(a) FROM Admin a")
    long countAdmins();
}
