package com.agrowmart.banner_management;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WebsiteContentRepository extends JpaRepository<WebsiteContent, Long> {
    List<WebsiteContent> findByType(ContentType type);
    List<WebsiteContent> findByTypeAndStatus(ContentType type, String status);
    
    @Query("SELECT w FROM WebsiteContent w WHERE w.type = :type " +
    	       "AND w.status = 'Live' " +
    	       "AND (w.targetPlatform = 'Vendor App' OR w.targetPlatform = 'Both') " +
    	       "AND (w.startDate IS NULL OR w.startDate <= :today) " +
    	       "AND (w.endDate IS NULL OR w.endDate >= :today) " +
    	       "ORDER BY w.priority DESC") // Priority nusar banners dakhva
    	List<WebsiteContent> findActiveContentForVendor(
    	    @Param("type") ContentType type, 
    	    @Param("today") java.time.LocalDate today
    	);
}