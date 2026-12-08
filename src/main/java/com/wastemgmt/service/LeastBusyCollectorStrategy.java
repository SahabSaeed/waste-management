package com.wastemgmt.service;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.Role;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.PickupRequestRepository;
import com.wastemgmt.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Picks the collector in the area who currently has the fewest open requests. */
@Component
public class LeastBusyCollectorStrategy implements AssignmentStrategy {

    private static final List<PickupStatus> OPEN = List.of(PickupStatus.PENDING, PickupStatus.ACCEPTED);

    private final UserRepository userRepository;
    private final PickupRequestRepository pickupRequestRepository;

    public LeastBusyCollectorStrategy(UserRepository userRepository,
                                      PickupRequestRepository pickupRequestRepository) {
        this.userRepository = userRepository;
        this.pickupRequestRepository = pickupRequestRepository;
    }

    @Override
    public Optional<User> selectCollector(Area area) {
        return userRepository.findByRoleAndArea(Role.COLLECTOR, area).stream()
                .min(Comparator.comparingLong(
                        collector -> pickupRequestRepository.countByAssignedCollectorAndStatusIn(collector, OPEN)));
    }
}
