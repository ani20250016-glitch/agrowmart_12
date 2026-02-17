package com.agrowmart.banner_management;

import java.util.List;

public interface WebsiteContentService {
    WebsiteContent create(WebsiteContentRequest req);
    WebsiteContent update(Long id, WebsiteContentRequest req);
    
    List<WebsiteContent> getActiveBannersForVendor();
    List<WebsiteContent> getByType(ContentType type);
    List<WebsiteContent> getByTypeAndStatus(ContentType type, String status);
    void delete(Long id);
    void incrementViews(Long id);
	//List<WebsiteContent> getActiveBannersForVendor1();
   
    
    
}