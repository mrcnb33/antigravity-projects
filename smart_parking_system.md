# 🚗 Smart Parking System — Spring Boot Mini Project
## Smart City Application

---

## 📌 Project Overview

The **Smart Parking System** is a RESTful backend service built with **Spring Boot** that enables a smart city to manage parking lots, monitor slot availability in real-time, handle vehicle entry/exit, process payments, and generate usage analytics. It integrates with IoT sensors (simulated via API) to track slot occupancy dynamically.

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Smart City Platform                      │
│                                                             │
│   Mobile App / Web Dashboard  <──>  Smart Parking API       │
│                                          │                  │
│              ┌───────────────────────────┤                  │
│              │                           │                  │
│       IoT Sensor Events          Spring Boot Backend        │
│       (slot occupancy)                   │                  │
│                                  ┌───────┴────────┐        │
│                           MySQL DB       Redis Cache        │
│                         (JPA/Hibernate) (Real-time data)   │
└─────────────────────────────────────────────────────────────┘
```

**Tech Stack:**

| Layer         | Technology                                  |
|---------------|---------------------------------------------|
| Framework     | Spring Boot 3.x                             |
| Language      | Java 17                                     |
| Database      | MySQL (Spring Data JPA + Hibernate)         |
| Caching       | Redis (Spring Cache)                        |
| Security      | Spring Security + JWT                       |
| Build Tool    | Maven                                       |
| Documentation | SpringDoc OpenAPI (Swagger UI)              |
| Scheduling    | Spring Scheduler (billing alerts)           |

---

## 📁 Project Structure

```
smart-parking-system/
├── src/main/java/com/smartcity/parking/
│   ├── SmartParkingApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── RedisConfig.java
│   │   └── SwaggerConfig.java
│   ├── controller/
│   │   ├── ParkingLotController.java
│   │   ├── SlotController.java
│   │   ├── BookingController.java
│   │   └── PaymentController.java
│   ├── model/
│   │   ├── ParkingLot.java
│   │   ├── ParkingSlot.java
│   │   ├── Vehicle.java
│   │   ├── Booking.java
│   │   └── Payment.java
│   ├── repository/
│   │   ├── ParkingLotRepository.java
│   │   ├── ParkingSlotRepository.java
│   │   ├── BookingRepository.java
│   │   └── PaymentRepository.java
│   ├── service/
│   │   ├── ParkingLotService.java
│   │   ├── SlotService.java
│   │   ├── BookingService.java
│   │   └── PaymentService.java
│   ├── dto/
│   │   ├── BookingRequestDTO.java
│   │   ├── BookingResponseDTO.java
│   │   └── SlotStatusDTO.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── SlotNotAvailableException.java
│   │   └── BookingNotFoundException.java
│   └── scheduler/
│       └── ParkingBillingScheduler.java
├── src/main/resources/
│   ├── application.yml
│   └── data.sql
└── pom.xml
```

---

## 📦 Maven Dependencies (pom.xml)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.1.0</version>
    </dependency>
</dependencies>
```

---

## ⚙️ application.yml

