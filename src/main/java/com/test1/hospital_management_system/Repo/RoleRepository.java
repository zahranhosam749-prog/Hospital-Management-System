package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository  extends JpaRepository<Role,Integer> {
    Optional<Role> findByName(String name);

}
