# LIFE-LINK
### Smart Blood Donation & Emergency Blood Bank Management System

A Java Swing + MySQL desktop application that connects voluntary blood donors, blood banks and hospitals.
It supports **UN SDG 3** (Good Health and Well-being: faster emergency response) and **UN SDG 12**
(Responsible Consumption and Production: less blood wastage through expiry tracking and first-expiry-first-out allocation).

> LIFE-LINK is an academic demonstration. Hospitals, blood banks, donors and notifications are **simulated**.
> No real hospitals, SMS or e-mail services are connected, and the sample data contains no real patient information.
> Blood-group compatibility shown in the app is **preliminary information only**. Cross-matching, screening, allocation
> and transfusion decisions must be made by authorised medical professionals.

---

## 1. Quick start

| Step | What to do |
|---|---|
| 1 | Install **JDK 11 or newer** and **MySQL 8.0** (8.0.16+ enforces the CHECK constraints). |
| 2 | Create the database: `mysql -u root -p < database/schema.sql` |
| 3 | Load the demo data: `mysql -u root -p < database/sample_data.sql` |
| 4 | Copy `config/db.properties.example` to `config/db.properties`, then edit it with your MySQL user and password. |
| 5 | Run it (any one option below). |

**Using MySQL Workbench instead of the command line:** connect to your local server, then for each file in turn
(`schema.sql` first, then `sample_data.sql`) choose *File → Open SQL Script…* and click the lightning-bolt *Execute* button.
Refresh the *Schemas* panel to see `lifelink_db`. Use the same username and password you use in Workbench in `config/db.properties`.

**Option A: IntelliJ IDEA / Eclipse / NetBeans with Maven (recommended).** Open the folder as a Maven project (`pom.xml`).
The MySQL driver downloads automatically. Run `com.lifelink.Main`. In the run configuration, set the **working directory
to the project folder** so that `config/db.properties` is found.

**Option B: IDE without Maven.** Download `mysql-connector-j-8.4.0.jar` into `lib/` (see `lib/README.txt`), add it to
the project libraries, mark `src/main/java` as the source root, and run `com.lifelink.Main`.

**Option C: command line.** Put the driver jar in `lib/`, then run `./run.sh` (macOS/Linux) or `run.bat` (Windows).
With Maven you can use `mvn compile exec:java` instead.

**Offline self-test (no database needed):** `java -cp out com.lifelink.SelfTest`, or run `SelfTest` from the IDE.
It runs 34 checks covering blood-group rules, hashing, validation, eligibility, polymorphism, the priority queue,
generics and file export.

If MySQL is not reachable, the home page still opens. It shows a "Database offline" badge and a dialog explaining what to fix.

## 2. Sample login credentials

| Role | Username | Password | Notes |
|---|---|---|---|
| Administrator | `admin` | `Admin@123` | full access, all blood banks |
| Blood bank staff | `staff.pune` | `Staff@123` | Pune Central Blood Bank |
| | `staff.mumbai`, `staff.bengaluru`, `staff.delhi`, `staff.reddrop` | `Staff@123` | one per bank |
| Donor | `rahul.sharma` | `Donor@123` | O+, Pune |
| | `ananya.rao`, `meera.iyer`, `karan.malhotra`, … (20 donors) | `Donor@123` | username = `first.last` |

You can also log in with an e-mail address. On the login page, click a demo account to fill in its details.
Sample data dates are relative to `CURDATE()`, so charts, expiry alerts and appointments always look current
whenever you load the script.

## 3. Architecture

```
┌──────────────────────────── ui (Java Swing) ────────────────────────────┐
│ MainFrame ─ CardLayout ─┬─ PublicSite: Home · About · Find Blood ·        │
│                         │   Become a Donor · Emergency Requests · Login   │
│                         └─ DashboardShell (sidebar built from             │
│                             user.getAccessibleFeatures()) ─ 19 panels     │
│ components/: design system (RoundedPanel, ModernButton, StyledTable<T>,   │
│   GenericTableModel<T>, charts, Icons, ResponsiveGridLayout …)            │
└───────────────┬──────────────────────────────────────────────────────────┘
                │ calls (AsyncTask → background thread, never blocks UI)
┌───────────────▼──────── controller ─────────────────────────────────────┐
│ BaseController (permission checks, bank scope) ← Auth/Donor/Inventory/    │
│ Request/Donation/Admin/Report/PublicController: validate raw input → model│
└───────────────┬──────────────────────────────────────────────────────────┘
┌───────────────▼──────── service (business rules) ───────────────────────┐
│ AuthService · DonorService · InventoryManager (singleton, synchronized) · │
│ RequestService · DonationService · AppointmentService · ReportService ·   │
│ StatsService · NotificationService · AuditService · BackupService         │
│ Threads: ExpiryMonitor · EmergencyNotificationProcessor                   │
└───────────────┬──────────────────────────────────────────────────────────┘
┌───────────────▼──────── database (JDBC) ────────────────────────────────┐
│ DBConnection (config file) · DBHelper (generic query / insert /           │
│ inTransaction) · RowMapper<T> · one DAO per table                         │
└───────────────┬──────────────────────────────────────────────────────────┘
                ▼
             MySQL 8 (lifelink_db)
```

