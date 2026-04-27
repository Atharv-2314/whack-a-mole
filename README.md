# 🔨 Whack-A-Mole — Multi-Threaded Arcade Engine (Java)

![Status](https://img.shields.io/badge/Status-Complete-green?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)

**Whack-A-Mole** is a high-performance, concurrent arcade game engineered with **Java Swing** and advanced **Multi-threading** principles. This project demonstrates robust state management, synchronized game loops, and persistent data handling in a real-time interactive environment.

---

## ✨ Key Features

### 🧵 Advanced Concurrency & Thread Safety
- **Decoupled Architecture**: The `GameEngine` runs on a dedicated high-priority thread, separate from the Swing Event Dispatch Thread (EDT), ensuring smooth UI responsiveness.
- **Granular Locking**: Implements a `ReentrantLock` array—one lock per hole—to prevent race conditions when multiple spawn/despawn events and user whacks occur simultaneously.
- **Atomic State Updates**: Volatile variables and synchronized blocks manage real-time score and timer consistency.

### 🏗️ Object-Oriented Design (OOP)
- **Occupant Hierarchy**: A sophisticated `HoleOccupant` base class with specialized implementations:
  - **Standard Mole**: The core target (+points).
  - **Bonus Mole**: High-speed, high-reward target (+bonus points/time).
  - **Bomb**: A strategic hazard (-points) that tests player reflexes.
- **Modular MVC**: Clear separation between the core `engine`, the `ui` (GameBoard), and the `persistence` layer.

### 💾 Persistence & Exception Handling
- **Binary Serialization**: Utilizes Java’s `Serializable` interface to persist high scores in `highscores.dat`, ensuring progress is saved across sessions.
- **Custom Exceptions**: Robust error handling via `HighScoreException` to manage file I/O and data corruption scenarios gracefully.

### 🎮 Dynamic Gameplay Logic
- **18-Hole Grid**: A dense, interactive board with randomized spawn intervals and variable occupant lifetimes.
- **Time-Trial Mode**: 30-second high-intensity rounds with real-time feedback and dynamic game-over analytics.

---

## 🛠️ Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **GUI Framework** | Java Swing / AWT |
| **Concurrency** | ReentrantLocks, Multi-threading |
| **Persistence** | File I/O, Binary Serialization |
| **Build Tool** | Maven |

---

## 🚀 Getting Started

### Prerequisites
- JDK 17 or higher
- Maven 3.6+

### Installation & Execution
1. **Clone the repository:**
   ```bash
   git clone https://github.com/Atharv-2314/whack-a-mole.git
   ```
2. **Build the project:**
   ```bash
   mvn clean install
   ```
3. **Run the Game:**
   ```bash
   mvn exec:java -Dexec.mainClass="app.MainApp"
   ```

---

## 🗺️ Future Roadmap
- [ ] **Level System**: Progressive difficulty with faster spawn rates and more hazards.
- [ ] **Visual Overhaul**: Integrating custom sprites and particle effects for whacks.
- [ ] **Sound Engine**: Adding SFX for hits, misses, and bomb explosions.
- [ ] **Global Leaderboard**: REST API integration to sync scores across players.

---

Developed with 🔨 by [Atharv Kumar](https://github.com/Atharv-2314)
