package com.example.demo.service;

import com.example.demo.dto.UserSummaryDTO;
import com.example.demo.entity.Users;
import com.example.demo.entity.enums.Role;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository usersRepository;

    /**
     * Fetch filtered users
     * Only accessible by ADMINs
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserSummaryDTO> fetchFilteredUsers(
            Users currentUser,
            String status,
            String tierName,
            String levelName,
            String searchTerm,
            String sortBy,
            String direction
    ) {
        // Logic remains unchanged
        List<UserSummaryDTO> result = usersRepository.findAll().stream()
                .filter(user -> status == null || user.getStatus().equalsIgnoreCase(status))
                .filter(user -> tierName == null || (user.getTier() != null && user.getTier().getName().equalsIgnoreCase(tierName)))
                .filter(user -> levelName == null || (
                        user.getLevel() != null &&
                        (user.getLevel().getLevelNumber().toString().equalsIgnoreCase(levelName) ||
                                user.getLevel().getTier().getName().equalsIgnoreCase(levelName))
                ))
                .filter(user -> searchTerm == null || (
                        user.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        user.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        user.getPhoneNumber().contains(searchTerm)
                ))
                .map(user -> {
                    String levelLabel = (user.getLevel() != null) ? "Level " + user.getLevel().getLevelNumber() : "N/A";
                    String tierLabel = (user.getTier() != null) ? user.getTier().getName() : "N/A";
                    return new UserSummaryDTO(
                            user.getName(),
                            levelLabel,
                            tierLabel,
                            user.getReferralCount(),
                            user.getStatus()
                    );
                })
                .collect(Collectors.toList());

        // Sorting logic remains unchanged
        Comparator<UserSummaryDTO> comparator;
        switch (sortBy.toLowerCase()) {
            case "referralcount":
                comparator = Comparator.comparingInt(UserSummaryDTO::getReferralCount);
                break;
            case "status":
                comparator = Comparator.comparing(UserSummaryDTO::getStatus, String.CASE_INSENSITIVE_ORDER);
                break;
            case "levelname":
                comparator = Comparator.comparing(UserSummaryDTO::getLevelName, String.CASE_INSENSITIVE_ORDER);
                break;
            case "tiername":
                comparator = Comparator.comparing(UserSummaryDTO::getTierName, String.CASE_INSENSITIVE_ORDER);
                break;
            default:
                comparator = Comparator.comparing(UserSummaryDTO::getName, String.CASE_INSENSITIVE_ORDER);
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }

        result.sort(comparator);
        return result;
    }
    
    // ✅ Add this method to get Users by ID
    public Users getUserById(Long userId) {
        return usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }
}
