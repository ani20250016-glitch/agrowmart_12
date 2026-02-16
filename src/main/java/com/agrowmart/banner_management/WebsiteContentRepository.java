package com.agrowmart.banner_management;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WebsiteContentRepository extends JpaRepository<WebsiteContent, Long> {
    List<WebsiteContent> findByType(ContentType type);
    List<WebsiteContent> findByTypeAndStatus(ContentType type, String status);
}