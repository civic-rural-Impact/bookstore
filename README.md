# BookVault — Sequential Java QA Project (One Login)

Seven individual HTML pages, Java backend, Java Selenium, TestNG and Page Object Model. Additional modules: Cucumber BDD, REST Assured, Postman, JMeter, Java ETL/SQLite JDBC, SQL/DB validation and Jenkins CI/CD with an Agile plan. No Python/PyTest or Playwright. The application is an original local training app based on BookVault requirements; it is not the public DemoQA service.


## Latest reported automation result

| Suite | Total | Passed | Failed | Skipped | Pass rate |
|---|---:|---:|---:|---:|---:|
| Default Suite — SequentialUiTest | 11 | 11 | 0 | 0 | 100% |

```text
Default Suite
Total tests run: 11, Passes: 11, Failures: 0, Skips: 0
===============================================

Process finished with exit code 0
```

The result above is from the user's TestNG console output. The default sequential run verifies one registration, one login, catalog browsing/search, adding/removing a book, alerts/modals and logout. The two configuration methods, setUp and tearDown, are not counted in the 11 tests. No results were supplied for the separate regression, BDD, API, ETL, hybrid, JMeter, Postman or Jenkins runs.

## Capstone documentation

Place these three files in the root of the project (beside pom.xml), replacing the old README with this one:

- [Fixed HTML QA report](BookVault_Static_QA_Report.html) — open directly in Chrome; results are already embedded, with no XML import step.
- [Word test documentation](BookVault_Static_Test_Documentation.docx) — one-page plan, 11 scenarios, 34 detailed cases, supplied UI execution results, and seven application page previews.

The visual previews are source-based renders rather than actual Chrome screenshots. For formal run evidence, capture screenshots from your live browser and IntelliJ's TestNG results.

## 1. Start the website
1. Extract the ZIP and open the **BookVault_Sequential_Java_QA** folder in IntelliJ IDEA (the folder containing pom.xml).
2. Select a full JDK 17+ (JDK 23 is suitable). Reload Maven dependencies.
3. Open **src/main/java/bookvault/app/BookVaultApplication.java** and run its main method.
4. Leave the server running. Open http://127.0.0.1:8000 in Chrome.

You do not need to run each backend class separately. Java provides the login, catalog and book-collection logic. User accounts and collections reset when the local app restarts; the catalog ETL database is independent from live user collections.

| Page | URL |
|---|---|
| Home | http://127.0.0.1:8000/index.html |
| Registration | http://127.0.0.1:8000/register.html |
| Login | http://127.0.0.1:8000/login.html |
| Catalog | http://127.0.0.1:8000/books.html |
| Book details | http://127.0.0.1:8000/book-details.html?isbn=9781449325862 |
| Profile | http://127.0.0.1:8000/profile.html |
| Alerts | http://127.0.0.1:8000/alerts.html |

Demo user: **student** / **Student@123**. Register your own user for manual practice. Open pages through the running server because forms call the Java backend. Each form and static element is directly present in its own HTML file; JS renders only dynamic data and interactions.

## 2. Run the automation in IntelliJ
Install Chrome; Selenium Manager normally resolves the matching driver if it can reach the download server. For offline setup, provide a compatible ChromeDriver and use the VM option -Dwebdriver.chrome.driver=C:/drivers/chromedriver.exe.

| Right-click and Run | What it executes |
|---|---|
| testng.xml | Main sequential UI workflow (one browser, one registration, one successful login) |
| testng-ui.xml | Same sequential Java Selenium + TestNG workflow (11 steps) |
| testng-all.xml | Optional complete Java suite; additional BDD/hybrid sessions are independent |
| testng-regression.xml | Optional isolated negative UI cases (3 tests) |
| testng-bdd.xml | Only Cucumber (2 Scenario Outline examples) |
| testng-api.xml | Only REST Assured (10 tests) |
| testng-etl.xml | Java ETL & SQLite DB validation (4 tests; web server not required) |

SequentialUiTest is the main class. Run it directly in IntelliJ to execute all 11 dependent steps. The optional all suite has 28 expected invocations before any failures/skips. Standalone negative cases open separate browsers and do not belong to the successful signed-in sequence.

Second-terminal commands, if Maven is installed:
```powershell
mvn test
mvn test -Pall
mvn test -Pregression
mvn test -Pui
mvn test -Pbdd
mvn test -Papi
mvn test -Petl
mvn test -Dheadless=true
```
Do not run Maven clean while the app uses target/classes; stop it first. Use the IntelliJ Maven tool window if mvn is not on PATH.

Reports: target/surefire-reports/index.html (TestNG Maven report), target/cucumber-report.html, target/cucumber-report.json. IntelliJ's native runner displays its own test results. These files are generated after execution.

## 3. Understand the simple structure

```
BookVault_Sequential_Java_QA/
├── src/main/
│   ├── java/bookvault/
│   │   ├── app/          Java application (start BookVaultApplication)
│   │   └── etl/          CatalogEtl, InventoryRow, QualityRules
│   └── resources/
│       ├── web/          Seven separate HTML files + css/ + js/
│       └── data/         Clean, bad and previous catalog JSON
├── src/test/
│   ├── java/bookvault/
│   │   ├── pages/        Selenium locators and reusable actions
│   │   ├── tests/        TestNG tests and browser setup
│   │   ├── bdd/          Cucumber hooks, steps and runner
│   │   └── api/          REST Assured client and API tests
│   └── resources/features/
├── postman/             Importable collection
├── jmeter/              Local load/spike plans and keywords
├── etl/                 SQL queries for inventory validation
├── docs/                Test plan, Agile plan, verification
├── pom.xml
├── testng*.xml (default sequential, optional modules)
└── Jenkinsfile
```

