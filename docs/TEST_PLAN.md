# BookVault — one-page risk-based test plan

**Objective:** Verify book browsing, authentication, collection CRUD, API-to-UI consistency, inventory quality and local performance.
**Scope:** Local Java website, UI/BDD/API tests, SQLite catalog ETL and authorized localhost load tests. Production service, payment and external load tests are out of scope.
**Tools:** Java Selenium, TestNG, POM, Cucumber, REST Assured, Postman, JMeter, JDBC/SQLite, Jenkins, Git.
**Environment:** IntelliJ IDEA, full JDK 17+, Chrome, Maven, localhost:8000. Use unique test accounts.
**Entry:** App health is UP, catalog seeded, dependencies installed. **Exit:** Planned cases executed; P0 results reviewed; real reports generated; issues documented.
**Risks:** Browser driver mismatch, network dependency downloads, missing service, duplicate data. Mitigate with health check, explicit waits and isolated test accounts.

| ID | Scenario | Priority | Module |
|---|---|---|---|
| 01 | Home to catalog navigation | P0 | UI |
| 02 | Register with valid password | P0 | UI |
| 03 | Reject weak password | P1 | UI/API |
| 04 | Valid login | P0 | UI |
| 05 | Invalid credentials | P0 | UI/API |
| 06 | Search and check ISBN/title | P0 | UI/API |
| 07 | Pagination and empty results | P1 | UI |
| 08 | Add book and accept alert | P0 | UI/BDD |
| 09 | Cancel removal and confirm deletion | P0 | UI |
| 10 | Browser alert, modal | P1 | UI |
| 11 | Generate bearer token and validate CRUD | P0 | API/Postman |
| 12 | Unauthorized 401 and forbidden 403 | P0 | API |
| 13 | Invalid ISBN 404 and duplicate 409 | P1 | API |
| 14 | API changes reflected in Selenium profile | P0 | Hybrid |
| 15 | Clean source/target reconciliation | P0 | ETL |
| 16 | Duplicate ISBN, invalid stock/title/price | P0 | ETL |
| 17 | Database primary key/check constraints | P0 | SQL/JDBC |
| 18 | Price drift detection (>25%) | P0 | ETL |
| 19 | Local CSV/correlated load and spike | P0 | JMeter |
| 20 | Layout and navigation labels | P2 | Manual |

**Execution mode:** The normal UI run is one sequential signed-in workflow. Run isolated negative UI checks separately using testng-regression.xml. API, BDD and ETL suites can be run independently.

**Deliverables:** Working project, TestNG/Cucumber reports, Postman results, ETL report, local JMeter HTML, GitHub repository, Jenkins archived artifacts.
