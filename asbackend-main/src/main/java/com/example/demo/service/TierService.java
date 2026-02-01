package com.example.demo.service;

import com.example.demo.dto.TierDTO;
import com.example.demo.entity.Tier;
import com.example.demo.repository.TierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TierService {

    private final TierRepository tierRepository;

    public TierDTO createTier(TierDTO dto) {
        Tier tier = Tier.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        return toDTO(tierRepository.save(tier));
    }

    public List<TierDTO> getAllTiers() {
        return tierRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public TierDTO getTier(Long id) {
        return tierRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Tier not found"));
    }

    public TierDTO updateTier(Long id, TierDTO dto) {
        Tier tier = tierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tier not found"));
        tier.setName(dto.getName());
        tier.setDescription(dto.getDescription());
        return toDTO(tierRepository.save(tier));
    }

    public void deleteTier(Long id) {
        tierRepository.deleteById(id);
    }

    private TierDTO toDTO(Tier tier) {
        return TierDTO.builder()
                .id(tier.getTierId())
                .name(tier.getName())
                .description(tier.getDescription())
                .build();
    }
}
