package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.RadiologyRequestRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyRequestResponseDTO;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Model.RadiologyRequest;
import com.test1.hospital_management_system.Model.RadiologyRequestStatus;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import com.test1.hospital_management_system.Repo.RadiologyRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class RadiologyRequestService {
    private final RadiologyRequestRepository radiologyRequestRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

public RadiologyRequestResponseDTO create(RadiologyRequestRequestDTO request){
    Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(()->new IllegalArgumentException("Patient Not Found"));
    Doctor doctor = doctorRepository.findById(request.getDoctorId())
            .orElseThrow(()->new IllegalArgumentException("Doctor Not Found"));

    RadiologyRequest radiologyRequest = new RadiologyRequest();

    radiologyRequest.setPatient(patient);
    radiologyRequest.setDoctor(doctor);
    radiologyRequest.setRequestDate(request.getRequestDate());
    radiologyRequest.setStatus(
            request.getStatus() != null
                    ? request.getStatus()
                    : RadiologyRequestStatus.REQUESTED
    );
    radiologyRequest.setNotes(request.getNotes());
    RadiologyRequest savedRadiologyRequest = radiologyRequestRepository.save(radiologyRequest);
    return new  RadiologyRequestResponseDTO(
            savedRadiologyRequest.getId(),
            savedRadiologyRequest.getPatient().getId(),
            savedRadiologyRequest.getDoctor().getId(),
            savedRadiologyRequest.getRequestDate(),
            savedRadiologyRequest.getStatus(),
            savedRadiologyRequest.getNotes()

    );
  }
  public RadiologyRequestResponseDTO getById(int id){
    RadiologyRequest radiologyRequest = radiologyRequestRepository.findById(id)
            .orElseThrow(()->new IllegalArgumentException("Radiology Request Not Found"));

 return new  RadiologyRequestResponseDTO(
         radiologyRequest.getId(),
         radiologyRequest.getPatient().getId(),
         radiologyRequest.getDoctor().getId(),
         radiologyRequest.getRequestDate(),
         radiologyRequest.getStatus(),
         radiologyRequest.getNotes()

 );
}
public List<RadiologyRequestResponseDTO> getAll(){
    List<RadiologyRequest> radiologyRequests = radiologyRequestRepository.findAll();
    return  radiologyRequests.stream()
            .map(radiologyRequest -> new RadiologyRequestResponseDTO(
                    radiologyRequest.getId(),
                    radiologyRequest.getPatient().getId(),
                    radiologyRequest.getDoctor().getId(),
                    radiologyRequest.getRequestDate(),
                    radiologyRequest.getStatus(),
                    radiologyRequest.getNotes()
            ))
            .toList();
}
public RadiologyRequestResponseDTO update(int id, RadiologyRequestRequestDTO request){
    RadiologyRequest radiologyRequest = radiologyRequestRepository.findById(id)
            .orElseThrow(()->new IllegalArgumentException("Radiology Request Not Found"));
    Patient patient =  patientRepository.findById(request.getPatientId())
            .orElseThrow(()->new IllegalArgumentException("Patient Not Found"));
    Doctor doctor = doctorRepository.findById(request.getDoctorId())
            .orElseThrow(()->new IllegalArgumentException("Doctor Not Found"));

    radiologyRequest.setPatient(patient);
    radiologyRequest.setDoctor(doctor);
    radiologyRequest.setRequestDate(request.getRequestDate());
    radiologyRequest.setStatus(
            request.getStatus() != null
                    ? request.getStatus()
                    : radiologyRequest.getStatus()
    );
    radiologyRequest.setNotes(request.getNotes());

    RadiologyRequest updatedRadiologyRequest = radiologyRequestRepository.save(radiologyRequest);

    return new  RadiologyRequestResponseDTO(
            updatedRadiologyRequest.getId(),
            updatedRadiologyRequest.getPatient().getId(),
            updatedRadiologyRequest.getDoctor().getId(),
            updatedRadiologyRequest.getRequestDate(),
            updatedRadiologyRequest.getStatus(),
            updatedRadiologyRequest.getNotes()
    );


}
public void delete(int id){
    RadiologyRequest radiologyRequest = radiologyRequestRepository.findById(id)
            .orElseThrow(()->new IllegalArgumentException("Radiology Request Not Found"));
    radiologyRequestRepository.delete(radiologyRequest);
}

}
