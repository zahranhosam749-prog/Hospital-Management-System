
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.DischargeRequestDTO;
import com.test1.hospital_management_system.DTO.DischargeResponseDTO;
import com.test1.hospital_management_system.Model.Admission;
import com.test1.hospital_management_system.Model.AdmissionStatus;
import com.test1.hospital_management_system.Model.Bed;
import com.test1.hospital_management_system.Model.BedStatus;
import com.test1.hospital_management_system.Model.Discharge;
import com.test1.hospital_management_system.Repo.AdmissionRepository;
import com.test1.hospital_management_system.Repo.DischargeRepository;
import com.test1.hospital_management_system.Repo.BedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DischargeService {

    private final DischargeRepository dischargeRepository;
    private final AdmissionRepository admissionRepository;
    private final BedRepository bedRepository;

    public DischargeResponseDTO create(DischargeRequestDTO request) {

        Admission admission = admissionRepository.findById(request.getAdmissionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admission not found!"
                ));

        if (dischargeRepository.existsByAdmissionId(request.getAdmissionId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This admission already has a discharge record!"
            );
        }

        if (admission.getStatus() == AdmissionStatus.DISCHARGED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This admission is already discharged!"
            );
        }

        Discharge discharge = new Discharge();
        discharge.setAdmission(admission);
        discharge.setDischargeDate(
                request.getDischargeDate() != null
                        ? request.getDischargeDate()
                        : LocalDateTime.now()
        );
        discharge.setDischargeReason(request.getDischargeReason());
        discharge.setConditionAtDischarge(request.getConditionAtDischarge());
        discharge.setNotes(request.getNotes());

        admission.setStatus(AdmissionStatus.DISCHARGED);

        Bed bed = admission.getBed();
        bed.setStatus(BedStatus.AVAILABLE);
        bedRepository.save(bed);

        admissionRepository.save(admission);

        Discharge savedDischarge = dischargeRepository.save(discharge);

        return mapToResponse(savedDischarge);
    }

    @Transactional(readOnly = true)
    public List<DischargeResponseDTO> getAll() {
        return dischargeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DischargeResponseDTO getById(Integer id) {
        Discharge discharge = dischargeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Discharge not found!"
                ));

        return mapToResponse(discharge);
    }

    public DischargeResponseDTO update(Integer id, DischargeRequestDTO request) {

        Discharge discharge = dischargeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Discharge not found!"
                ));

        Admission admission = admissionRepository.findById(request.getAdmissionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admission not found!"
                ));

        if (!discharge.getAdmission().getId().equals(request.getAdmissionId())
                && dischargeRepository.existsByAdmissionId(request.getAdmissionId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This admission already has a discharge record!"
            );
        }

        if (!discharge.getAdmission().getId().equals(request.getAdmissionId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A discharge record cannot be moved to another admission!"
            );
        }

        discharge.setDischargeDate(
                request.getDischargeDate() != null
                        ? request.getDischargeDate()
                        : discharge.getDischargeDate()
        );
        discharge.setDischargeReason(request.getDischargeReason());
        discharge.setConditionAtDischarge(request.getConditionAtDischarge());
        discharge.setNotes(request.getNotes());

        return mapToResponse(dischargeRepository.save(discharge));
    }

    public void delete(Integer id) {

        Discharge discharge = dischargeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Discharge not found!"
                ));

        Admission admission = discharge.getAdmission();

        admission.setStatus(AdmissionStatus.ADMITTED);

        Bed bed = admission.getBed();

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cannot restore admission because its bed is not available!"
            );
        }

        bed.setStatus(BedStatus.OCCUPIED);
        bedRepository.save(bed);

        admissionRepository.save(admission);
        dischargeRepository.delete(discharge);
    }

    private DischargeResponseDTO mapToResponse(Discharge discharge) {

        return new DischargeResponseDTO(
                discharge.getId(),
                discharge.getAdmission().getId(),
                discharge.getDischargeDate(),
                discharge.getDischargeReason(),
                discharge.getConditionAtDischarge(),
                discharge.getNotes()
        );
    }
}