```yaml
server:
  port: 8080

spring:
  application:
    name: smart-parking-system

  datasource:
    url: jdbc:mysql://localhost:3306/smart_parking_db
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect

  data:
    redis:
      host: localhost
      port: 6379

  cache:
    type: redis

jwt:
  secret: smartcity-parking-jwt-secret-key
  expiration: 86400000

parking:
  billing:
    rate-per-hour: 20.00
    grace-period-mins: 10

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

---

## 🧩 Entity Models

### ParkingLot.java
```java
@Entity
@Table(name = "parking_lots")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ParkingLot {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private String location;
    private double latitude;
    private double longitude;
    private int totalSlots;
    private int availableSlots;

    @Enumerated(EnumType.STRING)
    private LotStatus status;   // OPEN, CLOSED, FULL

    @OneToMany(mappedBy = "parkingLot", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ParkingSlot> slots;

    private LocalDateTime createdAt;

    public enum LotStatus { OPEN, CLOSED, FULL }
}
```

### ParkingSlot.java
```java
@Entity
@Table(name = "parking_slots")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ParkingSlot {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String slotNumber;   // A-01, B-12

    @Enumerated(EnumType.STRING)
    private SlotType type;       // TWO_WHEELER, FOUR_WHEELER, EV, HANDICAP

    @Enumerated(EnumType.STRING)
    private SlotStatus status;   // AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parking_lot_id")
    private ParkingLot parkingLot;

    private String floor;        // Ground, B1, B2
    private LocalDateTime lastUpdated;

    public enum SlotType   { TWO_WHEELER, FOUR_WHEELER, EV, HANDICAP }
    public enum SlotStatus { AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE }
}
```

### Vehicle.java
```java
@Entity
@Table(name = "vehicles")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicle {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    private VehicleType type;   // TWO_WHEELER, FOUR_WHEELER, EV

    private String ownerName;
    private String ownerContact;
    private String ownerEmail;

    public enum VehicleType { TWO_WHEELER, FOUR_WHEELER, EV }
}
```

### Booking.java
```java
@Entity
@Table(name = "bookings")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Booking {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String bookingReference;  // BK-20260408-00001

    @ManyToOne @JoinColumn(name = "slot_id")
    private ParkingSlot slot;

    @ManyToOne @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double totalAmount;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;   // ACTIVE, COMPLETED, CANCELLED

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Payment payment;

    public enum BookingStatus { ACTIVE, COMPLETED, CANCELLED }
}
```

### Payment.java
```java
@Entity
@Table(name = "payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne @JoinColumn(name = "booking_id")
    private Booking booking;

    private double amount;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;   // CASH, CARD, UPI, WALLET

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;   // PENDING, SUCCESS, FAILED, REFUNDED

    private String transactionId;
    private LocalDateTime paidAt;

    public enum PaymentMethod { CASH, CARD, UPI, WALLET }
    public enum PaymentStatus { PENDING, SUCCESS, FAILED, REFUNDED }
}
```

---

## 🗄️ Repositories

### ParkingSlotRepository.java
```java
@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    List<ParkingSlot> findByParkingLotIdAndStatus(Long lotId, ParkingSlot.SlotStatus status);

    List<ParkingSlot> findByParkingLotIdAndTypeAndStatus(
        Long lotId, ParkingSlot.SlotType type, ParkingSlot.SlotStatus status);

    @Query("SELECT COUNT(s) FROM ParkingSlot s " +
           "WHERE s.parkingLot.id = :lotId AND s.status = 'AVAILABLE'")
    int countAvailableSlotsByLot(@Param("lotId") Long lotId);

    Optional<ParkingSlot> findBySlotNumberAndParkingLotId(String slotNumber, Long lotId);
}
```

### BookingRepository.java
```java
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String reference);

    List<Booking> findByVehicleLicensePlate(String licensePlate);

    List<Booking> findByStatus(Booking.BookingStatus status);

    @Query("SELECT b FROM Booking b " +
           "WHERE b.status = 'ACTIVE' AND b.slot.parkingLot.id = :lotId")
    List<Booking> findActiveBookingsByLot(@Param("lotId") Long lotId);

    @Query("SELECT COUNT(b) FROM Booking b " +
           "WHERE b.slot.parkingLot.id = :lotId " +
           "AND b.entryTime BETWEEN :from AND :to")
    long countBookingsByLotAndPeriod(
        @Param("lotId") Long lotId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to);
}
```

---

## ⚙️ BookingService.java (Core Business Logic)

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository     bookingRepository;
    private final ParkingSlotRepository slotRepository;
    private final VehicleRepository     vehicleRepository;

    @Value("${parking.billing.rate-per-hour}")
    private double ratePerHour;

    // ── CHECK-IN ──────────────────────────────────────────────────────────────
    @Transactional
    public BookingResponseDTO checkIn(BookingRequestDTO request) {

        // 1. Find or auto-register vehicle
        Vehicle vehicle = vehicleRepository
            .findByLicensePlate(request.getLicensePlate())
            .orElseGet(() -> vehicleRepository.save(
                Vehicle.builder()
                    .licensePlate(request.getLicensePlate())
                    .type(request.getVehicleType())
                    .ownerName(request.getOwnerName())
                    .ownerContact(request.getOwnerContact())
                    .build()));

        // 2. Find available slot matching vehicle type
        ParkingSlot slot = slotRepository
            .findByParkingLotIdAndTypeAndStatus(
                request.getLotId(),
                mapVehicleTypeToSlotType(vehicle.getType()),
                ParkingSlot.SlotStatus.AVAILABLE)
            .stream().findFirst()
            .orElseThrow(() -> new SlotNotAvailableException(
                "No available slot for type: " + vehicle.getType()));

        // 3. Mark slot OCCUPIED
        slot.setStatus(ParkingSlot.SlotStatus.OCCUPIED);
        slot.setLastUpdated(LocalDateTime.now());
        slotRepository.save(slot);

        // 4. Save booking
        Booking booking = Booking.builder()
            .bookingReference(generateReference())
            .slot(slot).vehicle(vehicle)
            .entryTime(LocalDateTime.now())
            .status(Booking.BookingStatus.ACTIVE)
            .build();
        bookingRepository.save(booking);

        log.info("CHECK-IN | Vehicle: {} | Slot: {} | Ref: {}",
            vehicle.getLicensePlate(), slot.getSlotNumber(), booking.getBookingReference());

        return toDTO(booking);
    }

    // ── CHECK-OUT ─────────────────────────────────────────────────────────────
    @Transactional
    public BookingResponseDTO checkOut(String bookingReference) {

        Booking booking = bookingRepository.findByBookingReference(bookingReference)
            .orElseThrow(() -> new BookingNotFoundException(
                "Booking not found: " + bookingReference));

        if (booking.getStatus() != Booking.BookingStatus.ACTIVE)
            throw new IllegalStateException("Booking is not active");

        LocalDateTime exitTime = LocalDateTime.now();
        long mins   = ChronoUnit.MINUTES.between(booking.getEntryTime(), exitTime);
        double bill = Math.ceil(mins / 60.0) * ratePerHour;

        booking.setExitTime(exitTime);
        booking.setTotalAmount(bill);
        booking.setStatus(Booking.BookingStatus.COMPLETED);

        ParkingSlot slot = booking.getSlot();
        slot.setStatus(ParkingSlot.SlotStatus.AVAILABLE);
        slot.setLastUpdated(LocalDateTime.now());
        slotRepository.save(slot);
        bookingRepository.save(booking);

        log.info("CHECK-OUT | Vehicle: {} | Duration: {} min | Bill: Rs.{}",
            booking.getVehicle().getLicensePlate(), mins, bill);

        return toDTO(booking);
    }

    private String generateReference() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "BK-" + date + "-" + String.format("%05d", (long)(Math.random() * 99999));
    }

    private ParkingSlot.SlotType mapVehicleTypeToSlotType(Vehicle.VehicleType t) {
        return switch (t) {
            case TWO_WHEELER  -> ParkingSlot.SlotType.TWO_WHEELER;
            case FOUR_WHEELER -> ParkingSlot.SlotType.FOUR_WHEELER;
            case EV           -> ParkingSlot.SlotType.EV;
        };
    }

    private BookingResponseDTO toDTO(Booking b) {
        return BookingResponseDTO.builder()
            .bookingReference(b.getBookingReference())
            .slotNumber(b.getSlot().getSlotNumber())
            .floor(b.getSlot().getFloor())
            .licensePlate(b.getVehicle().getLicensePlate())
            .entryTime(b.getEntryTime())
            .exitTime(b.getExitTime())
            .totalAmount(b.getTotalAmount())
            .status(b.getStatus().name())
            .build();
    }
}
```

