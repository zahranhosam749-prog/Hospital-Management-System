package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BedRepository extends JpaRepository<Bed,Integer> {

    boolean existsByRoomIdAndBedNumber(Integer roomId, String bedNumber);
}
