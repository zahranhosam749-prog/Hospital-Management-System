
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.AppointmentRequestDTO;
import com.test1.hospital_management_system.DTO.AppointmentResponseDTO;
import com.test1.hospital_management_system.Model.Appointment;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Repo.AppointmentRepository;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DepartmentRepository departmentRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    // Create Appointment
    public AppointmentResponseDTO create(AppointmentRequestDTO request) {

        Patient patient = getPatient(request.getPatientId());

        Doctor doctor = getDoctor(request.getDoctorId());

        Department department = getDepartment(request.getDepartmentId());

        validateDoctorDepartment(doctor, department);

        validateAppointmentDate(request.getAppointmentDate());

        validateDoctorAvailability(
                doctor.getId(),
                request.getAppointmentDate(),
                request.getAppointmentTime()
        );

        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDepartment(department);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(request.getStatus());

        Appointment savedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(savedAppointment);
    }

    // Get Appointment By ID
    @Transactional(readOnly = true)
    public AppointmentResponseDTO getById(Integer id) {

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment Not Found"));

        return mapToResponse(appointment);
    }

    // Get All Appointments
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAll() {

        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Appointment
    public AppointmentResponseDTO update(
            Integer id,
            AppointmentRequestDTO request) {

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment Not Found"));

        Patient patient = getPatient(request.getPatientId());

        Doctor doctor = getDoctor(request.getDoctorId());

        Department department = getDepartment(request.getDepartmentId());

        validateDoctorDepartment(doctor, department);

        validateAppointmentDate(request.getAppointmentDate());

        validateDoctorAvailabilityForUpdate(
                doctor.getId(),
                request.getAppointmentDate(),
                request.getAppointmentTime(),
                id
        );

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDepartment(department);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(request.getStatus());

        Appointment savedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(savedAppointment);
    }

    // Delete Appointment
    public void delete(Integer id) {

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Appointment Not Found"));

        appointmentRepository.delete(appointment);
    }

    // Find Patient
    private Patient getPatient(Integer patientId) {

        return patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient Not Found"));
    }

    // Find Doctor
    private Doctor getDoctor(Integer doctorId) {

        return doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor Not Found"));
    }

    // Find Department
    private Department getDepartment(Integer departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new RuntimeException("Department Not Found"));
    }

    // Validate Doctor Department
    private void validateDoctorDepartment(
            Doctor doctor,
            Department department) {

        if (!doctor.getDepartment().getId().equals(department.getId())) {

            throw new RuntimeException(
                    "Doctor does not belong to the selected department");
        }
    }

    // Validate Appointment Date
    private void validateAppointmentDate(LocalDate appointmentDate) {

        if (appointmentDate.isBefore(LocalDate.now())) {

            throw new RuntimeException(
                    "Appointment date cannot be in the past");
        }
    }

    // Validate Doctor Availability During Creation
    private void validateDoctorAvailability(
            Integer doctorId,
            LocalDate appointmentDate,
            java.time.LocalTime appointmentTime) {

        boolean exists =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateAndAppointmentTime(
                                doctorId,
                                appointmentDate,
                                appointmentTime
                        );

        if (exists) {

            throw new RuntimeException(
                    "Doctor already has an appointment at this date and time");
        }
    }

    // Validate Doctor Availability During Update
    private void validateDoctorAvailabilityForUpdate(
            Integer doctorId,
            LocalDate appointmentDate,
            java.time.LocalTime appointmentTime,
            Integer appointmentId) {

        boolean exists =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndIdNot(
                                doctorId,
                                appointmentDate,
                                appointmentTime,
                                appointmentId
                        );

        if (exists) {

            throw new RuntimeException(
                    "Doctor already has another appointment at this date and time");
        }
    }

    // Convert Entity To Response DTO
    private AppointmentResponseDTO mapToResponse(Appointment appointment) {

        return new AppointmentResponseDTO(

                appointment.getId(),

                appointment.getPatient().getId(),
                appointment.getPatient().getName(),

                appointment.getDoctor().getId(),
                appointment.getDoctor().getName(),

                appointment.getDepartment().getId(),
                appointment.getDepartment().getName(),

                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),

                appointment.getReason(),
                appointment.getStatus()
        );
    }
}
