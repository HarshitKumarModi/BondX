# BondX – High-Precision Fixed Income Pricing Engine

**Problem Statement:** 1 – High-Precision Fixed Income Pricing Engine  
**Participant:** Harshit Kumar Modi  
**College Roll Number:** 23BCE10764

## 1. Problem Definition

BondX addresses the problem of calculating fixed-income bond valuations and risk measures consistently from bond terms and market data. It accepts coupon, maturity, settlement, yield, frequency, and day-count inputs and calculates dirty price, accrued interest, clean price, yield to maturity (YTM), duration, and convexity.

## 2. Approach, Use Case and Trade-offs

The solution uses a modular Java pricing engine exposed through a Spring Boot REST API and an interactive browser dashboard. It separates domain validation, schedule generation, cash-flow generation, pricing, and analytics. This supports maintainability and independent testing. The implementation prioritizes transparent calculations and clear validation over broad market coverage. It currently supports selected day-count conventions and nominal periodic compounding rather than every market-specific convention.

## 3. User Interface

The dashboard allows users to enter bond and market parameters and submit them to the pricing API. It displays the resulting valuation and risk metrics. The interface communicates with the backend through a JSON REST request and presents validation or calculation errors to the user.

## 4. Architecture, Domain Mathematics and Algorithms

The application is organized into domain, engine, service, API, and static frontend layers. Coupon schedules are generated from maturity and coupon frequency; cash flows contain coupon and principal payments. Day-count calculations support ACT/365, ACT/360, and a 30/360 US/NASD-style implementation.

Future cash flows are discounted using nominal periodic compounding:

\[
P=\sum_i \frac{CF_i}{(1+y/m)^{t_i m}}
\]

Clean price equals dirty price minus accrued interest. YTM is solved using bisection. Macaulay and modified duration measure interest-rate sensitivity, while convexity estimates price-yield curvature. Yield curves use linear interpolation without extrapolation. Demand elasticity is estimated through log-log regression.

## 5. Invariants, Concurrency and Edge Cases

Domain objects validate required values, positive face value, valid date ordering, currency format, and valid compounding inputs. The engine rejects invalid settlement dates, unsupported or inconsistent schedules, non-positive cash-flow inputs where required, invalid yields, duplicate curve tenors, and interpolation outside the supplied curve range. Tests cover calculation behavior and important boundary conditions.

The calculation workflow is request-driven and does not rely on shared mutable pricing state. No persistent database or distributed processing layer is currently implemented.

## 6. Empirical Benchmarks and Environment

The project uses Java 21, Spring Boot 4.2.0, and the Maven Wrapper. The latest verified command, `.\mvnw.cmd clean test`, completed successfully: 48 tests, zero failures, zero errors, and zero skipped tests. The full test command took approximately 21.734 seconds on the development environment. This is a test-suite execution measurement, not a dedicated pricing throughput benchmark. No claims about production throughput or latency are made.

## 7. Scalability Limits

The current implementation is a single Spring Boot application with in-memory calculation workflows. It has not been load-tested. Floating-point arithmetic is used in discounting and several numerical analytics, so the engine does not claim arbitrary precision. Advanced calendars, business-day adjustments, broader irregular coupon handling, production market-data integration, and high-volume performance optimization remain future work.

## 8. AI Assistance Audit Log

AI assistance was used for development guidance, code review suggestions, test-case ideas, and documentation drafting. One suggested test initially compared a floating-point demand-elasticity result using exact equality. The test exposed a small floating-point representation difference. The assertion was corrected to use a numerical tolerance, and the test suite subsequently passed. Generated suggestions were reviewed and verified through compilation, execution, and automated tests; AI output was not accepted without validation.