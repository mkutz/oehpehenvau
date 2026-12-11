# spec-checks Specification

## Purpose
Keeps the specs valid and every scenario tied to a test, or to a stated way it is checked otherwise, so a change cannot quietly leave specified behavior unverified.

## Requirements

### Requirement: Tests tied to scenarios by name
A test SHALL count for a scenario when its name starts with the scenario's name, ignoring case and punctuation, or when it is marked with the scenario's name. For a scenario name of fewer than three words, only a test of exactly that name or a marked test SHALL count. A marker or an entry of the list MAY also name the requirement, as `<requirement> / <scenario>`; it SHALL then count only for the scenario of that name in that requirement.

#### Scenario: Test named after the scenario
- **WHEN** the scenario "Missed transfer at the main station" has the test `Missed transfer at the main station shows the next train`
- **THEN** the scenario counts as tested

#### Scenario: Test marked with the scenario
- **WHEN** the scenario "Delay breaks the connection" has no test of that name, but a test is marked `// Scenario: Delay breaks the connection`
- **THEN** the scenario counts as tested

#### Scenario: Short scenario name
- **WHEN** the scenario "Cancelled" has no test of exactly that name and no marked test, and a test is named `cancelled train is crossed out`
- **THEN** the scenario does not count as tested

#### Scenario: Scenario name in two requirements
- **WHEN** "Screen locked" is a scenario of both "Live Activity while underway" and "Live Activity when the plan fails", a test is marked `// Scenario: Live Activity when the plan fails / Screen locked`, and the list has "Screen locked" as checked on the devices
- **THEN** the scenario of "Live Activity when the plan fails" counts as tested, the one of "Live Activity while underway" as checked on the devices, and the entry is not reported as having a test

### Requirement: Test names in Kotlin and Swift
A test's name SHALL be the name of a Kotlin or Swift function written in backticks, or the display name of a Swift Testing test. Kotlin tests SHALL be read from the test source sets, Swift tests from the Xcode test targets, whose folders end in `Tests`.

#### Scenario: Swift test named after the scenario
- **WHEN** the scenario "Bus left without the rider" has the Swift test `@Test("Bus left without the rider offers the next bus")`
- **THEN** the scenario counts as tested

### Requirement: Every scenario has a test or a stated check
The build SHALL fail when a scenario of the specs has neither a test nor an entry in the list of scenarios checked otherwise, naming the capability, requirement and scenario of each one. Every entry of the list SHALL say how the scenario is checked.

#### Scenario: Scenario without a test
- **WHEN** a commit adds the scenario "Walking route through a park" to `journey-planning` without a test and without an entry in the list
- **THEN** the build fails, naming `journey-planning`, the requirement and the scenario

#### Scenario: Scenario checked on the devices
- **WHEN** the scenario "Now line moves" has no test and the list has it under `connection-results` as checked on the devices
- **THEN** the build passes

#### Scenario: Entry without a way of checking
- **WHEN** the list has an entry with a scenario name but nothing on how it is checked
- **THEN** the build fails, naming the entry

### Requirement: The list of scenarios checked otherwise stays true
The build SHALL fail on an entry of the list whose scenario no longer exists in the capability it is listed under, and on an entry whose scenarios all have a test, naming the entry.

#### Scenario: Scenario renamed
- **WHEN** a change renames a scenario listed as checked on the devices, and the list still has the old name
- **THEN** the build fails, naming the entry with the old name

#### Scenario: Scenario tested later
- **WHEN** a test is added for a scenario the list has as checked on the devices
- **THEN** the build fails until the entry is removed

### Requirement: Scenarios of a change checked before archiving
The scenario check SHALL be able to check the scenarios a change adds or modifies, with the tests and the list as they are, so a change's scenarios without a test show before it is archived.

#### Scenario: Change with a scenario still untested
- **WHEN** the check is run for a change whose spec delta adds two scenarios, one of them with a test
- **THEN** it fails, naming the other scenario

### Requirement: Specs checked on every push
Every push to main and every pull request SHALL validate the specs and the active changes with OpenSpec and run the scenario check, also when the push changes only Markdown.

#### Scenario: Commit changing only a spec
- **WHEN** a commit changes only `openspec/specs/spec-checks/spec.md` and leaves a requirement without a scenario
- **THEN** the Specs workflow fails on it

#### Scenario: Valid specs
- **WHEN** a commit changes a spec, the specs are valid and every scenario has a test or an entry in the list
- **THEN** the Specs workflow passes
