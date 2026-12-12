# APU-HRMS — APU Hotel Room Management System

CT027-3-3-EPDA Individual Assignment — JEE multi-tier web application.

## Architecture

| Tier | Technology | Location |
|------|------------|----------|
| Presentation | JSP + JSTL + Servlets (login/validation), JSF 2.2 + PrimeFaces 6.2 (role dashboards) | `src/main/webapp`, `com.apu.hrms.web` |
| Business | Stateless Session EJBs (services + business rules) | `com.apu.hrms.service` |
| Database access | Stateless Session EJB façades (AbstractFacade pattern) + JPA entities | `com.apu.hrms.facade`, `com.apu.hrms.entity` |
| Database | JavaDB (Derby) via GlassFish's built-in `jdbc/__default` datasource | schema auto-generated from entities |

## Build & deploy

1. Open the project in NetBeans (**File → Open Project**, it is a Maven WAR project)
   or build from the command line: `mvn clean package`.
2. Deploy `target/APU-HRMS.war` to GlassFish 4.x / Payara 4.x
   (right-click project → Run in NetBeans, or drop the WAR into
   `glassfish/domains/domain1/autodeploy`).
3. Make sure the JavaDB database is started (NetBeans starts it automatically;
   otherwise Services → Databases → JavaDB → Start Server).
4. Browse to **http://localhost:8080/APU-HRMS/**.

On the first deployment the JPA entities create all tables automatically and the
`StartupBean` seeds the demo dataset. To keep data across redeployments, change
`javax.persistence.schema-generation.database.action` in
`src/main/resources/META-INF/persistence.xml` from `drop-and-create` to `none`
after the first successful run.

## Demo accounts (seeded automatically)

| Role | Username | Password |
|------|----------|----------|
| Manager (pre-registered) | `manager1` | `Manager@123` |
| Counter staff | `staff1`, `staff2` | `Staff@123` |
| Housekeepers | `hk01` … `hk05` | `Hk@12345` |
| Customers | `cust1` … `cust10` | `Cust@123` |

Seed data also includes 50 rooms (5 floors × 10 rooms @ RM250/night),
5 completed bookings with payments/receipts, 2 ongoing (checked-in) bookings,
3 completed + 1 pending cleaning task, housekeeper feedback and customer comments.

## Additional features implemented

1. Salted SHA-256 password hashing (`PasswordUtil`) — no plain-text passwords.
2. Role-based `AuthorizationFilter` with session-fixation protection and
   no-cache headers on authenticated pages.
3. Graphical reporting — PrimeFaces pie chart of live room occupancy.
4. Printable receipt with print stylesheet (`@media print`).
5. Double-booking prevention + 5-day booking window enforced in the business tier.
6. Soft-delete of user accounts so historical bookings keep their references.
