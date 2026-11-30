
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.MedicalRecordRequestDTO;
import com.test1.hospital_management_system.DTO.MedicalRecordResponseDTO;
import com.test1.hospital_management_system.Model.Appointment;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.MedicalRecord;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Repo.AppointmentRepository;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.MedicalRecordRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordService(
            MedicalRecordRepository medicalRecordRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public MedicalRecordResponseDTO create(MedicalRecordRequestDTO request) {

        Patient patient = getPatient(request.getPatientId());
        Doctor doctor = getDoctor(request.getDoctorId());
        Appointment appointment = getAppointment(request.getAppointmentId());

        validateAppointment(patient, doctor, appointment);

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setPatient(patient);
        medicalRecord.setDoctor(doctor);
        medicalRecord.setAppointment(appointment);
        medicalRecord.setSymptoms(request.getSymptoms());
        medicalRecord.setDiagnosis(request.getDiagnosis());
        medicalRecord.setNotes(request.getNotes());

        return mapToResponse(medicalRecordRepository.save(medicalRecord));
    }

    public MedicalRecordResponseDTO getById(Integer id) {

        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical Record Not Found"
                ));

        return mapToResponse(medicalRecord);
    }

    public List<MedicalRecordResponseDTO> getAll() {

        return medicalRecordRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<MedicalRecordResponseDTO> getByPatientId(Integer patientId) {

        getPatient(patientId);

        return medicalRecordRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<MedicalRecordResponseDTO> getByDoctorId(Integer doctorId) {

        getDoctor(doctorId);

        return medicalRecordRepository.findByDoctorId(doctorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<MedicalRecordResponseDTO> getByAppointmentId(Integer appointmentId) {

        getAppointment(appointmentId);

        return medicalRecordRepository.findByAppointmentId(appointmentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MedicalRecordResponseDTO update(Integer id, MedicalRecordRequestDTO request) {

        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical Record Not Found"
                ));

        Patient patient = getPatient(request.getPatientId());
        Doctor doctor = getDoctor(request.getDoctorId());
        Appointment appointment = getAppointment(request.getAppointmentId());

        validateAppointment(patient, doctor, appointment);

        medicalRecord.setPatient(patient);
        medicalRecord.setDoctor(doctor);
        medicalRecord.setAppointment(appointment);
        medicalRecord.setSymptoms(request.getSymptoms());
        medicalRecord.setDiagnosis(request.getDiagnosis());
        medicalRecord.setNotes(request.getNotes());

        return mapToResponse(medicalRecordRepository.save(medicalRecord));
    }

    public void delete(Integer id) {

        MedicalRecord medicalRecord = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical Record Not Found"
                ));

        medicalRecordRepository.delete(medicalRecord);
    }

    private Patient getPatient(Integer patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient Not Found"
                ));
    }

    private Doctor getDoctor(Integer doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doctor Not Found"
                ));
    }

    private Appointment getAppointment(Integer appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appointment Not Found"
                ));
    }

    private void validateAppointment(
            Patient patient,
            Doctor doctor,
            Appointment appointment
    ) {
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment does not belong to this patient"
            );
        }

        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment does not belong to this doctor"
            );
        }
    }

    private MedicalRecordResponseDTO mapToResponse(MedicalRecord medicalRecord) {

        return new MedicalRecordResponseDTO(
                medicalRecord.getId(),
                medicalRecord.getPatient().getId(),
                medicalRecord.getPatient().getName(),
                medicalRecord.getDoctor().getId(),
                medicalRecord.getDoctor().getName(),
                medicalRecord.getAppointment().getId(),
                medicalRecord.getAppointment().getAppointmentDate(),
                medicalRecord.getSymptoms(),
                medicalRecord.getDiagnosis(),
                medicalRecord.getNotes(),
                medicalRecord.getCreatedAt()
        );
    }
}
