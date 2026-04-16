package com.aviajaba.service;

import com.aviajaba.model.Airplane;
import com.aviajaba.repository.AirplaneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AirplaneService {

    private final AirplaneRepository repository;

    public AirplaneService(AirplaneRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Airplane> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Airplane findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid airplane Id:" + id));
    }

    @Transactional
    public Airplane save(Airplane airplane) {
        return repository.save(airplane);
    }

    @Transactional
    public void fly(Long id, double km) {
        Airplane airplane = findById(id);
        airplane.fly(km);
        repository.save(airplane);
    }

    @Transactional
    public void refuel(Long id, double amount) {
        Airplane airplane = findById(id);
        airplane.refuel(amount);
        repository.save(airplane);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
