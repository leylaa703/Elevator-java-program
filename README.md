# Elevator Simulation System

A Java-based multithreaded simulation of an elevator system in a multi-story building with multiple elevators. The program models realistic elevator behavior including call handling, passenger loading/unloading, door operations with delays, capacity limits, and optimal elevator dispatching.

## Main Features

### Realistic Elevator Operation
- Each elevator runs in its own thread
- Accurate simulation of movement (one floor per step)
- Door opening/closing with 2-second delays
- Passenger capacity enforcement per elevator
- Support for multiple elevators (1–5) and floors (1–50)

### Passenger Interaction
- Call elevator from any floor
- Specify direction (UP/DOWN) for each passenger
- Enter target floor inside the cabin
- Option to cancel trip before departure ("back" command)

### Smart Dispatching
- Dispatcher selects the **closest available elevator** that can accommodate the group

### Comprehensive Logging
- Real-time log of all system events:
  - Elevator movement and status
  - Door operations (opening/closing)
  - Passenger actions
  - Dispatcher decisions
- All messages include precise timestamps (`HH:mm:ss`)
