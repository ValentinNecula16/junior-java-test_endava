package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.web.dto.InsurancePolicyDto;
import com.example.carins.web.dto.InsurancePolicyResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insurancepolicies")
public class InsurancePolicyController {

    private final InsurancePolicyRepository policyRepo;
    private final CarRepository carRepo;

    public InsurancePolicyController(InsurancePolicyRepository policyRepo, CarRepository carRepo) {
        this.policyRepo = policyRepo;
        this.carRepo = carRepo;
    }


    @PostMapping
    public ResponseEntity<?> createPolicy(@Valid @RequestBody InsurancePolicyDto dto) {
        if (dto.endDate() == null) {
            return ResponseEntity.badRequest().body("End date is required");
        }

        Car car = carRepo.findById(dto.carId()).orElse(null);
        if (car == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Car with id " + dto.carId() + " not found");
        }

        InsurancePolicy policy = new InsurancePolicy(
                car,
                dto.provider(),
                dto.startDate(),
                dto.endDate()
        );

        InsurancePolicy saved = policyRepo.save(policy);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updatePolicy(@PathVariable Long id, @Valid @RequestBody InsurancePolicyDto dto) {
        if (dto.endDate() == null) {
            return ResponseEntity.badRequest().body("End date is required");
        }

        InsurancePolicy existing = policyRepo.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Policy not found with id " + id);
        }

        Car car = carRepo.findById(dto.carId()).orElse(null);
        if (car == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Car with id " + dto.carId() + " not found");
        }

        existing.setCar(car);
        existing.setProvider(dto.provider());
        existing.setStartDate(dto.startDate());
        existing.setEndDate(dto.endDate());

        InsurancePolicy updated = policyRepo.save(existing);
        return ResponseEntity.ok(toDto(updated));
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getPolicy(@PathVariable Long id) {
        InsurancePolicy policy = policyRepo.findById(id).orElse(null);
        if (policy == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Policy not found with id " + id);
        }
        return ResponseEntity.ok(toDto(policy));
    }


    private InsurancePolicyResponse toDto(InsurancePolicy p) {
        return new InsurancePolicyResponse(
                p.getId(),
                p.getCar().getId(),
                p.getProvider(),
                p.getStartDate(),
                p.getEndDate()
        );
    }
}
