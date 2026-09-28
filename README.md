from pathlib import Path

readme = """# PA02 - Mirrored Server Failure Simulation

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