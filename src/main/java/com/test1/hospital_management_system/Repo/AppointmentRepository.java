
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTime(
            Integer doctorId,
            LocalDate appointmentDate,
            LocalTime appointmentTime
    );

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndIdNot(
            Integer doctorId,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            Integer id
    );
}
