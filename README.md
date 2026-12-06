# BondX – High-Precision Fixed Income Pricing Engine

BondX is a Java-based fixed-income pricing engine designed to calculate bond valuation metrics using configurable coupon schedules, day-count conventions, and market yields. It provides a Spring Boot REST API and a browser-based dashboard for interactive bond valuation.

## 1. Project Overview

BondX implements a modular bond pricing and analytics system that accepts bond terms and market data and produces:

- Dirty Price
- Accrued Interest
- Clean Price
- Yield to Maturity (YTM)
- Macaulay Duration
- Modified Duration
- Convexity

The project also includes supporting fixed-income analytics for yield curve interpolation and demand elasticity estimation.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 4.2.0 |
| Build Tool | Maven Wrapper |
| API | REST / JSON |
| Validation | Jakarta Bean Validation |
| Frontend | HTML, CSS, JavaScript |
| Testing | JUnit 5, Spring Boot Test |
| Mathematical Operations | BigDecimal and StrictMath |

## 3. Architecture

The application follows a layered and modular structure:

- **Domain Layer:** Represents bond terms, market data, cash flows, coupon periods, and pricing results.
- **Engine Layer:** Contains day-count calculations, coupon schedule generation, cash-flow generation, pricing, YTM, duration, convexity, yield curve interpolation, and demand elasticity calculations.
- **Service Layer:** Coordinates the pricing workflow and connects the calculation engine to the API.
- **API Layer:** Exposes REST endpoints, validates requests, and handles application errors.
- **Frontend:** Provides an interactive dashboard for entering bond details and viewing valuation results.

### Project Structure

```text
BondX/
├── src/
│   ├── main/
│   │   ├── java/com/bondx/
│   │   │   ├── api/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   └── exception/
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   └── enums/
│   │   │   ├── engine/
│   │   │   │   ├── conventions/
│   │   │   │   ├── schedule/
│   │   │   │   ├── pricing/
│   │   │   │   └── analytics/
│   │   │   ├── service/
│   │   │   └── config/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/index.html
│   └── test/java/com/bondx/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 4. Financial Methodology

### Bond Pricing

The dirty price is calculated as the present value of future cash flows:

\[
P_{\text{dirty}}=\sum_{i=1}^{n}
\frac{CF_i}{(1+y/m)^{t_i m}}
\]

Where:

- \(CF_i\) is a future coupon or principal cash flow.
- \(y\) is the annual nominal yield.
- \(m\) is the number of compounding periods per year.
- \(t_i\) is the year fraction between settlement and payment.

Clean price is calculated as:

\[
P_{\text{clean}}=P_{\text{dirty}}-AI
\]

where \(AI\) is accrued interest.

### Supported Day-Count Conventions

- ACT/365
- ACT/360
- 30/360 (US/NASD-style implementation)

### Additional Analytics

- YTM is calculated using a bisection root-finding method.
- Duration measures price sensitivity to yield changes.
- Convexity captures the curvature of the bond price-yield relationship.
- Yield curve interpolation uses linear interpolation between supplied tenor points and does not extrapolate.
- Demand elasticity is estimated using log-log linear regression.

**Numerical note:** Monetary values use `BigDecimal` where appropriate. Discounting and several numerical analytics use Java `double` and `StrictMath`; therefore, the implementation does not claim arbitrary-precision numerical computation.

## 5. Requirements

- Java Development Kit (JDK) 21
- Windows PowerShell or a compatible terminal
- Internet access for the initial Maven dependency download

Maven is included through the Maven Wrapper, so a separate Maven installation is not required.

## 6. Build and Run

Clone or download the repository and open its root directory.

### Run automated tests

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

### Start the application

```powershell
.\mvnw.cmd spring-boot:run
```

Once the application starts, open:

```text
http://localhost:8080/
```

The BondX dashboard allows users to enter bond details, market yield, settlement date, coupon frequency, and day-count convention, then calculate valuation metrics.

### Run with Docker

Docker Desktop must be installed and running.

Build the Docker image:

```powershell
docker build -t bondx:1.0 .
```

Start the application:

```powershell
docker run --rm -p 8080:8080 bondx:1.0
```

Open the dashboard:

```text
http://localhost:8080/
```

The REST API is available at:

```text
http://localhost:8080/api/v1/pricing/calculate
```

To stop the application, press `Ctrl + C` in the terminal running the container.

### One-command build and run

On Windows PowerShell:

```powershell
docker build -t bondx:1.0 .; if ($LASTEXITCODE -eq 0) { docker run --rm -p 8080:8080 bondx:1.0 }

## 7. REST API

**Endpoint**

```text
POST /api/v1/pricing/calculate
```

**Content-Type:** `application/json`

### Sample Request

```json
{
  "bondId": "BOND-001",
  "issuer": "Government of India",
  "currency": "INR",
  "faceValue": 1000,
  "couponRate": 0.08,
  "issueDate": "2024-01-01",
  "maturityDate": "2029-01-01",
  "couponFrequency": "SEMI_ANNUAL",
  "dayCountConvention": "ACT_365",
  "settlementDate": "2026-01-01",
  "annualYield": 0.07,
  "compoundingPeriodsPerYear": 2
}
```

The API returns a JSON response containing dirty price, accrued interest, clean price, YTM, Macaulay duration, modified duration, and convexity.

Input validation and centralized exception handling provide structured error responses for invalid requests.

## 8. Testing

The project includes automated tests covering:

- Day-count convention calculations
- Coupon schedule generation
- Cash-flow generation
- Accrued interest
- Bond pricing
- Yield to maturity
- Duration and convexity
- Yield curve interpolation
- Demand elasticity
- Spring application context loading

The latest verified test execution completed with **48 tests, 0 failures, 0 errors, and 0 skipped tests**.

Run the test suite using:

```powershell
.\mvnw.cmd clean test
```

## 9. Scope and Limitations

BondX is an engineering implementation and should not be treated as a production trading or settlement system without further validation.

Current limitations include:

- Discounting and numerical analytics use floating-point arithmetic.
- Yield curve interpolation supports linear interpolation only and does not extrapolate.
- Demand elasticity is an empirical estimate based on supplied observations.
- The implementation does not currently model all market-specific calendars, business-day adjustments, or advanced irregular coupon conventions.
- Conventional positive cash-flow assumptions apply to the YTM solver; unusual cash-flow structures may have multiple roots.

## 10. Future Improvements

Potential extensions include additional market conventions, holiday calendars, advanced yield curve construction, broader integration testing, performance benchmarking, and production-grade deployment and observability.

---

**Project:** BondX – High-Precision Fixed Income Pricing Engine  
**Problem Statement:** 1 – Yubi Engineering Campus Challenge