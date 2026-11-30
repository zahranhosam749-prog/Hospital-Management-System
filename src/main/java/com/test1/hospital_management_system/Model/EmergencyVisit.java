
package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_visits")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmergencyVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "triage_level", nullable = false)
    private EmergencyTriageLevel triageLevel;

    @Column(name = "chief_complaint", nullable = false, length = 500)
    private String chiefComplaint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmergencyVisitStatus status;

    @Column(length = 1000)
    private String notes;

    @PrePersist
    public void prePersist() {
        if (arrivalTime == null) {
            arrivalTime = LocalDateTime.now();
        }

        if (status == null) {
            status = EmergencyVisitStatus.WAITING;
        }
    }
}
