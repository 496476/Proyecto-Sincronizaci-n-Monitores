# Proyecto-Sincronizaci-n-Monitores
# Concurrent Programming with Monitors

## Overview

University project developed in Java focused on concurrent programming and thread synchronization using monitors.

The project simulates an environment inspired by the Discworld universe, where multiple characters (wizards, witches, hunters and a librarian) interact with shared resources such as a tower, an elevator and a library.

## Main Features

- Multithreaded programming.
- Thread synchronization using monitors.
- Mutual exclusion and critical section management.
- Shared resource management.
- Thread coordination using `wait()` and `notifyAll()`.
- Elevator capacity and passenger group management.
- Coordination of library access and book availability.

## Technologies

- Java
- Object-oriented programming (OOP)
- Concurrent programming
- Monitors
- Synchronized methods
- Multithreading

## Project Structure

- `Main.java`: Simulation initialization and thread management.
- `Torre.java`: Tower access and elevator synchronization.
- `Biblioteca.java`: Library and shared resource management.
- `Mago.java`, `Bruja.java`, `Cazadores.java`, `Moist.java` and `Bibliotecario.java`: Character behaviour and thread implementation.
- `Constantes.java`: Simulation configuration.

## Compilation and Execution

Compile the Java files:

```bash
javac *.java
```

Run the simulation:

```bash
java Main
```

## Academic Context

Collaborative university project developed as part of the Telecommunications Engineering degree at Universidad Carlos III de Madrid (UC3M), focused on operating systems and concurrent programming.