## 4. Selenium + POM + TestNG workflow

**SequentialUiTest** runs @BeforeClass once → creates one ChromeDriver → the same driver is passed into all Page Objects → 11 dependent methods execute → @AfterClass quits the browser once.

| Step | Method | Action |
|---|---|---|
| 1 | verifyHomePage | Open home, navigate to registration |
| 2 | verifyRegistration | Register a unique account once |
| 3 | verifyLogin | Sign in once, verify user |
| 4 | verifyBookStore | Browse catalog and pagination |
| 5 | verifyBookSearch | Search and validate selected book |
| 6 | verifyAddBook | Add book, accept alert, open profile |
| 7 | verifyProfile | Verify book in same user's profile |
| 8 | verifyCancelRemoval | Cancel removal, verify book remains |
| 9 | verifyRemoveBook | Remove book, verify, open UI lab |
| 10 | verifyAlertsAndModal | Handle alert and modal, return to profile |
| 11 | verifyLogout | Verify same user and logout |

Each method depends on the immediately preceding method. If a prerequisite fails, TestNG skips downstream steps and closes the browser in the cleanup method. The UI workflow is deliberately stateful for this demo; the old independent classes remain available for regression practice. The Cucumber and hybrid modules create independent browser sessions and may sign in separately when they are run. POM's small BasePage contains common waits; each page contains its own locators.

Cucumber uses the same page classes. A feature file maps to CollectionSteps; Hooks starts/closes the browser; RunCucumberTest generates the report. The provided BDD runner is sequential.

## 5. REST Assured & Postman
Start app and run BookApiTest or testng-api.xml. The reusable ApiClient stores HTTP methods and data builders. Tests cover catalog GET, ISBN search, registration, token generation, collection add/read/remove, duplicate and 400/401/403/404/409 negatives. HybridTest registers an account by API, signs into the UI, alters the collection through API, refreshes Selenium and asserts the changes.

| Method | Local API |
|---|---|
| POST | /Account/v1/User |
| POST | /Account/v1/GenerateToken |
| GET | /BookStore/v1/Books |
| GET | /BookStore/v1/Book?ISBN=9781449325862 |
| POST | /BookStore/v1/Books |
| GET | /Account/v1/User/{userId} |
| DELETE | /BookStore/v1/Book |

Registration and token request body: {"userName":"new_unique_user","password":"Student@123"}. Use the returned userId and token. Protected requests need Authorization: Bearer TOKEN. Add body: {"userId":"actual_id","collectionOfIsbns":[{"isbn":"9781449325862"}]}. Delete body: {"userId":"actual_id","isbn":"9781449325862"}.

In Postman, Import postman/BookVault.postman_collection.json. Run the collection in order; scripts set username, userId and token automatically. Nine requests include post-delete verification. The collection and API table replace the need for an additional OpenAPI file; no hosted Swagger UI is included.

## 6. Java ETL + SQL/DB validation
Run **src/main/java/bookvault/etl/CatalogEtl.java** in IntelliJ, or:
```powershell
mvn compile exec:java "-Dexec.mainClass=bookvault.etl.CatalogEtl"
```
Workflow: catalog.json → SQLite staging → validate/transform → fact_inventory → reconciliation and drift report.

Output: target/etl/inventory.db and target/etl/inventory.db.report.json. Open the SQLite database in an SQLite client or IntelliJ Database tools (if available) and execute etl/inventory_checks.sql. No MySQL or separate database server is required.

Bad data practice:
```powershell
mvn compile exec:java "-Dexec.mainClass=bookvault.etl.CatalogEtl" "-Dexec.args=src/main/resources/data/catalog_bad.json target/etl/bad.db"
```
Expected failure: report flags duplicate/invalid rows; command intentionally fails after writing the database and report. InventoryEtlTest also verifies JDBC query results, primary key and stock constraints, and price drift. ETL tests use isolated temporary databases.

## 7. JMeter performance testing (localhost only)
Your application must be running. Open jmeter/book-search.jmx in JMeter GUI to see the plan. The load plan has 20 local users, 10-second ramp-up and three iterations. The spike plan ramps 20 users in one second. Both use CSV keywords, extract an ISBN from the catalog response, make a correlated book-detail request and check search duration/JSON.

Run from the jmeter folder (use the full path to jmeter.bat if it isn't in PATH):
```powershell
cd jmeter
jmeter -n -t book-search.jmx -l load.jtl -e -o report-load
jmeter -n -t book-search-spike.jmx -l spike.jtl -e -o report-spike
```
Use new results and HTML directories on each execution. Open report-load/index.html after execution. Both plans are fixed to 127.0.0.1:8000; do not run load tests against public DemoQA or third-party systems without explicit authorization.

## 8. GitHub, Jenkins CI/CD and Agile
Initialize a new public/private repository you control:
```powershell
git init
git add .
git commit -m "BookVault Java QA project"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```

In Jenkins, create a Pipeline job → Pipeline script from SCM → Git repository URL → script path Jenkinsfile. Configure a Windows or Linux agent with JDK, Maven, Chrome/driver and JUnit publisher; PowerShell on Windows or curl/shell on Linux. The pipeline builds, starts the local app, runs the optional all Java suite headlessly (including separate BDD/hybrid sessions), runs ETL, packages the app and archives actual reports/JAR as continuous-delivery artifacts. No production deployment or remote load test is configured. Jenkins and Postman/JMeter runs are independent.

Read docs/AGILE.md for user stories, sprint plan, acceptance criteria and defect template. Read docs/TEST_PLAN.md for prioritized test scenarios and docs/VERIFICATION.md for actual validation and limitations.
