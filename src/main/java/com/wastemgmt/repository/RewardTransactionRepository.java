package com.wastemgmt.repository;

import com.wastemgmt.model.PickupRequest;
import com.wastemgmt.model.RewardTransaction;
import com.wastemgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RewardTransactionRepository extends JpaRepository<RewardTransaction, Long> {

    List<RewardTransaction> findByUserOrderByCreatedAtDesc(User user);

    boolean existsByPickupRequest(PickupRequest pickupRequest);

    @Query("select coalesce(sum(t.points), 0L) from RewardTransaction t where t.user = :user")
    long totalPoints(@Param("user") User user);
}
