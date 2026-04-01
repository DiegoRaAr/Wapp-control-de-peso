package com.ria.ria.services;

import com.ria.ria.dto.WeightRequest;
import com.ria.ria.dto.WeightResponse;
import com.ria.ria.entities.UserEntity;
import com.ria.ria.entities.WeightEntity;
import com.ria.ria.repository.UserRepository;
import com.ria.ria.repository.WeightRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WeightService {

    private final WeightRepository weightRepository;
    private final UserRepository userRepository;

    public WeightService(WeightRepository weightRepository, UserRepository userRepository) {
        this.weightRepository = weightRepository;
        this.userRepository = userRepository;
    }

    public List<WeightResponse> findAll() {
        return weightRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<WeightResponse> findByUserId(Long userId) {
        return weightRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public WeightResponse findById(Long id) {
        return toResponse(getWeightOrThrow(id));
    }

    public WeightResponse create(WeightRequest request) {
        UserEntity user = getUserOrThrow(request.userId());

        WeightEntity weight = weightRepository.findByUserIdAndDate(request.userId(), request.date())
                .orElseGet(() -> {
                    WeightEntity newWeight = new WeightEntity();
                    newWeight.setUser(user);
                    newWeight.setDate(request.date());
                    return newWeight;
                });

        weight.setWeight(request.weight());

        user.setWeight(request.weight());
        userRepository.save(user);

        return toResponse(weightRepository.save(weight));
    }

    public WeightResponse update(Long id, WeightRequest request) {
        WeightEntity weight = getWeightOrThrow(id);
        UserEntity user = getUserOrThrow(request.userId());

        weight.setWeight(request.weight());
        weight.setDate(request.date());
        weight.setUser(user);

        user.setWeight(request.weight());
        userRepository.save(user);

        return toResponse(weightRepository.save(weight));
    }

    public void delete(Long id) {
        WeightEntity weight = getWeightOrThrow(id);
        weightRepository.delete(weight);
    }

    private UserEntity getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private WeightEntity getWeightOrThrow(Long id) {
        return weightRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Peso no encontrado"));
    }

    private WeightResponse toResponse(WeightEntity weight) {
        return new WeightResponse(
                weight.getId(),
                weight.getWeight(),
                weight.getDate(),
                weight.getUser().getId()
        );
    }
}