---

## 🌐 REST Controllers

### BookingController.java
```java
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Vehicle check-in and check-out operations")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/check-in")
    @Operation(summary = "Vehicle entry — auto-assign a parking slot")
    public ResponseEntity<BookingResponseDTO> checkIn(
            @Valid @RequestBody BookingRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(bookingService.checkIn(request));
    }

    @PutMapping("/check-out/{bookingReference}")
    @Operation(summary = "Vehicle exit — compute bill and free slot")
    public ResponseEntity<BookingResponseDTO> checkOut(
            @PathVariable String bookingReference) {
        return ResponseEntity.ok(bookingService.checkOut(bookingReference));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<BookingResponseDTO> getBooking(@PathVariable String reference) {
        return ResponseEntity.ok(bookingService.getByReference(reference));
    }

    @GetMapping("/vehicle/{licensePlate}")
    @Operation(summary = "Booking history for a vehicle")
    public ResponseEntity<List<BookingResponseDTO>> getByVehicle(
            @PathVariable String licensePlate) {
        return ResponseEntity.ok(bookingService.getByVehicle(licensePlate));
    }
}
```

### ParkingLotController.java
```java
@RestController
@RequestMapping("/api/v1/parking-lots")
@RequiredArgsConstructor
@Tag(name = "Parking Lots", description = "City parking lot management")
public class ParkingLotController {

    private final ParkingLotService parkingLotService;

    @GetMapping
    public ResponseEntity<List<ParkingLot>> getAllLots() {
        return ResponseEntity.ok(parkingLotService.getAllLots());
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find lots within radius (km) of coordinates")
    public ResponseEntity<List<ParkingLot>> getNearbyLots(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "2.0") double radiusKm) {
        return ResponseEntity.ok(
            parkingLotService.findNearbyLots(latitude, longitude, radiusKm));
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Real-time available slot count by vehicle type")
    public ResponseEntity<Map<String, Integer>> getAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(parkingLotService.getAvailabilityByType(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParkingLot> addLot(@Valid @RequestBody ParkingLot lot) {
        return ResponseEntity.status(HttpStatus.CREATED).body(parkingLotService.addLot(lot));
    }
}
```

