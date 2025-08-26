// src/main/java/com/babycare/service/AppointmentService.java
package com.examly.demo.babycare.service;
import com.examly.demo.babycare.dto.AppointmentDto;
import com.examly.demo.babycare.entity.Appointment;
import com.examly.demo.babycare.entity.User;
import com.examly.demo.babycare.repository.AppointmentRepository;
import com.examly.demo.babycare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<AppointmentDto> getAllAppointments() {
        User currentUser = getCurrentUser();
        return appointmentRepository.findByUserOrderByDateAscTimeAsc(currentUser)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<AppointmentDto> getUpcomingAppointments() {
        User currentUser = getCurrentUser();
        return appointmentRepository.findByUserAndDateGreaterThanEqualOrderByDateAscTimeAsc(currentUser, LocalDate.now())
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public AppointmentDto createAppointment(AppointmentDto appointmentDto) {
        User currentUser = getCurrentUser();
        
        Appointment appointment = new Appointment();
        appointment.setTitle(appointmentDto.getTitle());
        appointment.setDoctor(appointmentDto.getDoctor());
        appointment.setDate(appointmentDto.getDate());
        appointment.setTime(appointmentDto.getTime());
        appointment.setType(appointmentDto.getType());
        appointment.setNotes(appointmentDto.getNotes());
        appointment.setStatus("SCHEDULED");
        appointment.setUser(currentUser);
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return convertToDto(savedAppointment);
    }
    
    public AppointmentDto updateAppointment(Long id, AppointmentDto appointmentDto) {
        User currentUser = getCurrentUser();
        
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        if (!appointment.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized to update this appointment");
        }
        
        appointment.setTitle(appointmentDto.getTitle());
        appointment.setDoctor(appointmentDto.getDoctor());
        appointment.setDate(appointmentDto.getDate());
        appointment.setTime(appointmentDto.getTime());
        appointment.setType(appointmentDto.getType());
        appointment.setNotes(appointmentDto.getNotes());
        
        if (appointmentDto.getStatus() != null) {
            appointment.setStatus(appointmentDto.getStatus());
        }
        
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        return convertToDto(updatedAppointment);
    }
    
    public void deleteAppointment(Long id) {
        User currentUser = getCurrentUser();
        
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        if (!appointment.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized to delete this appointment");
        }
        
        appointmentRepository.delete(appointment);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    private AppointmentDto convertToDto(Appointment appointment) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setTitle(appointment.getTitle());
        dto.setDoctor(appointment.getDoctor());
        dto.setDate(appointment.getDate());
        dto.setTime(appointment.getTime());
        dto.setType(appointment.getType());
        dto.setNotes(appointment.getNotes());
        dto.setStatus(appointment.getStatus());
        return dto;
    }
}