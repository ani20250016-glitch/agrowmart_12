package com.agrowmart.repository;

import com.agrowmart.entity.FarmerProduct;
import com.agrowmart.entity.AgriProduct.BaseAgriProduct.ApprovalStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FarmerProductRepository extends JpaRepository<FarmerProduct, Long> {

    Page<FarmerProduct> findByFarmerId(Long farmerId, Pageable pageable);

    @Query("SELECT MAX(p.serialNo) FROM FarmerProduct p WHERE p.farmerId = :farmerId")
    Long findMaxSerialNoByFarmerId(@Param("farmerId") Long farmerId);

    Page<FarmerProduct> findByApprovalStatus(ApprovalStatus status, Pageable pageable);
}