package com.aviajaba.service;

import com.aviajaba.model.Manufacturer;
import com.aviajaba.repository.ManufacturerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManufacturerService {
    
    private final ManufacturerRepository repository;

    public ManufacturerService(ManufacturerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Manufacturer> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Manufacturer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid manufacturer Id:" + id));
    }
}
