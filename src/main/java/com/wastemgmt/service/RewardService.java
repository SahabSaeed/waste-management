package com.wastemgmt.service;

import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.RewardTransaction;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.RewardTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RewardService {

    /** Points rule: a fixed amount per completed pickup plus points for every kg. */
    static final int BASE_POINTS = 10;
    static final int POINTS_PER_KG = 2;

    private final RewardTransactionRepository rewardRepository;
    private final UserService userService;

    public RewardService(RewardTransactionRepository rewardRepository, UserService userService) {
        this.rewardRepository = rewardRepository;
        this.userService = userService;
    }

    @Transactional
    public void awardForPickup(PickupRequest request) {
        if (request.getStatus() != PickupStatus.COLLECTED || request.getWeightKg() == null) {
            throw new IllegalStateException("Points are only given for collected pickups");
        }
        if (rewardRepository.existsByPickupRequest(request)) {
            return; // never reward the same pickup twice
        }

        int points = BASE_POINTS + (int) Math.round(request.getWeightKg() * POINTS_PER_KG);
        String reason = "Completed " + request.getWasteType().getDisplayName()
                + " pickup (" + request.getWeightKg() + " kg)";
        rewardRepository.save(new RewardTransaction(request.getCitizen(), request, points, reason));
    }

    @Transactional(readOnly = true)
    public long getTotalPoints(String email) {
        User user = userService.getByEmail(email);
        return rewardRepository.totalPoints(user);
    }

    @Transactional(readOnly = true)
    public List<RewardTransaction> getHistory(String email) {
        User user = userService.getByEmail(email);
        return rewardRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
