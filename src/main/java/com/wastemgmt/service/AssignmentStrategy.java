package com.wastemgmt.service;

import com.wastemgmt.model.Area;
import com.wastemgmt.model.User;

import java.util.Optional;

/**
 * How the system chooses a collector for a new request.
 * PickupService only knows this interface, so a new rule can be added
 * without changing PickupService.
 */
public interface AssignmentStrategy {

    Optional<User> selectCollector(Area area);
}
