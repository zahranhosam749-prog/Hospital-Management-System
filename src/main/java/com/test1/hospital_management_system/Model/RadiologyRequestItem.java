package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "radiology_request_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RadiologyRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "radiology_request_id", nullable = false)
    private RadiologyRequest radiologyRequest;

    @ManyToOne
    @JoinColumn(name = "radiology_test_id", nullable = false)
    private RadiologyTest radiologyTest;
}
