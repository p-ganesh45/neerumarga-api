
package com.neerumarga.neerumarga_api.config;

import com.neerumarga.neerumarga_api.entity.SystemControl;
import com.neerumarga.neerumarga_api.repository.SystemControlRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SystemControlInitializer implements CommandLineRunner {

    private final SystemControlRepository systemControlRepository;

    public SystemControlInitializer(
            SystemControlRepository systemControlRepository) {

        this.systemControlRepository = systemControlRepository;
    }

    @Override
    public void run(String... args) {

        if (!systemControlRepository.existsById(1L)) {

            SystemControl systemControl = new SystemControl(1L);

            systemControlRepository.save(systemControl);

            System.out.println(
                    "SystemControl record initialized successfully");
        }
    }
}
