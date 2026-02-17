package com.agrowmart.banner_management;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vendor/content") // Path badalla
public class VendorContentController {

    private final WebsiteContentService service;

    public VendorContentController(WebsiteContentService service) {
        this.service = service;
    }

    @GetMapping("/banners")
    public List<WebsiteContent> getBanners() {
        return service.getActiveBannersForVendor();
    }
}