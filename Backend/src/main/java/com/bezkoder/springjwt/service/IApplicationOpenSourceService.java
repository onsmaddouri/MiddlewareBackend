package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.ApplicationOpenSource;
import java.util.List;

public interface IApplicationOpenSourceService {
    ApplicationOpenSource saveApplicationOpenSource(ApplicationOpenSource applicationOpenSource);
    List<ApplicationOpenSource> getAllApplicationOpenSources();
    ApplicationOpenSource getApplicationOpenSourceById(Long id);
    void deleteApplicationOpenSource(Long id);
    ApplicationOpenSource updateApplicationOpenSource(Long id, ApplicationOpenSource applicationOpenSourceDetails);
    long countAllApplicationOpenSources();
}


