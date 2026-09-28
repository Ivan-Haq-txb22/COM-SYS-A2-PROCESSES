# COM-SYS-A2-SERVERS

## Overview

This program simulates a system containing multiple mirrored servers and models server failures and recoveries over time.

Each server is assigned a randomly generated mean time between failures from 10 to 20 hours. Failure intervals are generated using an exponential distribution. When a server fails, it remains down for exactly 2 hours before being restored.

The simulation continues until all servers are down at the same time. The program performs five simulation runs using the same server configuration and generates per-server statistics from those runs.

## Program Requirements

The program supports:

- 2 to 5 mirrored servers.
- A mean time between failures from 10 to 20 hours for each server.
- Exponentially distributed failure intervals.
- A fixed 2-hour restoration time.
- Detection of total system failure when every server is down.
- Five simulation runs for the selected server configuration.
- Per-server statistics for:
  - Average uptime
  - Average downtime
  - Availability
  - MTBF
- System failure time for each simulation.

## How the Simulation Works

At the beginning of the program, each server is assigned a mean time between failures.

For a server with mean time between failures `T`, the failure interval is generated using:

```text
lambda = 1 / T
X = -ln(U) / lambda
```

where `U` is a uniformly distributed random number between 0 and 1.

The resulting interval is rounded to the nearest whole hour, with a minimum interval of 1 hour.

Initially, all servers are `UP`. The simulation then advances from one event to the next. An event is either a server failure or a server recovery.

When a server fails:

- Its state changes from `UP` to `DOWN`.
- Its uptime is updated.
- Its failure count is incremented.
- Its recovery time is scheduled for 2 hours later.

When a server recovers:

- Its state changes from `DOWN` to `UP`.
- Its downtime is updated.
- A new failure interval is generated.

The simulation ends when all servers are simultaneously `DOWN`.

## Server States

Each server has two possible states:

```text
UP
DOWN
```

The normal state transition is:

```text
UP
 |
 | Failure
 v
DOWN
 |
 | 2-hour recovery
 v
UP
```

A server that is `UP` has a scheduled failure time. A server that is `DOWN` has a scheduled recovery time.

## Statistics

After the five simulations are completed, the program calculates the average results for each server.

The statistics are printed in the following format:

```text
Server | Avg Uptime | Avg Downtime | Availability | MTBF
-------------------------------------------------------
S00    | 43         | 2            |      95.56% | 21.50
S01    | 38         | 7            |      84.44% |  9.50
```

### Average Uptime

The average amount of time a server remains operational across the five simulations.

### Average Downtime

The average amount of time a server remains unavailable across the five simulations.

### Availability

Availability is calculated as:

```text
Availability = Uptime / (Uptime + Downtime)
```

The displayed value is converted to a percentage.

### MTBF

Mean Time Between Failures represents the average amount of time between successive failures for a server during the simulation.

## Files

The program is contained in:

```text
Server.java
```

The `Server` class contains the server object implementation and the `main` method used to run the simulations.

## Running the Program

Compile the program with:

```bash
javac Server.java
```

Run it with:

```bash
java Server
```

The program first displays the generated server configuration, followed by the state changes for each simulation. After all five simulations are complete, the final per-server statistics table is displayed.

## Example Output

A typical run will have output similar to:

```text
Server Configuration
--------------------
S00 | 14 |
S01 | 19 |

Simulation 1
       | S00  | S01  |
    0  | UP   | UP   |
    4  | DOWN | UP   |
    6  | UP   | UP   |
   17  | DOWN | UP   |
   19  | UP   | DOWN |
   ...
System failure time: 47

Simulation 2
       | S00  | S01  |
    0  | UP   | UP   |
   ...
System failure time: 38

...

Server | Avg Uptime | Avg Downtime | Availability | MTBF
-------------------------------------------------------
S00    | 43         | 2            |      95.56% | 21.50
S01    | 38         | 7            |      84.44% |  9.50
```

Because the program uses random numbers to generate failure intervals, the exact output will be different each time the program is executed.

## Important Implementation Details

- The mean time between failures for each server remains the same across all five simulations.
- Failure intervals are regenerated for each simulation.
- Recovery always takes exactly 2 hours.
- The simulation processes recovery and failure events at their scheduled times.
- The system fails when no server remains `UP`.
- Server uptime and downtime are accumulated throughout each simulation.
- The final statistics are averaged over the five simulation runs.

## Limitations

The current program uses integer hours for simulation time. Randomly generated failure intervals mean that results will vary between executions unless a fixed random seed is used.
