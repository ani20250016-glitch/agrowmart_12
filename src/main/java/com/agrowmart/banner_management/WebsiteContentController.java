package com.agrowmart.banner_management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/website-content")
public class WebsiteContentController {

    private final WebsiteContentService service;

    @Autowired
    public WebsiteContentController(WebsiteContentService service) {
        this.service = service;
    }

    @PostMapping("/save")
    public ResponseEntity<WebsiteContent> save(@RequestBody WebsiteContentRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<WebsiteContent> update(@PathVariable Long id, @RequestBody WebsiteContentRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/remove/{id}")
    public ResponseEntity<String> remove(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Content deleted successfully. ID: " + id);
    }

    @PostMapping("/views/{id}")
    public ResponseEntity<Void> incrementViews(@PathVariable Long id) {
        service.incrementViews(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/get-all/{type}")
    public ResponseEntity<List<WebsiteContent>> fetchByType(
            @PathVariable("type") ContentType type
    ) {
        return ResponseEntity.ok(service.getByType(type));
    }

    @GetMapping("/get-all/{type}/{status}")
    public ResponseEntity<List<WebsiteContent>> fetchByTypeAndStatus(
            @PathVariable("type") ContentType type,
            @PathVariable("status") String status
    ) {
        return ResponseEntity.ok(service.getByTypeAndStatus(type, status));
    }
}