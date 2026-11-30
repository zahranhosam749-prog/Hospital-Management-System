
package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "lab_results")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "lab_request_item_id", nullable = false)
    private LabRequestItem labRequestItem;

    @Column(name = "result_value", nullable = false, length = 500)
    private String resultValue;

    @Column(name = "reference_range", length = 255)
    private String referenceRange;

    @Column(name = "result_date", nullable = false)
    private LocalDateTime resultDate;

    @Column(length = 500)
    private String notes;

    @PrePersist
    public void prePersist() {
        if (resultDate == null) {
            resultDate = LocalDateTime.now();
        }
    }
}