### SlotController.java
```java
@RestController
@RequestMapping("/api/v1/slots")
@RequiredArgsConstructor
@Tag(name = "Parking Slots", description = "Slot management and IoT sensor feed")
public class SlotController {

    private final SlotService slotService;

    @GetMapping("/lot/{lotId}/available")
    public ResponseEntity<List<ParkingSlot>> getAvailableSlots(
            @PathVariable Long lotId,
            @RequestParam(required = false) ParkingSlot.SlotType type) {
        return ResponseEntity.ok(slotService.getAvailableSlots(lotId, type));
    }

    @PatchMapping("/{slotId}/sensor-update")
    @PreAuthorize("hasRole('SENSOR')")
    @Operation(summary = "IoT sensor pushes OCCUPIED / AVAILABLE status")
    public ResponseEntity<SlotStatusDTO> updateFromSensor(
            @PathVariable Long slotId,
            @RequestBody SlotStatusDTO update) {
        return ResponseEntity.ok(slotService.updateSlotStatus(slotId, update));
    }

    @PatchMapping("/{slotId}/maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParkingSlot> setMaintenance(@PathVariable Long slotId) {
        return ResponseEntity.ok(slotService.setMaintenance(slotId));
    }
}
```

---

## 📋 DTOs

### BookingRequestDTO.java
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BookingRequestDTO {

    @NotBlank
    @Pattern(regexp = "[A-Z]{2}\\d{2}[A-Z]{1,2}\\d{4}",
             message = "Invalid license plate (e.g. KA01AB1234)")
    private String licensePlate;

    @NotNull
    private Vehicle.VehicleType vehicleType;

    @NotNull
    private Long lotId;

    private String ownerName;
    private String ownerContact;
}
```

### BookingResponseDTO.java
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BookingResponseDTO {
    private String        bookingReference;
    private String        slotNumber;
    private String        floor;
    private String        licensePlate;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double        totalAmount;
    private String        status;
}
```

### SlotStatusDTO.java
```java
@Data @NoArgsConstructor @AllArgsConstructor
public class SlotStatusDTO {
    private Long                   slotId;
    private ParkingSlot.SlotStatus status;     // AVAILABLE or OCCUPIED
    private LocalDateTime          updatedAt;
}
```

---

## 🔒 Security Configuration

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/parking-lots/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/slots/**").permitAll()
                .requestMatchers("/api/v1/slots/*/sensor-update").hasRole("SENSOR")
                .requestMatchers("/api/v1/slots/*/maintenance").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

---

## ⏰ Scheduled Tasks

```java
@Component
@RequiredArgsConstructor
@Slf4j
public class ParkingBillingScheduler {

    private final BookingRepository bookingRepository;

    /** Every 15 minutes: alert for any vehicle parked > 12 hours */
    @Scheduled(fixedRate = 900_000)
    public void checkLongStayVehicles() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(12);
        bookingRepository.findByStatus(Booking.BookingStatus.ACTIVE)
            .stream()
            .filter(b -> b.getEntryTime().isBefore(threshold))
            .forEach(b -> log.warn(
                "LONG-STAY | Vehicle: {} | Slot: {} | Since: {}",
                b.getVehicle().getLicensePlate(),
                b.getSlot().getSlotNumber(),
                b.getEntryTime()));
    }

    /** Every midnight: daily summary */
    @Scheduled(cron = "0 0 0 * * *")
    public void generateDailySummary() {
        log.info("Daily parking summary generated for {}", LocalDate.now());
    }
}
```

---

