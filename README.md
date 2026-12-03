# \# Campus Logistics \& Emergency Dispatch Engine (CLEDE)

# 

# CSCI 2304 - Data Structures \& Algorithms - Course Project

# 

# \## Team 5

# 

# | Name | Student ID | Role |

# |------|------------|------|

# | Zeynab Shabanli | (ID) | Person A: Storage and project setup |

# | Nurana Aliyeva | (ID) | Person B: Movement |

# | Nahida Aydinli | (ID) | Person C: Control and planning |

# 

# \## About

# 

# CLEDE is a Java application that helps a campus dispatcher manage routine deliveries

# and emergencies in one system. Students, parcels and buildings are stored in AVL trees,

# vehicles in a linked list, routine requests wait in a FIFO queue, and emergencies go

# into a min-heap. Dijkstra finds the fastest route on the campus map and recalculates it

# when a road is blocked. Every action can be undone and redone, and everything is

# written to an audit log.

# 

# All data structures are written by us. We do not use java.util collections in

# `structures`, `algorithms`, `model` or `system`.

# 

# \## Tools

# 

# \- Java 17 or newer

# \- VS Code with the Extension Pack for Java

# \- JUnit 5 (the jar is in `lib/`)

# 

# \## Fixed numbers

# 

# \- Urgency weight (W1): 10

# \- Distance weight (W2): 1

# \- Emergency priority: P = W1 x urgency + W2 x distance (lower goes first)

# \- Van max weight: 100 kg

# \- Van max volume: 50 units

# \- Time step: 5 minutes

# \- Urgency: 1 (critical) to 5 (low)

# \- Parcel priority: 1 (low) to 10 (high)

# 

# \## Building zones

# 

# \- 100s: Academic

# \- 200s: Dorms

# \- 300s: Services

# 

# \## Project structure

# 

# ```

# src/

# &#x20; model/        plain data classes (Parcel, Vehicle, Incident, Request, ...)

# &#x20; structures/   our own data structures (ArrayQueue, ArrayStack, MinHeap, Graph, ...)

# &#x20; algorithms/   Dijkstra, merge sort, interval scheduling, knapsack

# &#x20; system/       managers, commands and the dispatch engine

# tests/          JUnit tests, mirroring src/

# data/           CSV files with the starting campus

# lib/            JUnit jar

# docs/           PRD, report and slides

# demo/           video and screenshots

# ```

# 

# \## How to run the tests

# 

# From the project folder (Windows):

# 

# ```

# javac -d out -cp lib\\junit-platform-console-standalone-6.1.3.jar src\\model\\\*.java src\\system\\\*.java src\\structures\\\*.java src\\algorithms\\\*.java tests\\structures\\\*.java tests\\system\\\*.java tests\\algorithms\\\*.java

# java -jar lib\\junit-platform-console-standalone-6.1.3.jar execute --class-path out --scan-class-path

# ```

# 

# \## Team workflow

# 

# \- Run `git pull` before starting work and before pushing.

# \- Commit small and often with clear messages.

# \- Only edit your own files, and tell the team before changing a shared one.