Supporting packages: `model` (domain classes), `enums`, `interfaces`, `exception`, `utilities`.

### Folder structure

```
LifeLink/
├── README.md               this file
├── pom.xml                 Maven build (only dependency: mysql-connector-j)
├── run.sh / run.bat        compile + run without Maven
├── config/db.properties.example   template for MySQL URL, user, password (copy to db.properties)
├── database/
│   ├── schema.sql          tables, keys, constraints, indexes
│   └── sample_data.sql     fictional demo data + hashed passwords
├── lib/                    put mysql-connector-j.jar here (non-Maven)
└── src/main/java/com/lifelink/
    ├── Main.java · SelfTest.java
    ├── model/        User(abstract) ← Donor, HospitalStaff, Admin · BloodUnit · BloodBank · Hospital ·
    │                 BloodRequest · Donation · Appointment · Notification · AuditLog · MatchResult · Report …
    ├── enums/        BloodGroup · RequestStatus · UrgencyLevel · DonationStatus · UnitStatus · Role · Feature …
    ├── interfaces/   Authenticatable · ReportGenerator · InventoryOperations
    ├── exception/    LifeLinkException ← InvalidBloodGroup, InsufficientBloodInventory, DonorNotEligible,
    │                 DuplicateDonor, InvalidDonation, Validation, Authentication, UnauthorizedAccess, DataAccess
    ├── database/     DBConnection · DBHelper · RowMapper<T> · 14 DAOs
    ├── service/      business logic + background threads
    ├── controller/   UI-facing controllers with role checks
    ├── utilities/    AppConfig · PasswordUtil · Validator · StringUtils · DateUtil · Session ·
    │                 CollectionUtils · AsyncTask · FileExporter
    └── ui/           MainFrame · theme/ · components/ (+charts/) · pages/ (public site) ·
                      dashboard/ (shared/, donor/, admin/) · dialogs/
```

## 4. Database design

Normalised to 3NF. All tables use InnoDB, primary keys, foreign keys with deliberate ON DELETE rules, UNIQUE and CHECK constraints, and indexes on lookup columns.

| Table | Purpose | Key constraints |
|---|---|---|
| `users` | every login (ADMIN / STAFF / DONOR), PBKDF2 hash | UNIQUE username, email, phone |
| `hospitals` | partner hospitals | UNIQUE (name, city) |
| `blood_banks` | banks, optionally linked to a hospital | UNIQUE license_no; FK hospital SET NULL |
| `hospital_staff` | which bank a STAFF user works at | PK = FK user_id (1-to-1) |
| `donors` | donor profile (1-to-1 with users) | UNIQUE user_id; ENUM blood_group |
| `appointments` | donation bookings | FK donor, bank |
| `donations` | each donation visit + receipt number | CHECK volume 0–500; UNIQUE receipt_no |
| `blood_inventory` | one row per unit (bag) | CHECK expiry > collection, volume > 0; UNIQUE donation_id |
| `blood_requests` | emergency requests | CHECK units 1–20, 0 ≤ allocated ≤ required |
| `donation_history` | donor activity timeline | FK donor CASCADE |
| `notifications`, `audit_logs`, `stock_thresholds` | supporting features | |

`donations` holds the transactional record of each visit. `donation_history` is the donor's timeline: registration,
bookings, availability changes and donations. Questionnaire answers are deliberately **not stored**. Only the overall result and the date are kept.

**Transactions** (`DBHelper.inTransaction`, commit/rollback): donor registration (users + donors + history),
recording a donation (donation + inventory unit + donor + history + appointment), allocating units (row locks with
`SELECT … FOR UPDATE` on the request and units), and staff account creation.

## 5. Features by role

**Public website:** live statistics from MySQL; blood availability cards for all 8 groups with low-stock status;
How it works; Find Blood (compatible stock per bank, filtered by city); donor registration with an eligibility
questionnaire; the emergency request list (priority order, contact details masked) with a submission form; About Us; SDG footer.

