package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.RadiologyRequestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  RadiologyRequestItemRepository  extends JpaRepository<RadiologyRequestItem,Integer> {
}
