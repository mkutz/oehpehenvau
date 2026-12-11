# place-search Specification

## Purpose

Finds where a journey starts and ends: stops, addresses and places for a typed text, and the stops near the rider's position.

## Requirements

### Requirement: Places found by text
A search for a text SHALL return the matching stops, addresses and places, best match first, each with its name, kind (stop, address or place), position and the town or district it is in. Results SHALL be in German where the source has German names.

#### Scenario: Stop found by its name
- **WHEN** the rider searches "Berlin Hbf"
- **THEN** the first result is the stop "Berlin Hauptbahnhof" with its position, and its town is Berlin

#### Scenario: Address found by street and number
- **WHEN** the rider searches "Invalidenstraße 50 Berlin"
- **THEN** a result is an address with that street and number, in Berlin

#### Scenario: Search without a match
- **WHEN** the rider searches a text nothing matches
- **THEN** the search returns no results, and no failure

### Requirement: Search favours places near the rider
When the rider's position is known, the search SHALL pass it to the source so that, of results matching equally well, the nearer ones come first.

#### Scenario: Search near the rider
- **WHEN** the rider is in Cologne and searches "Hauptbahnhof"
- **THEN** the search asks the source for results near the rider's position

#### Scenario: Search without a position
- **WHEN** the rider's position is unknown and the rider searches "Hauptbahnhof"
- **THEN** the search asks the source without a position

### Requirement: Stops near a position
The stops around a position SHALL be returned nearest first, within a given distance, each with its name, position, distance from the position in metres and the line kinds that serve it.

#### Scenario: Nearest stop first
- **WHEN** the stops within 500 m of a position are asked for, and the source has stops at 120 m, 40 m and 300 m from it
- **THEN** they are returned in the order 40 m, 120 m, 300 m

#### Scenario: Stops beyond the distance left out
- **WHEN** the stops within 300 m of a position are asked for, and the source also returns a stop 450 m away
- **THEN** the stop 450 m away is not returned

### Requirement: Each nearby station once
A station SHALL be returned once, even when several feeds list it or it has many platforms, with the line kinds of all of them.

#### Scenario: Station listed by several feeds
- **WHEN** the stops near Berlin Hauptbahnhof are asked for, and the source lists the station's platforms from the Berlin feed and the station from several national feeds
- **THEN** one stop "Berlin Hauptbahnhof" is returned, with long-distance trains, regional trains, S-Bahn, U-Bahn, tram and bus
