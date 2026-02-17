package com.agrowmart.banner_management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class WebsiteContentServiceImpl implements WebsiteContentService {

    private final WebsiteContentRepository repository;

    @Autowired
    public WebsiteContentServiceImpl(WebsiteContentRepository repository) {
        this.repository = repository;
    }

    @Override
    public WebsiteContent create(WebsiteContentRequest req) {
        WebsiteContent content = new WebsiteContent();
        mapRequestToEntity(req, content);
        return repository.save(content);
    }

    @Override
    public WebsiteContent update(Long id, WebsiteContentRequest req) {
        WebsiteContent content = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + id));

        mapRequestToEntity(req, content);
        return repository.save(content);
    }

    private void mapRequestToEntity(WebsiteContentRequest req, WebsiteContent content) {
        content.setTitle(req.getTitle());
        content.setSubtitle(req.getSubtitle());
        content.setType(req.getType());
        content.setStatus(req.getStatus());
        content.setImageUrl(req.getImageUrl());
        content.setVideoUrl(req.getVideoUrl());

        content.setTargetPlatform(req.getTargetPlatform());
        content.setTargetAudience(req.getTargetAudience());
        content.setPriority(req.getPriority());
        content.setStartDate(req.getStartDate());
        content.setEndDate(req.getEndDate());
        content.setLinkUrl(req.getLinkUrl());
        content.setAuthor(req.getAuthor());
    }

    @Override
    public List<WebsiteContent> getByType(ContentType type) {
        return repository.findByType(type);
    }

    @Override
    public List<WebsiteContent> getByTypeAndStatus(ContentType type, String status) {
        return repository.findByTypeAndStatus(type, status);
    }
    
    

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Content not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public void incrementViews(Long id) {
        WebsiteContent content = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found: " + id));
        content.setViews(content.getViews() + 1);
        repository.save(content);
    }
    
    @Override
    public List<WebsiteContent> getActiveBannersForVendor() {
        // Repository madhun active content find kara
        return repository.findActiveContentForVendor(ContentType.BANNER, LocalDate.now());
    }
//
//	@Override
//	public List<WebsiteContent> getActiveBannersForVendor1() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//    
    
    
    
}