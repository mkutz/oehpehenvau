# transit-data-access Specification

## Purpose

Defines how the app talks to its timetable source: identifying itself as the source's usage policy requires, and reporting failures so the app can tell the rider what went wrong.

## Requirements

### Requirement: Identifying the app
Every request to the timetable source SHALL send a `User-Agent` with the app's name, its version and a way to contact the project, as the Transitous usage policy requires.

#### Scenario: User-Agent of a search
- **WHEN** version 0.1.0 of the app searches for a place
- **THEN** the request's `User-Agent` names the app as Oehpehenvau (headers allow no umlauts), version 0.1.0 and the project's website

### Requirement: Kinds of failure
A request that fails SHALL report one of these kinds: no connection to the source, the source failing or overloaded, or the request rejected as invalid. It SHALL never report a failure as an empty result.

#### Scenario: No network
- **WHEN** the phone has no network and the rider searches a journey
- **THEN** the search reports that the source cannot be reached

#### Scenario: Source failing
- **WHEN** the source answers a journey search with a server error
- **THEN** the search reports that the source failed

#### Scenario: Source overloaded
- **WHEN** the source answers with "too many requests"
- **THEN** the search reports that the source is overloaded

#### Scenario: Request rejected
- **WHEN** the source rejects a journey search as invalid, for example with a start it cannot place
- **THEN** the search reports the request as rejected, with the source's message

### Requirement: Unknown fields tolerated
Answers of the source with fields or values the app does not know SHALL still be read, so the source can add to its answers without breaking the app.

#### Scenario: Answer with a new field
- **WHEN** the source adds a field the app does not know to every leg of a journey
- **THEN** the journey search returns the connections as before
