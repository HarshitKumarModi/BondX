# BondX - High-Precision Fixed Income Pricing Engine

**Problem Statement:** 1 - High-Precision Fixed Income Pricing Engine  
**Participant:** Harshit Kumar Modi  
**Institution & Roll Identifier:** VIT Bhopal | 23BCE10764  
**GitHub Repository:** https://github.com/HarshitKumarModi/BondX  
**Target Commit Hash:** d92ee3043510e259ac0a116585bf673588626b3f

## 1. Problem Definition

BondX calculates fixed-income bond valuations and risk measures from bond terms and market data. It accepts coupon, maturity, settlement, yield, frequency, and day-count inputs and calculates dirty price, accrued interest, clean price, yield to maturity (YTM), duration, and convexity.

## 2. Approach, Use Case and Trade-offs

The solution uses a modular Java pricing engine exposed through a Spring Boot REST API and an interactive browser dashboard. It separates domain validation, schedule generation, cash-flow generation, pricing, and analytics. This supports maintainability and independent testing. The implementation prioritizes transparent calculations and clear validation over broad market coverage. It supports selected day-count conventions and nominal periodic compounding rather than every market-specific convention.

## 3. User Interface

The dashboard allows users to enter bond and market parameters and submit them to the pricing API. It displays valuation and risk metrics. The interface communicates with the backend through JSON REST requests and presents validation or calculation errors.

## 4. Architecture, Domain Mathematics and Algorithms

The application is organized into domain, engine, service, API, and static frontend layers. Coupon schedules are generated from maturity and coupon frequency; cash flows contain coupon and principal payments. Day-count calculations support ACT/365, ACT/360, and a 30/360 US/NASD-style implementation.

Future cash flows are discounted using nominal periodic compounding:

P = sum(CF_i / (1 + y/m)^(t_i*m))

Clean price equals dirty price minus accrued interest. YTM is solved using bisection. Macaulay and modified duration measure interest-rate sensitivity, while convexity estimates price-yield curvature. Yield curves use linear interpolation without extrapolation. Demand elasticity is estimated through log-log regression.

## 5. Invariants, Concurrency and Edge Cases

Domain objects validate required values, positive face value, valid date ordering, currency format, and compounding inputs. The engine rejects invalid settlement dates, unsupported or inconsistent schedules, invalid yields, duplicate curve tenors, and interpolation outside the supplied curve range. Tests cover calculation behavior and important boundary conditions.

The calculation workflow is request-driven and does not rely on shared mutable pricing state. No persistent database or distributed processing layer is currently implemented.

## 6. Empirical Benchmarks and Performance Metrics

Environment: Java 21, Spring Boot 4.2.0, Docker Desktop Linux container, 8 allocated CPUs and approximately 3.7 GiB memory.

The command `.\mvnw.cmd clean test` completed successfully with 48 tests, zero failures, zero errors, and zero skipped tests. The test suite took approximately 21.734 seconds; this is test execution time, not pricing throughput.

A local Docker API benchmark used one representative bond-pricing request, five warm-up requests, and 30 sequential measured HTTP requests through PowerShell to localhost:8080.

- Average latency: 20.91 ms
- Median latency: 18.60 ms
- 95th-percentile latency: 36.11 ms
- Minimum latency: 10.31 ms
- Maximum latency: 42.11 ms
- Successful measured requests: 30/30

These are local client-observed HTTP round-trip measurements, including PowerShell and container overhead. They are not isolated engine timings or a concurrent load test and should not be interpreted as production capacity.

## 7. Trade-Off Analysis and Scalability Limits

The current implementation is a single Spring Boot application with in-memory calculation workflows and has not been load-tested. At 10x request volume, likely bottlenecks include CPU spent on discount-factor calculations, repeated schedule and cash-flow allocation, JVM garbage collection, and limited application-instance capacity. These are anticipated bottlenecks, not measured saturation results.

Potential remediation includes profiling, bounded request-processing pools, caching immutable coupon schedules, horizontal scaling with stateless replicas behind a load balancer, and backpressure. Load testing would be required before claiming improved capacity.

Floating-point arithmetic is used in discounting and numerical analytics; arbitrary precision is not claimed. Advanced calendars, business-day adjustments, broader irregular coupon handling, and production market-data integration remain future work.

## 8. AI Assistance Audit Log

ChatGPT (GPT-6) was used for development guidance, code review suggestions, test-case ideas, debugging assistance, and documentation drafting. One suggested test initially compared a floating-point demand-elasticity result using exact equality. A small floating-point representation difference exposed the weakness; the assertion was corrected to use a numerical tolerance, and the test suite subsequently passed. Suggestions were reviewed and verified through compilation, execution, and automated tests.

