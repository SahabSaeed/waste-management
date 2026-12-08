# Design notes for the UML diagrams (Phase 2)

Everything below matches the code in this repository, so the diagrams stay consistent with the implementation.

## Actors
- **Citizen**, **Collector**, **Admin** (all log in with email and password; the role decides the dashboard).

## Use cases (one per main feature, plus authentication)
| # | Use case | Actor | Short flow |
|---|---|---|---|
| UC0 | Register / Login | All | Register with role, city and area; login; redirected by role |
| UC1 | Schedule pickup | Citizen | Choose waste type, date, time slot, address; request is saved as PENDING and the least busy collector of the area is only suggested (every collector of the area sees it) |
| UC2 | Search classification guide | Citizen | Search an item (or identify it with the webcam using an in-browser AI model); see bin, recyclable flag, approximate rate, tip |
| UC3 | Handle pickup | Collector | See pending requests of the area (first collector to accept gets it) and own accepted ones; Accept; enter weight; mark Collected |
| UC4 | View energy potential | Citizen, Collector, Admin | See estimated biogas, electricity and CO2 savings (area-wise, month-wise) and nearby facilities; Admin edits conversion factors |
| UC5 | Rewards, dumping reports and analytics | Citizen, Admin | Citizen earns points per collected pickup and reports illegal dumping on a map; Admin verifies/resolves reports, views analytics, exports CSV |

## Main classes (attributes) and relationships
- `City` (id, name) 1 --- * `Area` (id, name)
- `Area` 1 --- * `User` (id, fullName, email, password [hashed], role)
- `User` 1 --- * `PickupRequest` as citizen; `User` (collector) 0..1 --- * `PickupRequest` as assignedCollector
- `PickupRequest` (id, wasteType, timeSlot, scheduledDate, address, latitude, longitude, status, weightKg, createdAt, completedAt) * --- 1 `Area`
- `PickupRequest` 1 --- 0..1 `RewardTransaction` (id, points, reason, createdAt); `User` 1 --- * `RewardTransaction`
- `DumpingReport` (id, latitude, longitude, description, status, createdAt, updatedAt) * --- 1 `User` (reporter), * --- 1 `Area`
- `WasteItem` (id, name, wasteType, bin, recyclable, ratePerKg, tip)
- `ConversionFactor` (id, name, label, value, unit, source)
- `RecyclingFacility` (id, name, type) * --- 1 `Area`
- Enums: `Role` (CITIZEN, COLLECTOR, ADMIN), `WasteType`, `TimeSlot`, `PickupStatus` (PENDING, ACCEPTED, COLLECTED), `ReportStatus` (PENDING, VERIFIED, RESOLVED, REJECTED), `FacilityType`.

Layers (use for a package/class diagram): `controller` -> `service` -> `repository` -> MySQL.
Services: `UserService`, `PickupService`, `RewardService`, `DumpingReportService`, `AnalyticsService`, `EnergyService`, `WasteGuideService`, `AreaService`.
`PickupService` depends on the interface `AssignmentStrategy`, implemented by `LeastBusyCollectorStrategy`.

## Sequence diagrams (messages in order)
**S1 - Schedule a pickup (Citizen):** Citizen -> CitizenController: POST /citizen/pickup -> PickupService.createRequest -> UserService.getByEmail -> new PickupRequest (status PENDING) -> AssignmentStrategy.selectCollector(area) -> (collector) PickupRequest.suggestCollector -> PickupRequestRepository.save -> MySQL; redirect to dashboard.

**S2 - Collect a pickup (Collector):** Collector -> CollectorController: POST accept -> PickupService.acceptRequest -> PickupRequest.accept (PENDING -> ACCEPTED; the accepting collector becomes the collector; a version check rejects a simultaneous second accept). Then POST complete(weight) -> PickupService.completeRequest -> PickupRequest.markCollected (checks weight and date; ACCEPTED -> COLLECTED) -> save -> RewardService.awardForPickup -> RewardTransactionRepository.save.

**S3 - Report dumping (Citizen) and resolve (Admin):** Citizen -> DumpingReportController: POST /citizen/reports -> DumpingReportService.submit -> new DumpingReport (PENDING) -> save. Admin -> AdminController: POST verify -> DumpingReportService.verify -> DumpingReport.verify (PENDING -> VERIFIED); POST resolve -> RESOLVED.

**S4 - Energy dashboard:** User -> EnergyController: GET /energy -> EnergyService (collected organic pickups from PickupRequestRepository, factors from ConversionFactorRepository) -> EnergyEstimate.of(...) -> view with tables and chart.

**S5 - Login:** User -> login form -> Spring Security -> CustomUserDetailsService.loadUserByUsername -> UserRepository.findByEmail -> BCrypt password check -> redirect to /dashboard -> DashboardController redirects by role.

## Deployment diagram
- **Client:** web browser (HTML, Bootstrap, JavaScript).
- **Application server:** one Spring Boot application (embedded Tomcat, port 8080) with Spring MVC, Spring Security, JPA/Hibernate.
- **Database server:** MySQL 8 (schema `waste_management_db`), connected over JDBC (port 3306).
- **External services used by the browser:** OpenStreetMap/CARTO map tiles and Nominatim place search (dumping report map), CDN for Bootstrap, Leaflet and Chart.js.
- For the demo, application server and database run on the same laptop.
