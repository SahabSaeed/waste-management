package com.wastemgmt.repository;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.PickupStatus;
import com.wastemgmt.model.User;
import com.wastemgmt.model.WasteType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PickupRequestRepository extends JpaRepository<PickupRequest, Long> {

    List<PickupRequest> findByCitizenOrderByCreatedAtDesc(User citizen);

    /**
     * What a collector sees: every pending request of the collector's area (anyone can take it),
     * plus the requests this collector has already accepted.
     */
    @Query("""
            select r from PickupRequest r
            where (r.status = :pending and r.area = :area)
               or (r.status = :accepted and r.assignedCollector = :collector)
            order by r.scheduledDate asc, r.createdAt asc
            """)
    List<PickupRequest> findOpenForCollector(@Param("collector") User collector,
                                             @Param("area") Area area,
                                             @Param("pending") PickupStatus pending,
                                             @Param("accepted") PickupStatus accepted);

    List<PickupRequest> findByAssignedCollectorAndStatusOrderByCompletedAtDesc(User collector,
                                                                               PickupStatus status);

    long countByAssignedCollectorAndStatusIn(User collector, Collection<PickupStatus> statuses);

    long countByStatus(PickupStatus status);

    List<PickupRequest> findByStatusAndWasteType(PickupStatus status, WasteType wasteType);

    /** Rows of [area id, waste type, total kg] for requests in the given status. */
    @Query("""
            select r.area.id, r.wasteType, sum(r.weightKg)
            from PickupRequest r
            where r.status = :status
            group by r.area.id, r.wasteType
            """)
    List<Object[]> sumWeightByAreaAndType(@Param("status") PickupStatus status);
}
