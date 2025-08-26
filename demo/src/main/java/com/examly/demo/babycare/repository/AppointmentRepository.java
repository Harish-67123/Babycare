// src/main/java/com/babycare/repository/AppointmentRepository.java
package com.examly.demo.babycare.repository;

import com.examly.demo.babycare.entity.Appointment;
import com.examly.demo.babycare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByUserOrderByDateAscTimeAsc(User user);
    List<Appointment> findByUserAndDateGreaterThanEqualOrderByDateAscTimeAsc(User user, LocalDate date);
    List<Appointment> findByUserAndStatus(User user, String status);
}