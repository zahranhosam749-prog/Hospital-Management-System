package com.test1.hospital_management_system.Model;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name = "doctors")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false,length = 100)
    private String name;
    @Column(nullable = false, unique = true, length = 150)
    private String email;
    @Column(length = 20)
    private String phone;
    @Column(nullable = false, length = 100)
    private String specialization;
    @Column(name = "license_number", nullable = false, unique = true, length = 100)
    private String licenseNumber;
    private Integer yearsOfExperience;

    @ManyToOne
    @JoinColumn(name = "department_id",nullable = false)
    private Department department;

    @OneToOne
    @JoinColumn(name = "user_id",unique = true)
    private User user;
}
