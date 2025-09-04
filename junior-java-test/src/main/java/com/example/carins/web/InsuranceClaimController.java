package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.InsuranceClaim;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsuranceClaimRepository;
import com.example.carins.web.dto.InsuranceClaimDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cars")
public class InsuranceClaimController {

    private final CarRepository carRepo;
    private final InsuranceClaimRepository claimRepo;

    public InsuranceClaimController(CarRepository carRepo, InsuranceClaimRepository claimRepo) {
        this.carRepo = carRepo;
        this.claimRepo = claimRepo;
    }


    @PostMapping("/{carId}/claims")
    public ResponseEntity<?> createClaim(@PathVariable Long carId,
                                         @Valid @RequestBody InsuranceClaimDto dto) {
        Car car = carRepo.findById(carId)
                .orElseThrow(() -> new RuntimeException("Car not found with id " + carId));

        InsuranceClaim claim = new InsuranceClaim(
                car,
                dto.claimDate(),
                dto.description(),
                dto.amount()
        );

        InsuranceClaim saved = claimRepo.save(claim);


        return ResponseEntity.created(
                        URI.create("/api/cars/" + carId + "/claims/" + saved.getId()))
                .body(toDto(saved));
    }


    @GetMapping("/{carId}/history")
    public ResponseEntity<?> getCarHistory(@PathVariable Long carId) {
        if (!carRepo.existsById(carId)) {
            return ResponseEntity.notFound().build();
        }

        List<InsuranceClaim> claims = claimRepo.findByCarIdOrderByClaimDateAsc(carId);
        List<InsuranceClaimDto> dtoList = claims.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtoList);
    }

    private InsuranceClaimDto toDto(InsuranceClaim claim) {
        return new InsuranceClaimDto(
                claim.getClaimDate(),
                claim.getDescription(),
                claim.getAmount()
        );
    }
}
