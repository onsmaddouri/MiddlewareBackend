package com.bezkoder.springjwt.controllers;

import com.bezkoder.springjwt.models.ApplicationOpenSource;
import com.bezkoder.springjwt.service.ApplicationOpenSourceServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications-open-source")
@CrossOrigin(origins = "http://localhost:4200")
public class ApplicationOpenSourceController {

    @Autowired
    private ApplicationOpenSourceServiceImpl applicationOpenSourceService;

    @PostMapping
    public ApplicationOpenSource saveApplicationOpenSource(@RequestBody ApplicationOpenSource applicationOpenSource) {
        return applicationOpenSourceService.saveApplicationOpenSource(applicationOpenSource);
    }

    @GetMapping
    public List<ApplicationOpenSource> getAllApplicationOpenSources() {
        return applicationOpenSourceService.getAllApplicationOpenSources();
    }

    @GetMapping("/{id}")
    public ApplicationOpenSource getApplicationOpenSourceById(@PathVariable Long id) {
        return applicationOpenSourceService.getApplicationOpenSourceById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteApplicationOpenSource(@PathVariable Long id) {
        applicationOpenSourceService.deleteApplicationOpenSource(id);
    }

    @PutMapping("/{id}")
    public ApplicationOpenSource updateApplicationOpenSource(@PathVariable Long id, @RequestBody ApplicationOpenSource applicationOpenSourceDetails) {
        return applicationOpenSourceService.updateApplicationOpenSource(id, applicationOpenSourceDetails);
    }

    @GetMapping("/count")
    public long countAllApplicationOpenSources() {
        return applicationOpenSourceService.countAllApplicationOpenSources();
    }
}
