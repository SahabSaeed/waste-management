# Test Cases - Waste Management System

Fill the "Actual result" column while testing and take a screenshot for each case you want to show in the report.
Demo accounts: admin `admin@waste.com` / `Admin@123`. Register one citizen and one collector in the **same city and area**.

## A. Manual (functional) test cases

| ID | Feature | Steps / input | Expected result | Actual result |
|---|---|---|---|---|
| TC-01 | Registration | Register a citizen: valid name, email, 8+ char password, city, area | Redirect to login with "Registration successful" | |
| TC-02 | Registration validation | Register with password `abc` | Error "Password must be at least 8 characters"; no account created | |
| TC-03 | Registration validation | Register with an email that already exists | Error that the email already exists | |
| TC-04 | Registration validation | Leave city/area empty | Error "Please choose your area" | |
| TC-05 | Login | Login with correct email and password | Redirected to the dashboard of the user's role | |
| TC-06 | Login | Login with a wrong password | "Invalid email or password" | |
| TC-07 | Access control | Logged in as citizen, open `/admin/dashboard` and `/collector/dashboard` | Access denied (403) | |
| TC-08 | Password storage | Run `SELECT email, password FROM users;` in MySQL Workbench | Passwords appear as BCrypt hashes (`$2a$...`) | |
| TC-09 | Feature 1 | Citizen requests a pickup: Plastic, today, Morning, address | Request listed with status PENDING | |
| TC-10 | Feature 1 validation | Request a pickup with a past date | Error "Pickup date cannot be in the past" | |
| TC-11 | Feature 3 | Collector (same area) opens the dashboard | The request appears under Open Requests | |
| TC-12 | Feature 3 | Collector clicks Accept | Status becomes ACCEPTED; citizen sees the collector's name | |
| TC-13 | Feature 3 validation | Collector enters weight `0` and clicks Collected | Error "Weight must be greater than 0" | |
| TC-14 | Feature 3 rule | Request dated tomorrow: Accept it, then try Collected | Error that it cannot be collected before the scheduled date | |
| TC-15 | Feature 3 | Collector enters weight `5` and clicks Collected (today's request) | Request moves to Completed Pickups with 5 kg | |
| TC-16 | Feature 5 rewards | Citizen opens the dashboard after TC-15 | Points increase by 20 (10 + 2 x 5 kg); history shows the entry | |
| TC-17 | Feature 2 | Citizen searches `bottle` in the Classification Guide | Plastic bottle and glass bottle are listed with bin, recyclable flag, rate | |
| TC-18 | Feature 2 | Search `xyz123` | "No item found" message | |
| TC-19 | Feature 5 dumping | Citizen searches a place, selects it on the map, enters a description, submits | Report appears in My Dumping Reports as Pending | |
| TC-20 | Feature 5 dumping | Submit the report without a description | Error "Please describe the problem" | |
| TC-21 | Feature 5 admin | Admin opens Dumping Reports, clicks Verify, then Mark resolved | Status changes Pending -> Verified -> Resolved | |
| TC-22 | Feature 5 admin | Admin exports CSV | `dumping-reports.csv` downloads with all reports | |
| TC-23 | Admin analytics | Admin opens the dashboard after TC-15 | City-wise and area-wise tables show the collected kg | |
| TC-24 | Feature 4 | Collect an organic pickup (e.g. 10 kg), open Energy Dashboard | Totals, month chart and area table show biogas, kWh and CO2 estimates | |
| TC-25 | Feature 4 | Admin changes a factor in Energy Factors | The estimates on the Energy Dashboard change accordingly | |
| TC-26 | Feature 1 location | Submit a pickup request without dropping a map pin | Error "Please mark the pickup location on the map" | |
| TC-27 | Feature 1 location | Search a place, drop a pin, submit; then login as the collector and click Open map | The collector's request shows an Open map link that opens the pin location | |
| TC-28 | Feature 2 camera (optional) | Open the Classification Guide, click Identify with camera, show a plastic bottle, press Identify | Predictions are listed and a button to look up the matching guide item appears (needs internet) | |
| TC-29 | Feature 1 area | Citizen of one area picks a different area of the same city in the pickup form and submits | The request goes to the collector of the chosen area, not the citizen's registered area | |
| TC-30 | Feature 1 time slot | Choose today's date with a time slot that has already ended | Error "This time slot has already passed today" | |
| TC-31 | Feature 3 pool | Two collectors registered in the same area; a citizen of that area sends a request | Both collectors see the request under Open Requests; the suggested one has a "Suggested for you" badge | |
| TC-32 | Feature 3 pool | Collector B (not the suggested one) accepts first | Request becomes ACCEPTED for collector B; collector A no longer sees it | |
| TC-33 | Feature 3 pool | Collector A clicks Accept on a request that B already accepted (page not refreshed) | Error that the request has already been accepted by another collector | |
| TC-34 | Feature 3 citizen view | Citizen checks the request before and after acceptance | Collector column shows "Waiting for a collector" while pending, then the collector's name | |

## B. Automated unit tests (JUnit)

Run: in IntelliJ right-click `src/test/java` -> Run 'All Tests'. Take one screenshot of the green result.

| Test class | What it checks |
|---|---|
| `PickupRequestTest` | New request is pending; accept sets collector; cannot collect before accepting; cannot accept twice; weight must be positive; cannot collect before the scheduled date; collecting stores weight and time |
| `DumpingReportTest` | Valid status moves (pending -> verified -> resolved, pending -> rejected); invalid moves throw; invalid coordinates rejected |
| `EnergyEstimateTest` | Biogas, electricity and CO2 are computed from the factors; zero waste gives zero; recyclable share calculation |

## C. Sample input / output for the energy estimate

Input: 100 kg organic waste, factors 0.10 m3/kg, 1.8 kWh/m3, 0.45 kg CO2/kWh.
Output: 10 m3 biogas, 18 kWh electricity, 8.1 kg CO2 avoided.
(The factor values are sample assumptions. Replace them with cited literature values before writing the report.)