**Donor:** overview (donation count, last donation, next reminder, upcoming appointment, activity timeline); profile
editing; availability and contact consent; password change; donation history with downloadable receipts; booking and
cancelling appointments; donation requests their blood group can help with; blood bank directory.

**Blood bank staff** (limited to their own bank): analytics overview; inventory (add, edit, discard, run the expiry
check, filters, low-stock and expiry banners); emergency requests (priority queue, history filters, smart matching and
allocation, status changes); recording donations (creates an inventory unit and a receipt automatically); appointments;
available donors (only those who consented); reports; notifications.

**Administrator:** everything staff can do across all banks, plus an analytics dashboard with six charts (blood group availability with threshold markers,
monthly donation trend, requests by urgency, monthly wastage, inventory status, group distribution) filtered by date
range and blood group; donor management (overloaded search, details, activate/deactivate); hospitals and blood banks
CRUD; staff accounts; stock thresholds; audit logs; CSV database backup.

**Smart features:** smart blood matching (same-city banks first, then exact-group units); low-inventory warnings
against configurable thresholds; expiry management (automatic EXPIRED marking, 7-day alerts, FEFO allocation);
donor availability with consent; an emergency priority queue; in-app notifications; audit logs; reports exported as
CSV or TXT.

## 6. Java concepts and where they are used

| Concept | Where (class → what to point at) |
|---|---|
| **Classes & objects** | `model.*` (`Donor`, `BloodUnit`, `BloodRequest` …), services, controllers, UI components |
| **Inheritance** | `User` → `Donor`, `HospitalStaff`, `Admin`; `LifeLinkException` → 9 custom exceptions; `BaseController` → 8 controllers; `BasePanel` → 19 screens; `PublicPage` → public pages; `RoundedPanel` → `StatCard`, `BloodGroupCard` |
| **Abstract class** | `model.User` (abstract `getAccessibleFeatures()`, `getDashboardTitle()`); `ui.dashboard.BasePanel`; `controller.BaseController` |
| **Method overriding** | `getAccessibleFeatures`, `getDashboardTitle`, `getRoleDescription` in `Donor`/`HospitalStaff`/`Admin`; `Admin.hasPermission()` always returns true; `paintComponent` in every custom component; `compareTo` in `BloodRequest`, `MatchResult` |
| **Interfaces** | `Authenticatable` (implemented by `User`), `ReportGenerator` (6 inner classes in `ReportService`), `InventoryOperations` (`InventoryManager`), `Refreshable` (all pages), `RowMapper<T>`, `Comparable` |
| **Runtime polymorphism** | `DashboardShell` builds the sidebar from a `User` reference (`user.getAccessibleFeatures()`); `UserDAO.mapUser()` returns a `Donor`, `HospitalStaff` or `Admin` as `User`; `ReportService.generate()` calls `generators.get(type).generate()`; `BaseController.requirePermission()` |
| **Method overloading** | `DonorService.searchDonors(BloodGroup)`, `(BloodGroup, String city)`, `(int donorId)`, `(String keyword)`; `InventoryManager.addUnit(BloodUnit)` / `addUnit(Connection, BloodUnit)`; `getExpiringUnits(int)` / `(int, Integer)`; `DBHelper.query/update/insert` with and without a `Connection`; `DateUtil.format(LocalDate/LocalDateTime)` |
| **Encapsulation** | private fields + getters/setters in every model; `BloodRequest.getMaskedContact()` hides raw data |
| **static** | `BloodUnit.unitsCreatedThisSession` (synchronized static counter); `Session` (static current user + `loginCount`); `NotificationService.GENERATED` (AtomicInteger); singletons `InventoryManager.getInstance()`, `EmergencyNotificationProcessor.getInstance()`; `DBConnection` static initialiser |
| **final** | `AppConfig` (final class, final constants); `Donor.MIN_AGE/MAX_AGE`; `User.role` (final field); utility classes are `final` with private constructors |
| **ArrayList** | DAO results; `DonorService.searchDonors(String)` builds an `ArrayList<Donor>`; donation records |
| **HashMap** | `InventoryManager.stockCache` (`HashMap<BloodGroup,Integer>`); `BloodBankDAO.findAllWithStock` (`HashMap<Integer,BloodBank>`); `EnumMap`/`LinkedHashMap` for charts |
| **HashSet** | `ExpiryMonitor.alertedUnitIds`, `lowStockAlerted`; `EmergencyNotificationProcessor.processedIds`; unique donors in `DonationsPanel` |
| **Iterator** | `DonorService.searchDonors(String)`; `CollectionUtils.filter` / `removeIf` (`Iterator.remove()`) |
| **Generics** | `GenericTableModel<T>`, `StyledTable<T>`, `ModernComboBox<T>`, `RowMapper<T>`, `DBHelper.query<T>()` / `inTransaction<T>()`, `AsyncTask.run<T>()`, `CollectionUtils.filter<T>()` / `countBy<T,K>()` |
| **Enumerations** | `BloodGroup` (with compatibility logic), `RequestStatus` (`canTransitionTo` state machine), `UrgencyLevel` (priority), `DonationStatus`, `UnitStatus`, `AppointmentStatus`, `Role`, `Feature`, `ReportType`, `NotificationType`, `Gender` |
| **Exception handling** | custom checked hierarchy under `exception/`; `InsufficientBloodInventoryException` carries the available count, so the UI offers a partial allocation; `DonorNotEligibleException` lists reasons; try-with-resources everywhere in JDBC; rollback in `DBHelper.inTransaction` |
| **Multithreading** | `ExpiryMonitor extends Thread` (daemon, periodic: expiry, alerts, low stock); `EmergencyNotificationProcessor implements Runnable` with a `PriorityBlockingQueue` (producer/consumer); `AsyncTask` (SwingWorker) keeps the UI responsive; `synchronized` methods in `InventoryManager`, `volatile` flags, a synchronized `HashSet` |
| **File handling** | `FileExporter` (`BufferedWriter` over `FileOutputStream`, UTF-8) for CSV/TXT reports and receipts; `BackupService` writes every table to CSV; `DBConnection` reads `db.properties` with a `BufferedInputStream` |
| **String handling** | `StringUtils` (normalise/mask phone, mask e-mail, title case, CSV escape, padding); `Validator` (regex for e-mail, phone, name, username); keyword search in `DonorService` |
| **Packages** | `model`, `controller`, `service`, `database`, `exception`, `interfaces`, `enums`, `ui`, `utilities` |
| **JDBC** | `PreparedStatement` only (no string-built user input); generated keys; transactions; row locking |

