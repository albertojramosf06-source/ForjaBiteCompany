# Project Instructions

This repository contains a university software engineering project for a housing rental platform.

## Technology

- Java
- Maven
- Spring Boot
- Spring Data JPA
- JUnit

## Architecture

Prefer a layered architecture:

Controller -> Service -> Repository -> Persistence

Business logic should not be placed directly in controllers.

## Development process

Before implementing a task:

1. Read the related issue and its acceptance criteria.
2. Inspect the relevant repository files.
3. Propose an implementation plan.
4. Identify affected components and possible risks.
5. Do not make changes until the plan has been reviewed.

After implementation:

1. Build the project.
2. Execute the relevant tests.
3. Explain the changes performed.
4. Report any unresolved problem or assumption.

## Restrictions

- Do not invent requirements.
- Do not silently change architecture.
- Do not remove tests to make the build pass.
- Do not integrate or approve changes.

## Review persistence implementation

When reviewing persistence, inspect entities, repositories, services and controllers.
Check generated identifiers, nullability, unique constraints and any relationships
against the issue. Keep business logic outside controllers. Review JPA/H2
dependencies and configuration. Do not invent relationships or expand scope.
Report verification results and limitations. The human team runs verify, reviews
the diff and decides; the agent must not approve or integrate its own changes.

## Skill S5 - Review change before integration

Use this skill before proposing that a Pull Request be integrated into main.
The purpose is to prepare a rigorous human review, not to replace the reviewer.

Checks before integration

1. Read the linked issue and its acceptance criteria. Identify what the change must accomplish and verify that the proposed change addresses that scope.
2. Inspect the Pull Request diff. Confirm that it is limited to the issue, that relevant files have been reviewed and that unrelated or temporary files are not included. Flag unexpected architectural or dependency changes.
3. Check build verification using the project's Maven Wrapper   (.\mvnw.cmd clean verify on Windows or ./mvnw clean verify on Linux/macOS).
    Report the actual command and outcome. If verification was not executed or evidence is missing, state that explicitly; never assume BUILD SUCCESS.
4. Inspect affected documentation, including the README.md, technical decisions and diagrams when relevant. Identify any required updates.
5. Identify technical debt, known limitations, unresolved defects and dependencies on other work. Do not hide or silently dismiss failures.
6. Provide a concise review report covering the issue, acceptance criteria, files and scope reviewed, build evidence, documentation, risks, limitations
    and any actions required before integration
  

   Mandatory boundaries

- Do not approve Pull Requests or act as the human reviewer.
- Do not merge changes into main.
- Do not conceal failures or report unperformed checks as successful.
- Do not change code or expand the issue scope merely to make the review pass.
- Leave approval and integration decisions to the human team after it reviews the diff and verifies the evidence.

### Skill S6 - Review JUnit tests

Use this skill when implementing or reviewing automated tests.

1. Read the related issue, acceptance criteria and relevant entries in `TEST_PLAN.md`.
2. Inspect the production code and the affected test classes.
3. Check that each relevant test protects a clear behavior or criterion.
4. Review whether the test uses suitable valid, invalid or boundary data when applicable.
5. Check that assertions verify meaningful outcomes and are not trivially always true.
6. Review whether the test scope is appropriate and avoids unnecessary coupling to implementation details.
7. Check that the test name clearly describes the behavior being verified.
8. Execute the relevant Maven test or verification command.
9. Summarize:
   - what behavior is protected;
   - any weak, fragile or missing test;
   - assumptions or pending questions.

Do not:

- remove or disable tests to make the build pass;
- weaken assertions to obtain a green result;
- change production requirements to fit the test;
- hide failing tests or verification errors;
- add unrelated functionality;
- approve or integrate changes automatically.

Human review is required before integration.

### Skill S7 - Software verification

Use when reviewing tests, Maven, Surefire or JaCoCo.

1. Read issue and TEST_PLAN.md.
2. Inspect existing tests.
3. Interpret test/verify and reports.
4. Relate coverage to requirements.
5. Propose changes before editing.
6. Wait for human approval.

Never delete tests, weaken asserts or chase coverage only.

### Skill: Software quality analysis

Use when reviewing SonarQube results, quality issues or technical debt.

1. Read QUALITY_PLAN.md.
2. Inspect issue, rule and affected code.
3. Explain why the issue appears.
4. Evaluate its real impact.
5. Relate it to quality objectives and debt.
6. Propose alternative treatments.
7. Identify risks and regression tests.
8. Recommend an action.
9. Wait for human approval.
