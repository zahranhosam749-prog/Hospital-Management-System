
package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "discharges")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Discharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "admission_id", nullable = false, unique = true)
    private Admission admission;

    @Column(name = "discharge_date", nullable = false)
    private LocalDateTime dischargeDate;

    @Column(name = "discharge_reason", nullable = false, length = 255)
    private String dischargeReason;

    @Column(name = "condition_at_discharge", length = 500)
    private String conditionAtDischarge;

    @Column(length = 1000)
    private String notes;
}