## 🚨 Global Exception Handler

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(SlotNotAvailableException.class)
    public ResponseEntity<ErrorResponse> handleSlotNotAvailable(SlotNotAvailableException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ErrorResponse("SLOT_NOT_AVAILABLE", ex.getMessage()));
    }

    @ExceptionHandler(BookingNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBookingNotFound(BookingNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("BOOKING_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
            .body(new ErrorResponse("VALIDATION_ERROR", msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR", "Something went wrong"));
    }

    @Data @AllArgsConstructor
    public static class ErrorResponse {
        private String code;
        private String message;
    }
}
```

---

## 💾 Database Seed (data.sql)

```sql
INSERT INTO parking_lots
  (name, location, latitude, longitude, total_slots, available_slots, status, created_at)
VALUES
  ('Central Mall',     'MG Road, Bangalore',    12.9716, 77.5946,  200,  200, 'OPEN', NOW()),
  ('Tech Park P1',     'Whitefield, Bangalore',  12.9698, 77.7500,  500,  500, 'OPEN', NOW()),
  ('Airport Terminal', 'Devanahalli, Bangalore', 13.1986, 77.7066, 1000, 1000, 'OPEN', NOW());

INSERT INTO parking_slots (slot_number, type, status, parking_lot_id, floor, last_updated)
VALUES
  ('A-01', 'FOUR_WHEELER', 'AVAILABLE', 1, 'Ground', NOW()),
  ('A-02', 'FOUR_WHEELER', 'AVAILABLE', 1, 'Ground', NOW()),
  ('A-03', 'FOUR_WHEELER', 'AVAILABLE', 1, 'B1',     NOW()),
  ('B-01', 'TWO_WHEELER',  'AVAILABLE', 1, 'Ground', NOW()),
  ('B-02', 'TWO_WHEELER',  'AVAILABLE', 1, 'Ground', NOW()),
  ('EV-01','EV',           'AVAILABLE', 1, 'Ground', NOW()),
  ('H-01', 'HANDICAP',     'AVAILABLE', 1, 'Ground', NOW());
```

---

## 🌐 REST API Reference

| Method   | Endpoint                                   | Description                          | Access        |
|----------|--------------------------------------------|--------------------------------------|---------------|
| GET      | /api/v1/parking-lots                       | List all lots with live counts       | Public        |
| GET      | /api/v1/parking-lots/{id}                  | Lot details                          | Public        |
| GET      | /api/v1/parking-lots/nearby?lat&lng&km     | Find nearest lots by geo coordinates | Public        |
| GET      | /api/v1/parking-lots/{id}/availability     | Slot count by vehicle type           | Public        |
| POST     | /api/v1/parking-lots                       | Add new lot                          | Admin         |
| GET      | /api/v1/slots/lot/{lotId}/available        | Available slots (filter by type)     | Public        |
| PATCH    | /api/v1/slots/{id}/sensor-update           | IoT sensor occupancy update          | Sensor role   |
| PATCH    | /api/v1/slots/{id}/maintenance             | Set slot under maintenance           | Admin         |
| POST     | /api/v1/bookings/check-in                  | Vehicle check-in, slot assignment    | Authenticated |
| PUT      | /api/v1/bookings/check-out/{ref}           | Vehicle check-out, billing           | Authenticated |
| GET      | /api/v1/bookings/{reference}               | Booking details                      | Authenticated |
| GET      | /api/v1/bookings/vehicle/{plate}           | Booking history                      | Authenticated |
| POST     | /api/v1/payments/{bookingRef}              | Process payment                      | Authenticated |

---

## 🔄 Flow Diagrams

### Check-In Flow
```
POST /api/v1/bookings/check-in
    |
    +-- Validate license plate format
    +-- Find / auto-register vehicle
    +-- Query available slot by type in lot
    |       No slot? --> 409 SlotNotAvailableException
    +-- Mark slot OCCUPIED
    +-- Create Booking (ACTIVE) + generate reference
    +-- Return: slot number, floor, booking reference
```

### Check-Out & Billing Flow
```
PUT /api/v1/bookings/check-out/{ref}
    |
    +-- Find booking by reference (404 if missing)
    +-- Verify status == ACTIVE
    +-- Compute: duration = exitTime - entryTime (mins)
    +-- Bill = ceil(mins / 60) x Rs.20
    +-- Mark slot AVAILABLE
    +-- Update booking --> COMPLETED
    +-- Return: total amount, duration, exit time
```

---

## 📈 Feature Summary

| Feature               | Description                                                    |
|-----------------------|----------------------------------------------------------------|
| Slot Discovery        | Find available slots near location, filter by vehicle type     |
| Smart Check-In        | Auto-assign matching slot on vehicle entry                     |
| Auto Billing          | Compute charges on exit (Rs.20/hr, ceiling rounding)           |
| IoT Integration       | Sensor API updates slot occupancy in real-time                 |
| Role-Based Security   | JWT with ADMIN, SENSOR, USER roles                             |
| Analytics Ready       | Query bookings by lot, date range, and status                  |
| Geo-Aware Search      | Find nearest lots using lat/long and radius                    |
| Redis Caching         | Cache availability to minimize DB load                         |
| Swagger UI Docs       | Interactive API docs at /swagger-ui.html                       |

---

Swagger UI  : http://localhost:8080/swagger-ui.html
OpenAPI JSON: http://localhost:8080/api-docs
