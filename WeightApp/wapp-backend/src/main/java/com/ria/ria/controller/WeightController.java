package com.ria.ria.controller;

import com.ria.ria.dto.WeightRequest;
import com.ria.ria.dto.WeightResponse;
import com.ria.ria.services.WeightService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weights")
public class WeightController {

    private final WeightService weightService;

    public WeightController(WeightService weightService) {
        this.weightService = weightService;
    }

    @GetMapping
    public List<WeightResponse> findAll(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return weightService.findByUserId(userId);
        }
        return weightService.findAll();
    }

    @GetMapping("/{id}")
    public WeightResponse findById(@PathVariable Long id) {
        return weightService.findById(id);
    }

    @PostMapping
    public ResponseEntity<WeightResponse> create(@Valid @RequestBody WeightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(weightService.create(request));
    }

    @PutMapping("/{id}")
    public WeightResponse update(@PathVariable Long id, @Valid @RequestBody WeightRequest request) {
        return weightService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        weightService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
