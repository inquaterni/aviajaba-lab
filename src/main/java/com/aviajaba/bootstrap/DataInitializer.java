package com.aviajaba.bootstrap;

import com.aviajaba.model.Manufacturer;
import com.aviajaba.repository.ManufacturerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {
    
    private final ManufacturerRepository repository;

    public DataInitializer(ManufacturerRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void initData() {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new Manufacturer("Boeing", "USA"),
                new Manufacturer("Airbus", "France"),
                new Manufacturer("Antonov", "Ukraine"),
                new Manufacturer("Embraer", "Brazil")
            ));
        }
    }
}
