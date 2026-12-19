# Agile process — BookVault QA

## Product goal
Ensure customers can safely manage their book collection and catalog inventory remains consistent.

## User stories and acceptance criteria

| ID | User story | Acceptance criteria | Priority |
|---|---|---|---|
| US-01 | As a visitor, I want to register and sign in | Valid account can login; invalid credentials are rejected | P0 |
| US-02 | As a reader, I want to search the catalog | Title/ISBN matches expected data; no results are handled | P0 |
| US-03 | As a reader, I want to add/remove a book | Collection reflects changes; alert and confirmation work | P0 |
| US-04 | As a QA engineer, I want to test API access | Authenticated CRUD works; invalid access returns correct errors | P0 |
| US-05 | As a QA engineer, I want to validate inventory | Counts reconcile; duplicates/invalid values are rejected; drift flagged | P0 |
| US-06 | As a QA engineer, I want a local performance baseline | CSV search and detail correlation succeed; actual timings are recorded | P0 |
| US-07 | As a team member, I want continuous testing | Jenkins builds, tests and archives real artifacts | P1 |

## Proposed sprint plan (not a claim that sprints were performed)

| Sprint | Planned work | Deliverable |
|---|---|---|
| 1 | Review requirements, test plan, setup Java and catalog pages | Manual flows and prioritized plan |
| 2 | Selenium POM, TestNG, Cucumber and API testing | Test source, reports and Postman collection |
| 3 | Java ETL, SQL validation, local JMeter plan | Inventory DB and quality/performance reports |
| 4 | Jenkins, GitHub, regression, bug triage and viva | Versioned code and verified demo |

## Suggested roles
UI testing lead; API and performance lead; data/SQL lead; CI/reporting lead. Team members can share roles. Use a Daily Scrum (what was done, next work, blockers), sprint review and retrospective.

## Definition of Done
Code reviewed, assertions confirmed, actual tests executed or blockers reported, defects tracked, README updated and reports archived.

## Defect template
| Field | Fill when observed |
|---|---|
| Bug ID and summary | |
| Severity / priority | |
| Environment / build | |
| Steps to reproduce | |
| Expected behavior | |
| Actual behavior/evidence | |
| Status and assignee | |

No fake bug reports, execution results or user-story completions are claimed. AI assistance was used to create and organize code, test data and docs; human review and execution must be completed by the team.
