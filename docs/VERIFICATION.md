# Validation record

## Checks executed in the build environment
- Java server/ETL main sources compiled using the available Java 21 compiler module with Java 17 source/target flags. A full JDK is needed for the Maven --release 17 build.
- All seven individual HTML pages served by the local Java server; JavaScript and CSS assets resolve.
- Registration, authentication, book listing/search, add/remove, duplicate ISBN prevention and negative HTTP responses verified through local HTTP requests.
- Java data-quality rules for clean feed (8 accepted of 8, no duplicates/invalid rows; approximately 5.95% price drift), bad feed and synthetic >25% drift checks.
- SQL query logic independently inspected/exercised with SQLite for the clean/bad fixtures; this does not substitute for JDBC execution.
- HTML static Page Object ID locator matching, XML/JMX/JSON parsing, JavaScript syntax and ZIP integrity checks.

## Execution pending
Maven and its external dependencies, a working Chrome executable, JMeter and Jenkins are not present in this environment. Actual Selenium/TestNG, Cucumber, REST Assured, Postman, SQLite JDBC and JMeter/Jenkins execution is not claimed. Run the listed modules in IntelliJ and the relevant tools; use actual generated reports.

This is a local app, not public DemoQA. No public load testing, GitHub push or Jenkins deployment was performed. The requested Java-only automation retains separate HTML pages, excludes Python/PyTest and Playwright and does not include a standalone OpenAPI documentation file.

## Sequential UI revision
- Added one SequentialUiTest class, with one @BeforeClass browser creation, one successful registration and login, eleven chained TestNG methods, and one @AfterClass cleanup.
- Default testng.xml and testng-ui.xml reference only the sequential class; testng-all.xml and the isolated negative suite are optional.
- Static validation of the dependency chain, XML class references and newly used navigation locators passed. Java dependency-based execution remains pending; no real browser run is claimed.