## 7. Security and validation

* Passwords use **PBKDF2-HMAC-SHA256**, a random 16-byte salt and 65,536 iterations, with a constant-time comparison (`PasswordUtil`).
* E-mail, phone (10–15 digits), name, username, password strength, dates and quantities are validated (`Validator`, controllers).
* Duplicate donors are blocked by username, e-mail or phone (in code and with UNIQUE constraints).
* Inventory can never go negative: units are rows, allocation locks rows and the CHECK constraints are enforced.
* Role-based access: `BaseController.requirePermission()` / `requireAdmin()`. Staff can only modify their own bank's records.
* Privacy: public pages mask contact numbers and patient references; staff see donor phones only with the donor's consent; admin lists mask phone and e-mail; backups redact password hashes; questionnaire answers are never stored.
* Every important action is written to `audit_logs`.

## 8. Demo script for the viva (about 5 minutes)

1. Launch the app. Show the home page: live stats, availability cards, the emergency section and the SDG footer.
2. **Become a Donor**: fail the questionnaire (for example, a recent tattoo) to show `DonorNotEligibleException`. Then register successfully.
3. Log in as `staff.pune`. In **Emergency Requests**, Critical requests are at the top of the priority queue. Double-click the pending O+ request from Riverside General Hospital to show smart matching, then allocate from your bank. Try the A− request too: if your bank is short, the partial-allocation prompt appears.
4. **Donations**, then **Record donation** for `D-1`: a receipt is generated and inventory increases.
5. **Inventory**: show the expiry banner, discard a unit and run the expiry check.
6. Log in as `admin`. Show **Analytics** with date and group filters, then **Reports**: generate the wastage report and export it as CSV. Show **Audit Logs**, which record everything you just did.
7. Run `SelfTest` to show the 34 automated checks.

## 9. Troubleshooting

| Problem | Fix |
|---|---|
| "MySQL Connector/J not found" | Add `mysql-connector-j` to `lib/` and the classpath, or use Maven |
| "Access denied for user" | Fix `db.user` / `db.password` in `config/db.properties` |
| "Unknown database lifelink_db" | Run `database/schema.sql` first |
| `config/db.properties not found` | Set the run configuration's working directory to the project folder |
| Public Key Retrieval error | Keep `allowPublicKeyRetrieval=true` in the URL (already set) |
| Tiny UI on a high-DPI screen | Run with `-Dsun.java2d.uiScale=1.5` |
