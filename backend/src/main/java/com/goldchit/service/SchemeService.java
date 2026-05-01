package com.goldchit.service;

import com.goldchit.model.Scheme;
import com.goldchit.repository.SchemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SchemeService {

    @Autowired
    private SchemeRepository schemeRepository;

    public List<Scheme> getAllSchemes() {
        return schemeRepository.findAll();
    }

    public List<Scheme> getActiveSchemes() {
        return schemeRepository.findByStatus("Active");
    }

    public Optional<Scheme> getSchemeById(String id) {
        return schemeRepository.findById(id);
    }

    public Scheme createScheme(Scheme scheme) {
        return schemeRepository.save(scheme);
    }

    public Scheme updateScheme(Scheme scheme) {
        return schemeRepository.save(scheme);
    }

    public void deleteScheme(String id) {
        schemeRepository.deleteById(id);
    }

    public Scheme activateDeactivate(String id, String status, String reason) {
        Optional<Scheme> optScheme = schemeRepository.findById(id);
        if (optScheme.isPresent()) {
            Scheme scheme = optScheme.get();
            scheme.setStatus(status);
            scheme.setReason(reason);
            return schemeRepository.save(scheme);
        }
        throw new RuntimeException("Scheme not found: " + id);
    }
}
