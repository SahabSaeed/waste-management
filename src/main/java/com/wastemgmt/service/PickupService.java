package com.wastemgmt.service;

import com.wastemgmt.dto.PickupRequestForm;
import com.wastemgmt.exception.PickupNotFoundException;
import com.wastemgmt.model.Area;
import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.AreaRepository;
import com.wastemgmt.repository.PickupRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PickupService {

    private final PickupRequestRepository pickupRequestRepository;
    private final UserService userService;
    private final AssignmentStrategy assignmentStrategy;
    private final RewardService rewardService;
    private final AreaRepository areaRepository;

    public PickupService(PickupRequestRepository pickupRequestRepository,
                         UserService userService,
                         AssignmentStrategy assignmentStrategy,
                         RewardService rewardService,
                         AreaRepository areaRepository) {
        this.pickupRequestRepository = pickupRequestRepository;
        this.userService = userService;
        this.assignmentStrategy = assignmentStrategy;
        this.rewardService = rewardService;
        this.areaRepository = areaRepository;
    }

    // ---------- Feature 1: citizen side ----------

    @Transactional
    public PickupRequest createRequest(String citizenEmail, PickupRequestForm form) {
        User citizen = userService.getByEmail(citizenEmail);

        Area area = areaRepository.findById(form.getAreaId())
                .orElseThrow(() -> new IllegalArgumentException("Selected area does not exist"));
        if (!area.getCity().getId().equals(citizen.getArea().getCity().getId())) {
            throw new IllegalArgumentException("Please choose an area inside your own city");
        }

        PickupRequest request = new PickupRequest(
                citizen,
                area,
                form.getWasteType(),
                form.getTimeSlot(),
                form.getScheduledDate(),
                form.getAddress().trim(),
                form.getLatitude(),
                form.getLongitude());

        // Feature 3: suggest the least busy collector of the area (every collector of the area can still accept).
        assignmentStrategy.selectCollector(area).ifPresent(request::suggestCollector);

        return pickupRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<PickupRequest> getCitizenRequests(String citizenEmail) {
        User citizen = userService.getByEmail(citizenEmail);
        return pickupRequestRepository.findByCitizenOrderByCreatedAtDesc(citizen);
    }

    // ---------- Feature 3: collector side ----------

    @Transactional(readOnly = true)
    public List<PickupRequest> getOpenRequestsForCollector(String collectorEmail) {
        User collector = userService.getByEmail(collectorEmail);
        return pickupRequestRepository.findOpenForCollector(
                collector, collector.getArea(), PickupStatus.PENDING, PickupStatus.ACCEPTED);
    }

    @Transactional(readOnly = true)
    public List<PickupRequest> getCompletedForCollector(String collectorEmail) {
        User collector = userService.getByEmail(collectorEmail);
        return pickupRequestRepository.findByAssignedCollectorAndStatusOrderByCompletedAtDesc(
                collector, PickupStatus.COLLECTED);
    }

    /** First collector of the area to accept a pending request gets it. */
    @Transactional
    public void acceptRequest(Long requestId, String collectorEmail) {
        PickupRequest request = findRequest(requestId);
        User collector = userService.getByEmail(collectorEmail);

        if (request.getStatus() != PickupStatus.PENDING) {
            User current = request.getAssignedCollector();
            boolean mine = current != null && current.getId().equals(collector.getId());
            throw new IllegalStateException(mine
                    ? "You have already accepted this request"
                    : "This request has already been accepted by another collector");
        }
        if (!request.getArea().getId().equals(collector.getArea().getId())) {
            throw new IllegalStateException("This request is not in your area");
        }

        request.accept(collector);
        pickupRequestRepository.save(request);
    }

    @Transactional
    public void completeRequest(Long requestId, String collectorEmail, double weightKg) {
        PickupRequest request = findRequest(requestId);
        User collector = userService.getByEmail(collectorEmail);

        User assigned = request.getAssignedCollector();
        if (assigned == null || !assigned.getId().equals(collector.getId())) {
            throw new IllegalStateException("You can only complete requests you have accepted");
        }

        request.markCollected(weightKg);
        pickupRequestRepository.save(request);

        // Feature 5: the citizen earns points once the pickup is collected.
        rewardService.awardForPickup(request);
    }

    private PickupRequest findRequest(Long id) {
        return pickupRequestRepository.findById(id).orElseThrow(() -> new PickupNotFoundException(id));
    }
}
