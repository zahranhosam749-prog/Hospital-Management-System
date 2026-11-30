
package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "radiology_results")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RadiologyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "radiology_request_item_id", nullable = false)
    private RadiologyRequestItem radiologyRequestItem;

    @Column(columnDefinition = "TEXT")
    private String report;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "result_date", insertable = false, updatable = false)
    private LocalDateTime resultDate;

    @Column(length = 500)
    private String notes;
}
