package com.test1.hospital_management_system.Service;
import com.test1.hospital_management_system.DTO.PrescriptionRequestDTO;
import com.test1.hospital_management_system.DTO.PrescriptionResponseDTO;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.MedicalRecord;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Model.Prescription;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.MedicalRecordRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import com.test1.hospital_management_system.Repo.PrescriptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public PrescriptionService (
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            MedicalRecordRepository medicalRecordRepository
    ){
        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }
    public PrescriptionResponseDTO create (PrescriptionRequestDTO request){
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(()-> new RuntimeException("Patient Not Found"));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(()-> new RuntimeException("Doctor Not Found"));
        MedicalRecord record = medicalRecordRepository.findById(request.getMedicalRecordId())
                .orElseThrow(()-> new RuntimeException("Medical Record Not Found"));

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setMedicalRecord(record);
        prescription.setPrescriptionDate(request.getPrescriptionDate());
        prescription.setNotes(request.getNotes());

        Prescription savedPrescription = prescriptionRepository.save(prescription);
        return new PrescriptionResponseDTO(
                savedPrescription.getId(),
                savedPrescription.getPatient().getId(),
                savedPrescription.getDoctor().getId(),
                savedPrescription.getMedicalRecord().getId(),
                savedPrescription.getPrescriptionDate(),
                savedPrescription.getNotes()

        );
    }
    public PrescriptionResponseDTO findById (int id){
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Prescription Not Found"));

        return new PrescriptionResponseDTO(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getDoctor().getId(),
                prescription.getMedicalRecord().getId(),
                prescription.getPrescriptionDate(),
                prescription.getNotes()
        );
    }

    public List<PrescriptionResponseDTO> getAll(){
        List<Prescription> prescriptions = prescriptionRepository.findAll();

        return prescriptions.stream()
                .map(prescription -> new PrescriptionResponseDTO(
                        prescription.getId(),
                        prescription.getPatient().getId(),
                        prescription.getDoctor().getId(),
                        prescription.getMedicalRecord().getId(),
                        prescription.getPrescriptionDate(),
                        prescription.getNotes()
                ))
                .toList();

    }

    public PrescriptionResponseDTO update(int id, PrescriptionRequestDTO request){
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Prescription Not Found"));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(()-> new RuntimeException("Patient Not Found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(()-> new RuntimeException("Doctor Not Found"));

        MedicalRecord medicalRecord = medicalRecordRepository.findById(request.getMedicalRecordId())
                .orElseThrow(()-> new RuntimeException("Medical Record Not Found"));

        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setMedicalRecord(medicalRecord);
        prescription.setPrescriptionDate(request.getPrescriptionDate());
        prescription.setNotes(request.getNotes());

        Prescription updatedPrescription = prescriptionRepository.save(prescription);

        return new PrescriptionResponseDTO(
                updatedPrescription.getId(),
                updatedPrescription.getPatient().getId(),
                updatedPrescription.getDoctor().getId(),
                updatedPrescription.getMedicalRecord().getId(),
                updatedPrescription.getPrescriptionDate(),
                updatedPrescription.getNotes()
        );
    }

    public void deleteById(int id){
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Prescription Not Found"));
        prescriptionRepository.delete(prescription);
    }


}

