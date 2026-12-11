# journey-planning Specification

## Purpose

Finds the connections between two places at a time, with planned and live times, and keeps a chosen connection up to date.

## Requirements

### Requirement: Connections between two places
A journey search SHALL take a start and a destination, each a found place or a position, and return connections ordered by departure. Each connection SHALL have its departure, arrival, duration, number of transfers and legs; each leg its kind, line name, direction, from and to stop with times and tracks.

#### Scenario: Connection with one train
- **WHEN** the rider searches from Berlin Hauptbahnhof to Zoologischer Garten and the source returns a walk, the S5 towards Westkreuz and a walk
- **THEN** the connection has three legs, no transfer, and the S5 leg departs from track 16 at Berlin Hauptbahnhof

#### Scenario: Journey from the rider's position
- **WHEN** the rider searches from their current position to a stop
- **THEN** the search asks the source from that position, and the first leg is the walk to the first stop

### Requirement: Departure or arrival time
A journey search SHALL find connections departing at or after a given time, or arriving at or before it, and default to departing now.

#### Scenario: Arrival by a time
- **WHEN** the rider searches for an arrival by 19:00
- **THEN** the search asks the source for connections arriving by 19:00

#### Scenario: Departure now by default
- **WHEN** the rider searches without a time
- **THEN** the search asks the source for connections departing now

### Requirement: Earlier and later connections
Each journey search result SHALL allow asking for the next earlier and the next later connections of the same search, so the results can be extended in both directions.

#### Scenario: Later connections after the first ones
- **WHEN** the rider has the first connections of a search and asks for later ones
- **THEN** the source is asked for the connections after the last of them, with the same start, destination and options

### Requirement: Planned and live times
Each departure and arrival of a leg SHALL have its planned time and, where the source has live data, its live time and the delay in whole minutes; a time without live data SHALL be marked as planned only.

#### Scenario: Delayed departure
- **WHEN** the S5 is planned to depart at 13:34 and live data says 13:35
- **THEN** the leg departs at 13:35, planned 13:34, with a delay of 1 minute, marked as live

#### Scenario: Time without live data
- **WHEN** the source has no live data for a bus
- **THEN** its times are the planned times and marked as planned only

### Requirement: Cancelled legs and connections
A cancelled leg SHALL be marked as cancelled, and a connection with a cancelled leg SHALL be marked as cancelled too.

#### Scenario: Cancelled train in a connection
- **WHEN** the source marks the second train of a connection as cancelled
- **THEN** that leg and the connection are marked as cancelled

### Requirement: Line kinds
Each leg SHALL have one line kind: walk, S-Bahn, U-Bahn, tram, bus, regional train, long-distance train, ferry or other. The kinds the source distinguishes further SHALL be mapped onto these, so the apps can colour lines by the German conventions.

#### Scenario: Kinds of trains
- **WHEN** the source gives the modes suburban, subway, regional rail, regional fast rail, high-speed rail, long-distance and night rail
- **THEN** the line kinds are S-Bahn, U-Bahn, regional train, regional train, long-distance train, long-distance train and long-distance train

#### Scenario: Kinds of road and water
- **WHEN** the source gives the modes bus, coach, tram, ferry and walk
- **THEN** the line kinds are bus, bus, tram, ferry and walk

#### Scenario: Unknown mode
- **WHEN** the source gives a mode the app does not know, such as a cable car
- **THEN** the line kind is other

### Requirement: Line colour from the source
A leg SHALL carry the line's own colour when the source has one, so an app can show it next to the colour of the line kind.

#### Scenario: S5 with its colour
- **WHEN** the source gives the S5 the colour eb7405
- **THEN** the leg's line colour is that colour

### Requirement: Refreshing a chosen connection
A connection SHALL be fetched again with current live data, keeping its legs, so the detail and navigation screens can show it up to date.

#### Scenario: Connection refreshed with a new delay
- **WHEN** a found connection is refreshed and its train is now 3 minutes late
- **THEN** the refreshed connection has the same legs and the train's departure is 3 minutes late

#### Scenario: Connection that cannot be refreshed
- **WHEN** a connection is refreshed and the source no longer knows it
- **THEN** the refresh reports that the connection was not found
