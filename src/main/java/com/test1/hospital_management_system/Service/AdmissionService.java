
package com.test1.hospital_management_system.Service;
import com.test1.hospital_management_system.DTO.AdmissionRequestDTO;
import com.test1.hospital_management_system.DTO.AdmissionResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;

    // Create Admission
    public AdmissionResponseDTO create(AdmissionRequestDTO request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient Not Found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor Not Found"));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new RuntimeException("Bed Not Found"));

        if (!bed.getRoom().getId().equals(room.getId())) {
            throw new RuntimeException("Bed Does Not Belong To This Room");
        }

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new RuntimeException("Bed Is Not Available");
        }

        Admission admission = new Admission();

        admission.setPatient(patient);
        admission.setDoctor(doctor);
        admission.setRoom(room);
        admission.setBed(bed);
        admission.setAdmissionDate(request.getAdmissionDate());
        admission.setReason(request.getReason());
        admission.setNotes(request.getNotes());

        AdmissionStatus status = request.getStatus() == null
                ? AdmissionStatus.ADMITTED
                : request.getStatus();

        admission.setStatus(status);

        if (status != AdmissionStatus.DISCHARGED) {
            bed.setStatus(BedStatus.OCCUPIED);
            bedRepository.save(bed);
        }

        Admission savedAdmission = admissionRepository.save(admission);

        return mapToResponse(savedAdmission);
    }

    // Get All Admissions
    public List<AdmissionResponseDTO> getAll() {

        return admissionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Admission By ID
    public AdmissionResponseDTO getById(Integer id) {

        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Admission Not Found"));

        return mapToResponse(admission);
    }

    // Update Admission
    public AdmissionResponseDTO update(
            Integer id,
            AdmissionRequestDTO request) {

        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Admission Not Found"));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient Not Found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor Not Found"));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        Bed newBed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new RuntimeException("Bed Not Found"));

        Bed oldBed = admission.getBed();

        if (!newBed.getRoom().getId().equals(room.getId())) {
            throw new RuntimeException("Bed Does Not Belong To This Room");
        }

        AdmissionStatus newStatus = request.getStatus() == null
                ? admission.getStatus()
                : request.getStatus();

        boolean bedChanged = !oldBed.getId().equals(newBed.getId());

        if (newStatus != AdmissionStatus.DISCHARGED) {

            if (bedChanged && newBed.getStatus() != BedStatus.AVAILABLE) {
                throw new RuntimeException("Bed Is Not Available");
            }

            if (bedChanged) {
                oldBed.setStatus(BedStatus.AVAILABLE);
                bedRepository.save(oldBed);

                newBed.setStatus(BedStatus.OCCUPIED);
                bedRepository.save(newBed);
            } else {
                newBed.setStatus(BedStatus.OCCUPIED);
                bedRepository.save(newBed);
            }

        } else {
            if (oldBed.getStatus() == BedStatus.OCCUPIED) {
                oldBed.setStatus(BedStatus.AVAILABLE);
                bedRepository.save(oldBed);
            }
        }

        admission.setPatient(patient);
        admission.setDoctor(doctor);
        admission.setRoom(room);
        admission.setBed(newBed);
        admission.setStatus(newStatus);

        if (request.getAdmissionDate() != null) {
            admission.setAdmissionDate(request.getAdmissionDate());
        }

        admission.setReason(request.getReason());
        admission.setNotes(request.getNotes());

        Admission updatedAdmission = admissionRepository.save(admission);

        return mapToResponse(updatedAdmission);
    }

    // Delete Admission
    public void delete(Integer id) {

        Admission admission = admissionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Admission Not Found"));

        Bed bed = admission.getBed();

        if (admission.getStatus() != AdmissionStatus.DISCHARGED
                && bed.getStatus() == BedStatus.OCCUPIED) {

            bed.setStatus(BedStatus.AVAILABLE);
            bedRepository.save(bed);
        }

        admissionRepository.delete(admission);
    }

    // Convert Entity To Response DTO
    private AdmissionResponseDTO mapToResponse(Admission admission) {

        return new AdmissionResponseDTO(
                admission.getId(),
                admission.getPatient().getId(),
                admission.getDoctor().getId(),
                admission.getRoom().getId(),
                admission.getBed().getId(),
                admission.getAdmissionDate(),
                admission.getReason(),
                admission.getStatus(),
                admission.getNotes()
        );
    }
}
