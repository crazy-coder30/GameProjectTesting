<div align="center">

# 🖊️ PenFight – 2D Multiplayer Pen Fighting Game

**Drag back, release, and knock your rival's pen off the desk.**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)
![Mode](https://img.shields.io/badge/Mode-Local%202--Player-green)
![Tests](https://img.shields.io/badge/Tests-JUnit%205-brightgreen)

![PenFight match screen](docs/screenshots/match-screen.png)

</div>

PenFight is a two-player, same-screen desktop game inspired by the classic classroom pen fight. Two large, detailed pens lie on a wooden desk. Players take turns: you press on your own pen, drag the mouse **backward** like a slingshot, and release. The pen slides forward, slows down under friction, spins when it is hit off-centre, and may push the other pen off the table. A pen that completely leaves the table costs its owner a point.

The project is written in **Java 21 with JavaFX 21** as an **Object-Oriented Programming** project. It is deliberately split into small classes with clear responsibilities (model, physics, turn logic, rendering, input, UI, effects, sound) so that encapsulation, abstraction, inheritance, polymorphism and composition are easy to see in the code.

---

## 📑 Table of Contents

1. [Overview](#-overview)
2. [Features](#-features)
3. [Screenshots and UI Showcase](#-game-screenshots-and-ui-showcase)
4. [Pen Types and Game Objects](#-pen-types-and-game-objects)
5. [Gameplay Demo](#-gameplay-demo)
6. [Technologies Used](#-technologies-used)
7. [Complete Project Structure](#-complete-project-structure)
8. [Installation and Requirements](#-installation-and-requirements)
9. [How to Run the Game](#-how-to-run-the-game)
10. [Game Controls](#-game-controls)
11. [OOP Concepts Demonstrated](#-oop-concepts-demonstrated)
12. [Game Architecture and Class Responsibilities](#-game-architecture-and-class-responsibilities)
13. [UML Diagrams](#-uml-diagrams)
14. [Game Flow](#-game-flow)
15. [Design Decisions](#-design-decisions)
16. [Code Quality and Implementation Highlights](#-code-quality-and-implementation-highlights)
17. [Testing](#-testing)
18. [Future Improvements](#-future-improvements)
19. [Author](#-author)

---

## 🎮 Overview

**Gameplay experience.** Player 1 always plays first, then Player 2, then back to Player 1. Only the active player's pen can be touched. The active player is highlighted in the score bar, the pen shows a ▼ marker and glow, and the turn panel shows `PLAYER 1'S TURN`, a 10-second countdown, a power bar and an instruction. When the shot is released, everyone waits until **all pens have stopped**, then the next turn starts. If the 10 seconds run out, the turn is skipped automatically.

**Rules.**

- Push the other pen **completely** off the table.
- Each player starts with **5 points** (`ScoreManager.STARTING_SCORE`). A pen that leaves the table costs **1 point** (never below 0); it then respawns at its start position with **2 seconds** of protection.
- The match lasts **3 to 15 minutes** (default 5). When time is up, the player with more points wins; equal points is a draw.

**Architecture in one sentence.** `Game` navigates screens, `MatchSession` builds one match, `GameEngine` runs the rules and physics without touching any JavaFX drawing code, `Renderer` subclasses draw the engine state on a `Canvas`, and the engine reports what happens through the `GameEventListener` observer interface.

---

## ✨ Features

Every item below exists in the source code.

| Area | What is implemented | Main classes |
|---|---|---|
| Local multiplayer | Two players on one screen, Player 1 first | `Player`, `TurnManager` |
| Player setup | Custom names and one of **6 pen colours** per player (the same colour cannot be chosen twice) | `PlayerSetupView`, `ColorSelector`, `PenColor`, `GameSettings` |
| Pen model | Large capsule-shaped pen (half length 80, radius 11), with `StandardPen` and `HeavyPen` classes | `Pen`, `StandardPen`, `HeavyPen` |
| Mouse aiming | Press on **any part** of your own pen, drag backward, release. Aim line, arrow, trajectory dots and power meter | `MouseController`, `AimState`, `AimRenderer` |
| Fixed pen while aiming | The pen does not move or rotate while you aim; only physics moves it after release | `GameEngine`, `Pen` |
| Shooting power | Power is proportional to drag distance, clamped between 15 px and 140 px (configurable constructor) | `ShootingMechanism`, `Shot` |
| Physics | Exponential plus constant friction, spin damping, full stop below a speed threshold, sub-stepped movement (max 1/120 s) | `PenPhysics`, `GameEngine` |
| Collisions | Capsule-to-capsule collision with contact point, impulse, restitution 0.8 and spin on off-centre hits | `CollisionManager`, `CollisionResult`, `Geometry` |
| Turn system | Strict alternating turns, next turn only when every pen has stopped | `TurnManager`, `TurnPhase` |
| Turn timer | 10 seconds per turn, visible countdown, timeout cancels the aim and skips the turn | `TurnTimer`, `TurnPanel` |
| Scoring | -1 point when a pen fully leaves the table, minimum 0, respawn with protection | `ScoreManager`, `Table`, `Pen` |
| Match duration | Selectable 3–15 minutes, countdown READY / 3-2-1 / GO | `TimerManager`, `GameSetupView`, `GameSettings` |
| Effects | Collision burst, shot ring and streaks, respawn ring, floating texts (`-1`, `TIME UP`) | `EffectManager`, `Effect` subclasses |
| Sound | Sound effects and looping background music, **generated in code** (no audio files) | `SoundManager` |
| Pause | `P` / `ESC` pause, Pause/Resume/Restart/Menu buttons, auto-pause when the window loses focus | `Game`, `MatchView` |
| Result screen | Winner (or draw), final score, Rematch and Main Menu | `WinnerView`, `GameResult` |
| Other screens | Main Menu, How to Play, Settings (sound, music, volume), Match Setup | `MainMenuView`, `HowToPlayView`, `SettingsView`, `GameSetupView` |
| Tests | JUnit 5 tests for geometry, vectors, pens, table, shooting, physics, collisions, timer, turns, engine flow and scoring | `src/test/java` |

> **Note on pen selection.** The Player Setup screen lets each player choose a **pen colour**. `HeavyPen` is implemented and unit-tested, but the current `MatchSession` creates a `StandardPen` for both players, so a pen *type* selector is not part of the UI yet (see [Future Improvements](#-future-improvements)).

> **Note on player count.** The UI is a 2-player game. `TurnManager` and `GameEngine` already work with a list of players in sequential order, but `GameResult`, `MatchSession` and the setup screens are written for two players.

---

## 🖼️ Game Screenshots and UI Showcase

All screenshots below were captured from the running game (1240 × 860 window).

### Menus and setup screens

| | |
|---|---|
| ![Main Menu](docs/screenshots/main-menu.png)<br>*Main Menu – Play Game, How to Play, Settings, Exit Game.* | ![Player Setup](docs/screenshots/player-setup.png)<br>*Player Setup – names and pen colour selection (`ColorSelector`) for both players.* |
| ![Game Setup](docs/screenshots/game-setup.png)<br>*Match Setup – match duration (3–15 minutes).* | ![How to Play](docs/screenshots/how-to-play.png)<br>*How to Play – goal, mouse shooting, turn timer, scoring.* |
| ![Settings](docs/screenshots/settings.png)<br>*Settings – sound effects, background music and volume.* | ![Winner Screen](docs/screenshots/winner-screen.png)<br>*Winner Screen – result headline, final score, Rematch and Main Menu.* |

### Match screens

![Match screen](docs/screenshots/match-screen.png)
*Match Screen – score bar with active-player highlight, match timer, turn panel, wooden table and bottom control bar.*

![Countdown](docs/screenshots/countdown.png)
*Countdown – READY / 3 / 2 / 1 before Player 1's first turn.*

![Aiming indicator](docs/screenshots/aiming-indicator.png)
*Aiming – the pen stays still while the aim line, arrow, trajectory dots and power meter follow the mouse. The Turn Panel shows `Power: 60%`.*

![Turn switch](docs/screenshots/turn-switch.png)
*Turn change – `PLAYER 2'S TURN` splash; the countdown restarts at 10.*

![Collision and penalty](docs/screenshots/collision-and-penalty.png)
*Collision and penalty – the hit pen left the table (`-1`), respawned with a protection ring, and the message appears in the Turn Panel.*

![Paused](docs/screenshots/paused.png)
*Paused – the turn timer and match timer are frozen.*

### Pen and colour selection UI

The pen colour selector is part of the Player Setup screen (see above): six round colour buttons per player – blue, red, green, yellow, purple and orange – where the colour already chosen by the other player is disabled.

---

## 🖋️ Pen Types and Game Objects

| Blue `StandardPen` | Red `StandardPen` |
|---|---|
| ![Blue pen](docs/screenshots/pen-blue-closeup.png) | ![Red pen](docs/screenshots/pen-red-closeup.png) |

Both pens in a match are drawn by one class, `PenRenderer`, using the colour chosen in Player Setup (barrel, ink tube, band, clip, ribbed grip, cone, metal tip, gloss, outline and layered shadow).

### Pen classes and their values

| Class | Mass (`getMass`) | Max shot speed (`getMaxShotSpeed`) | Length | Radius | Used in a match? |
|---|---|---|---|---|---|
| `StandardPen` | 1.0 | 1150 | 182 (80 + 80 + 2 × 11 rounded ends) | 11 | ✅ Yes – both players |
| `HeavyPen` | 1.5 | 950 | 182 | 11 | ❌ Implemented and unit-tested, not selectable in the UI yet |

Shared by all pens (`Pen`): moment of inertia = `mass × length² / 12`, protection time 2 s after respawn, grab tolerance of 14 px (`GameEngine.GRAB_TOLERANCE`).

A heavier pen is pushed less by a hit (inverse-mass impulse) and has more rotational inertia; its lower max shot speed makes its shots weaker.

### Other game objects

| Class | Role |
|---|---|
| `Table` | 1000 × 560 playing surface, spawn points at 30 % / 70 % of the width, `isFullyOutside(Pen)` test |
| `Player` | Name, `PenColor` and the player's `Pen` |
| `PlayerProfile` | Immutable record (name + colour) used by settings |
| `Vector2D` | Immutable 2D vector (add, subtract, scale, normalize, cross, perpendicular, angle, `fromAngle`) |
| `Geometry` | Static helpers: closest points of two segments, point/segment/rectangle distances, `angleDifference` |

### How inheritance and polymorphism are used

```java
public abstract class GameObject implements Updatable { ... }   // position, velocity, angle, template update()
public abstract class Pen extends GameObject {                  // capsule geometry, launch, respawn
    public abstract double getMass();
    public abstract double getMaxShotSpeed();
}
public class StandardPen extends Pen { getMass() -> 1.0;  getMaxShotSpeed() -> 1150.0; }
public class HeavyPen    extends Pen { getMass() -> 1.5;  getMaxShotSpeed() -> 950.0;  }
```

`ShootingMechanism`, `CollisionManager` and `PenRenderer` only know the type `Pen`. They call `getMass()` or `getMaxShotSpeed()` and each subclass answers with its own value, so a new pen type needs no change in them.

---

## 🎬 Gameplay Demo

> No gameplay video has been recorded for this repository yet, so there is no link here. The folder `docs/videos/` is prepared for it.

**How to add your gameplay video later**

1. Record a short match (for example with the Windows Game Bar `Win + G`, OBS Studio, or ShareX).
2. **Option A – video file in the repo** (keep it under about 50 MB): save it as `docs/videos/penfight-gameplay.mp4`, then add this to the README:

   ```markdown
   [Watch Gameplay Video](docs/videos/penfight-gameplay.mp4)
   ```

3. **Option B – YouTube:** upload the video, save a thumbnail as `docs/screenshots/video-thumbnail.png`, and add:

   ```markdown
   [![PenFight Gameplay Demo](docs/screenshots/video-thumbnail.png)](https://www.youtube.com/watch?v=YOUR_VIDEO_ID)
   ```

4. Replace this note with the link or thumbnail.

---

## 🧰 Technologies Used

| Technology | Version / detail | Source |
|---|---|---|
| Java | 21 (`maven.compiler.release` = 21) | `pom.xml` |
| JavaFX | `javafx-controls` 21.0.5 (Canvas, `AnimationTimer`, scene graph, CSS) | `pom.xml` |
| Maven | build tool; `javafx-maven-plugin` 0.0.8 (main class `com.penfight.Main`), `maven-compiler-plugin` 3.13.0, `maven-surefire-plugin` 3.2.5 | `pom.xml` |
| JUnit Jupiter | 5.10.2 (test scope) | `pom.xml` |
| Java Sound API | `javax.sound.sampled.Clip` for generated effects and music | `SoundManager` |
| CSS | JavaFX stylesheet `src/main/resources/css/style.css` | resources |

There are no image or audio files: pens, table and effects are drawn in code on a `Canvas`, and all sounds are synthesized as samples at runtime.

---

## 🗂️ Complete Project Structure

```text
PenFight/
├── docs/
│   ├── screenshots/
│   │   ├── aiming-indicator.png
│   │   ├── collision-and-penalty.png
│   │   ├── countdown.png
│   │   ├── game-setup.png
│   │   ├── how-to-play.png
│   │   ├── main-menu.png
│   │   ├── match-screen.png
│   │   ├── paused.png
│   │   ├── pen-blue-closeup.png
│   │   ├── pen-red-closeup.png
│   │   ├── player-setup.png
│   │   ├── settings.png
│   │   ├── turn-switch.png
│   │   └── winner-screen.png
│   └── videos/
│       ├── .gitkeep
│       └── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── penfight/
│   │   │           ├── controller/
│   │   │           │   └── GameController.java
│   │   │           ├── core/
│   │   │           │   ├── AimState.java
│   │   │           │   ├── Game.java
│   │   │           │   ├── GameEngine.java
│   │   │           │   ├── GameEventListener.java
│   │   │           │   ├── GameLoop.java
│   │   │           │   ├── GameResult.java
│   │   │           │   ├── GameSettings.java
│   │   │           │   ├── GameState.java
│   │   │           │   ├── MatchSession.java
│   │   │           │   ├── TurnManager.java
│   │   │           │   ├── TurnPhase.java
│   │   │           │   ├── TurnTimer.java
│   │   │           │   └── Updatable.java
│   │   │           ├── effect/
│   │   │           │   ├── CollisionEffect.java
│   │   │           │   ├── Effect.java
│   │   │           │   ├── EffectManager.java
│   │   │           │   ├── FloatingTextEffect.java
│   │   │           │   ├── RespawnEffect.java
│   │   │           │   └── ShotEffect.java
│   │   │           ├── input/
│   │   │           │   └── mouse/
│   │   │           │       └── MouseController.java
│   │   │           ├── manager/
│   │   │           │   ├── ScoreManager.java
│   │   │           │   ├── SoundManager.java
│   │   │           │   └── TimerManager.java
│   │   │           ├── model/
│   │   │           │   ├── GameObject.java
│   │   │           │   ├── Geometry.java
│   │   │           │   ├── HeavyPen.java
│   │   │           │   ├── Pen.java
│   │   │           │   ├── PenColor.java
│   │   │           │   ├── Player.java
│   │   │           │   ├── PlayerProfile.java
│   │   │           │   ├── StandardPen.java
│   │   │           │   ├── Table.java
│   │   │           │   └── Vector2D.java
│   │   │           ├── physics/
│   │   │           │   ├── CollisionManager.java
│   │   │           │   ├── CollisionResult.java
│   │   │           │   ├── PenPhysics.java
│   │   │           │   ├── ShootingMechanism.java
│   │   │           │   └── Shot.java
│   │   │           ├── render/
│   │   │           │   ├── AimRenderer.java
│   │   │           │   ├── EffectRenderer.java
│   │   │           │   ├── HudRenderer.java
│   │   │           │   ├── PenRenderer.java
│   │   │           │   ├── Renderer.java
│   │   │           │   └── TableRenderer.java
│   │   │           ├── ui/
│   │   │           │   ├── ColorSelector.java
│   │   │           │   ├── GameSetupView.java
│   │   │           │   ├── HowToPlayView.java
│   │   │           │   ├── MainMenuView.java
│   │   │           │   ├── MatchView.java
│   │   │           │   ├── PlayerSetupView.java
│   │   │           │   ├── ScreenNavigator.java
│   │   │           │   ├── SettingsView.java
│   │   │           │   ├── TurnPanel.java
│   │   │           │   ├── UiFactory.java
│   │   │           │   ├── View.java
│   │   │           │   └── WinnerView.java
│   │   │           └── Main.java
│   │   └── resources/
│   │       └── css/
│   │           └── style.css
│   └── test/
│       └── java/
│           └── com/
│               └── penfight/
│                   ├── core/
│                   │   ├── GameEngineTest.java
│                   │   ├── TurnManagerTest.java
│                   │   └── TurnTimerTest.java
│                   ├── manager/
│                   │   ├── ScoreManagerTest.java
│                   │   └── TimerManagerTest.java
│                   ├── model/
│                   │   ├── GeometryTest.java
│                   │   ├── PenTest.java
│                   │   ├── TableTest.java
│                   │   └── Vector2DTest.java
│                   └── physics/
│                       ├── CollisionManagerTest.java
│                       ├── PenPhysicsTest.java
│                       └── ShootingMechanismTest.java
├── .gitignore
├── pom.xml
└── README.md
```

---

## 🛠️ Installation and Requirements

| Requirement | Details |
|---|---|
| JDK | **JDK 21** (the build uses `release 21`) |
| Maven | Maven 3.9+ (or Maven Daemon `mvnd`). JavaFX is downloaded by Maven – no manual JavaFX SDK is needed |
| JavaFX | 21.0.5 via the `org.openjfx:javafx-controls` dependency |
| Internet | Needed on the first build to download dependencies |
| IDE | IntelliJ IDEA (recommended) or VS Code with the "Extension Pack for Java" |

**Clone and open**

```bash
git clone https://github.com/tanvir22999/<your-repository-name>.git
cd <your-repository-name>
```

Replace the URL with the real address of your repository. Open the folder that contains `pom.xml` (IntelliJ: *File → Open → select `pom.xml` → Open as Project*; VS Code: *File → Open Folder*).

Check your tools:

```bash
java -version      # must show 21
mvn -v             # Maven must use that JDK
```

---

## ▶️ How to Run the Game

The main class is `com.penfight.Main`; the pom configures it for the JavaFX Maven plugin, so **the Maven goal is the recommended way to start the game** on every IDE.

### 1. IntelliJ IDEA

1. Open the project (`pom.xml`) and wait for Maven to import.
2. Set *File → Project Structure → SDK* to JDK 21.
3. Open the **Maven** tool window → `PenFight → Plugins → javafx → javafx:run` and double-click it.

(Running `Main` with the green arrow also needs JavaFX VM options, so prefer the Maven goal.)

### 2. VS Code

1. Install JDK 21 and the *Extension Pack for Java* (it includes Maven support).
2. Open the project folder and let it import the Maven project.
3. In the integrated terminal run:

   ```bash
   mvn clean javafx:run
   ```

### 3. Windows Terminal / PowerShell

```powershell
cd path\to\PenFight
mvn clean javafx:run          # run the game
mvn test                      # run the unit tests
mvn clean package             # compile, test and build target/penfight-1.0.0.jar
```

With Maven Daemon the same goals work: `mvnd clean javafx:run`, `mvnd test`, `mvnd clean package`.

> `mvn clean package` builds a plain jar of the project classes. It does not bundle JavaFX, so start the game with `mvn javafx:run` rather than `java -jar`.

---

## 🕹️ Game Controls

Everything is played with the **mouse**; the keyboard is only used for pausing and for typing player names.

| Input | Action |
|---|---|
| **Left mouse – press** on your own pen (any part: tip, middle, tail) | Start aiming (only on your turn, only on your pen) |
| **Left mouse – drag** | Set direction and power. The pen goes in the **opposite** direction of the drag |
| **Left mouse – release** | Shoot (if the drag is at least 15 px) |
| **Right mouse button** while dragging | Cancel the aim |
| Drag shorter than 15 px | No shot; the turn continues |
| Drag longer than 140 px | Power is clamped at 100 % |
| Click on the other player's pen, or while pens move | Ignored |
| **P** or **ESC** | Pause / resume |
| Window loses focus | Match pauses automatically, aim is cancelled |
| Bottom bar buttons | Pause, Resume, Restart, Menu |

**Power examples** (`power = min(drag, 140) / 140`): drag 20 px ≈ 14 %, 60 px ≈ 43 %, 120 px ≈ 86 %. Speed = `power × pen.getMaxShotSpeed()`.

**What you see while aiming:** a dashed drag line, a power-coloured arrow showing the shot direction, dotted trajectory based on the real friction model, a `POWER n %` meter, and the `Power` bar in the turn panel. The pen itself stays completely still until release.

---

## 🧱 OOP Concepts Demonstrated

### Encapsulation
Data is private and exposed through small methods or not at all.
- `GameSettings` validates input: `setDurationMinutes` throws `IllegalArgumentException` outside 3–15, `setVolume` clamps to 0–1, `setPlayers` rejects equal colours.
- `TurnTimer` keeps `remaining` private and offers `tick`, `reset`, `isExpired`, `getSecondsLeft`, `getFraction`.
- `TurnManager`, `AimState`, `ScoreManager` (`Map<Player,Integer>` hidden, minimum 0 enforced) and `Pen` (spawn point, protection time) keep their state private.
- `Vector2D` and `Shot` are **immutable** (final fields / record).

### Abstraction
Callers use *what* something does, not *how*.
- `GameEngine` exposes `canGrab`, `beginAim`, `updateAim`, `releaseAim`, `cancelAim`; `MouseController` never touches physics.
- `ShootingMechanism.calculate(anchor, current, pen)` hides the formulas behind one call returning a `Shot`.
- `Renderer.render(gc, engine)` hides how each layer is drawn.

### Interfaces
| Interface | Implemented by | Purpose |
|---|---|---|
| `Updatable` | `GameObject` (→ `Pen`), `Effect` (→ all effects), `EffectManager` | Anything that changes over time: `update(double deltaSeconds)` |
| `GameEventListener` (all methods `default`) | `SoundManager`, `EffectManager`, `MatchSession.StatusMessages` | Observer pattern: `onShot`, `onCollision`, `onPenOut`, `onTurnStart`, `onTurnTick`, `onTurnTimeout`, `onMatchStart`, `onMatchEnd`, `onCountdownTick` |
| `View` | `MainMenuView`, `PlayerSetupView`, `GameSetupView`, `HowToPlayView`, `SettingsView`, `MatchView`, `WinnerView` | A screen that `ScreenNavigator` can show |

### Abstract classes
- `GameObject` – position, velocity, angle, angular velocity; `getRadius()` is abstract.
- `Pen` – abstract `getMass()` and `getMaxShotSpeed()`.
- `Effect` – shared lifetime/progress; subclasses implement drawing.
- `Renderer` – abstract `render(GraphicsContext, GameEngine)`.

### Inheritance
```
Updatable
 ├── GameObject ── Pen ── StandardPen
 │                    └── HeavyPen
 └── Effect ── CollisionEffect | RespawnEffect | FloatingTextEffect | ShotEffect
Renderer ── TableRenderer | PenRenderer | AimRenderer | EffectRenderer | HudRenderer
```
JavaFX inheritance is also used: `Main extends Application`, `ColorSelector extends FlowPane`, `TurnPanel extends VBox`.

### Polymorphism
- `GameEngine` stores pens in `List<Updatable>` and calls `update(step)` on all of them without knowing the concrete type.
- `MatchSession` holds `List<Renderer>` (`TableRenderer`, `PenRenderer`, `AimRenderer`, `EffectRenderer`, `HudRenderer`) and calls `render` on each, in drawing order.
- `EffectManager` holds `List<Effect>`; each effect draws itself differently.
- `GameEngine` notifies a `List<GameEventListener>`; each listener reacts in its own way.
- `ScreenNavigator.show(View)` accepts any of the seven screens.
- Pen collisions use `Pen.getMass()` – `StandardPen` and `HeavyPen` behave differently.

### Composition
- `GameEngine` **has** `Table`, `List<Player>`, `PenPhysics`, `CollisionManager`, `ShootingMechanism`, `ScoreManager`, `TimerManager`, `TurnManager`, `AimState`.
- `TurnManager` has a `TurnTimer`; `Player` has a `Pen`.
- `MatchSession` has `GameEngine`, `EffectManager`, renderers, `GameLoop`, `MatchView`, `MouseController`.
- `Game` has `ScreenNavigator`, `GameSettings`, `SoundManager`, `GameController`.

### Method overriding
- `Pen.onUpdate(double)` overrides the hook `GameObject.onUpdate` (protection countdown).
- `StandardPen` / `HeavyPen` override `getMass()` and `getMaxShotSpeed()`; `getRadius()` is supplied by `Pen`.
- Template method: `GameObject.update` is `final` and calls the overridable `onUpdate`.
- `SoundManager` and `EffectManager` override the default methods of `GameEventListener`.
- Every `Renderer` subclass overrides `render`; every `View` implements `getRoot`/its interface methods.

### Method overloading and constructor overloading
- `GameEngine(Table, List<Player>, int)` and `GameEngine(Table, List<Player>, int, ShootingMechanism, TurnTimer)`.
- `ShootingMechanism()` (defaults 15 / 140) and `ShootingMechanism(double minDrag, double maxDrag)`.
- `TurnTimer()` (10 s) and `TurnTimer(double turnSeconds)`.

---

## 🏗️ Game Architecture and Class Responsibilities

### Package overview

| Package | Responsibility |
|---|---|
| `com.penfight` | `Main` – JavaFX entry point, creates `Game` |
| `core` | Game flow and the rules engine: `Game`, `MatchSession`, `GameEngine`, `GameLoop`, turn classes, settings, state, result, events |
| `model` | Pure data and geometry: pens, player, table, vectors, colours |
| `physics` | Friction, shooting calculation, collisions (no JavaFX) |
| `controller` | `GameController` – UI actions to `Game` |
| `manager` | `ScoreManager`, `TimerManager`, `SoundManager` |
| `input.mouse` | `MouseController` – JavaFX mouse events to engine calls |
| `render` | Canvas drawing of the table, pens, aim indicator, effects, HUD text |
| `effect` | Visual effects and the `EffectManager` |
| `ui` | All screens, `TurnPanel`, `ColorSelector`, `UiFactory`, `ScreenNavigator` |

### Class responsibilities

**Entry and flow (`com.penfight`, `core`, `controller`)**

| Class | Responsibility |
|---|---|
| `Main` | `extends Application`; creates `Game` and shows the main menu |
| `Game` | Owns stage, scene, `ScreenNavigator`, `GameSettings`, `SoundManager`; show methods for every screen; pause/resume; P/ESC key filter; auto-pause on focus loss; shutdown |
| `GameController` | `onPlay`, `onStartMatch`, `onPause`, `onRestart`, `onRematch`, `onMainMenu`, … – forwards UI events to `Game` |
| `MatchSession` | Builds one match: table, two `StandardPen` players, engine, renderers, `GameLoop`, `MouseController`; inner `StatusMessages` listener; releases everything on stop |
| `GameEngine` | The rules: countdown → playing, sub-stepped physics, collisions, out-of-table scoring, turn flow, mouse API, pause/resume, match end |
| `GameLoop` | Wraps `AnimationTimer`, caps delta time at 0.05 s |
| `GameSettings` | Duration, sound, music, volume, both player profiles (with validation) |
| `GameState` | Enum of screen/match states (`MENU`, `READY`, `PLAYING`, `PAUSED`, `GAME_OVER`, …) |
| `GameResult` | Final scores, winner / draw, headline text |
| `GameEventListener` | Observer interface with default methods |
| `Updatable` | Time-step interface |
| `TurnManager` | Active player, `TurnPhase`, `tickAiming`, `shotFired`, `advance`, turn number |
| `TurnPhase` | Enum `AIMING`, `MOVING` |
| `TurnTimer` | 10-second countdown |
| `AimState` | Current drag: active flag, anchor, current point, calculated `Shot` |

**Model (`model`)**: `GameObject`, `Pen`, `StandardPen`, `HeavyPen`, `Player`, `PlayerProfile`, `PenColor`, `Table`, `Vector2D`, `Geometry` (see [Pen Types](#-pen-types-and-game-objects)).

**Physics (`physics`)**

| Class | Responsibility |
|---|---|
| `ShootingMechanism` | Drag → `Shot` (direction = opposite of drag, power, speed, validity); configurable min/max drag |
| `Shot` | Immutable result record with `velocity()` and `powerPercent()` |
| `PenPhysics` | `applyFriction` (speed × e^(-1.9·dt), then −110·dt; stop below 6; spin damping 3), `isAtRest`, `estimateTravelDistance` |
| `CollisionManager` | `overlaps`, `resolve(Pen, Pen)` – segment distance, impulse with restitution 0.8, spin, positional correction |
| `CollisionResult` | Record: collided, impact speed, contact point |

**Managers (`manager`)**: `ScoreManager` (start 5, penalty, `buildResult`), `TimerManager` (match countdown), `SoundManager` (generated clips, music loop, listener).

**Input (`input.mouse`)**: `MouseController` registers `MOUSE_PRESSED`, `MOUSE_DRAGGED`, `MOUSE_RELEASED` and `MOUSE_MOVED` on the canvas, subtracts the 40 px table margin, forwards table coordinates to the engine, right-click cancels, and switches between open-hand and closed-hand cursors. It does not move or rotate any pen.

**Rendering (`render`)**: `Renderer` (abstract), `TableRenderer` (wood, grain, ruler, engravings, start markers), `PenRenderer`, `AimRenderer`, `EffectRenderer`, `HudRenderer` (READY/GO!/PAUSED/TIME UP and the turn splash).

**Effects (`effect`)**: `Effect` (abstract), `CollisionEffect`, `RespawnEffect`, `FloatingTextEffect`, `ShotEffect`, `EffectManager` (listens to engine events and creates effects).

**UI (`ui`)**: `View`, `ScreenNavigator`, `UiFactory`, `MainMenuView`, `PlayerSetupView`, `ColorSelector`, `GameSetupView`, `HowToPlayView`, `SettingsView`, `MatchView`, `TurnPanel`, `WinnerView`.

---

## 📐 UML Diagrams

### Class diagram – model, physics and turn logic

```mermaid
classDiagram
    class Updatable {
        <<interface>>
        +update(deltaSeconds)
    }
    class GameObject {
        <<abstract>>
        +update(deltaSeconds)
        #onUpdate(deltaSeconds)
        +getRadius()*
    }
    class Pen {
        <<abstract>>
        +getMass()*
        +getMaxShotSpeed()*
        +launch(velocity)
        +respawn()
        +containsPoint(point, tolerance)
    }
    class StandardPen
    class HeavyPen
    class Player
    class Table
    class ShootingMechanism
    class Shot {
        <<record>>
    }
    class PenPhysics
    class CollisionManager
    class TurnManager
    class TurnTimer
    class AimState
    class ScoreManager
    class TimerManager
    class GameEngine

    Updatable <|.. GameObject
    GameObject <|-- Pen
    Pen <|-- StandardPen
    Pen <|-- HeavyPen
    Player o-- Pen
    TurnManager --> TurnTimer
    TurnManager --> Player
    ShootingMechanism ..> Shot : creates
    ShootingMechanism ..> Pen : reads
    GameEngine *-- Table
    GameEngine o-- Player
    GameEngine *-- PenPhysics
    GameEngine *-- CollisionManager
    GameEngine *-- ShootingMechanism
    GameEngine *-- ScoreManager
    GameEngine *-- TimerManager
    GameEngine *-- TurnManager
    GameEngine *-- AimState
```

### Class diagram – rendering, effects, events and UI

```mermaid
classDiagram
    class GameEventListener {
        <<interface>>
    }
    class Updatable {
        <<interface>>
    }
    class Effect {
        <<abstract>>
    }
    class Renderer {
        <<abstract>>
        +render(gc, engine)*
    }
    class View {
        <<interface>>
    }
    class EffectManager
    class SoundManager
    class StatusMessages

    Updatable <|.. Effect
    Effect <|-- CollisionEffect
    Effect <|-- RespawnEffect
    Effect <|-- FloatingTextEffect
    Effect <|-- ShotEffect
    GameEventListener <|.. EffectManager
    Updatable <|.. EffectManager
    GameEventListener <|.. SoundManager
    GameEventListener <|.. StatusMessages
    EffectManager o-- Effect
    Renderer <|-- TableRenderer
    Renderer <|-- PenRenderer
    Renderer <|-- AimRenderer
    Renderer <|-- EffectRenderer
    Renderer <|-- HudRenderer
    View <|.. MainMenuView
    View <|.. PlayerSetupView
    View <|.. GameSetupView
    View <|.. HowToPlayView
    View <|.. SettingsView
    View <|.. MatchView
    View <|.. WinnerView
```

### Main game architecture

```mermaid
flowchart TD
    Main[Main - JavaFX Application] --> Game
    Game --> Nav[ScreenNavigator]
    Game --> Settings[GameSettings]
    Game --> Sound[SoundManager]
    Game --> Ctrl[GameController]
    Nav --> Views[Views: menu, setup, how to play, settings, match, winner]
    Views --> Ctrl
    Ctrl --> Game
    Game -->|startMatch| Session[MatchSession]
    Session --> Engine[GameEngine]
    Session --> Loop[GameLoop - AnimationTimer]
    Session --> Mouse[MouseController]
    Session --> Renderers[Renderers on Canvas]
    Session --> Effects[EffectManager]
    Mouse -->|table coordinates| Engine
    Loop -->|each frame| Engine
    Loop --> Renderers
    Engine --> Turns[TurnManager + TurnTimer]
    Engine --> Physics[PenPhysics + CollisionManager + ShootingMechanism]
    Engine --> Score[ScoreManager + TimerManager]
    Engine -. GameEventListener events .-> Sound
    Engine -. GameEventListener events .-> Effects
    Engine -. GameEventListener events .-> Session
```

### Turn flow (state diagram)

```mermaid
stateDiagram-v2
    [*] --> Countdown
    Countdown --> Aiming : GO, Player 1 starts, timer 10 s
    Aiming --> Moving : release with drag at least 15 px
    Aiming --> Aiming : drag shorter than 15 px or right click
    Aiming --> Aiming : timeout, aim cancelled, next player, timer 10 s
    Moving --> Aiming : all pens stopped, next player, timer 10 s
    Aiming --> GameOver : match time over
    Moving --> GameOver : match time over
    GameOver --> [*]
```

---

## 🔄 Game Flow

```mermaid
flowchart LR
    A[Application startup: Main] --> B[Main Menu]
    B -->|Play Game| C[Player Setup]
    B -->|How to Play| H[How to Play]
    B -->|Settings| S[Settings]
    B -->|Exit Game| X[Exit]
    H --> B
    S --> B
    C -->|Next| D[Match Setup]
    C -->|Back| B
    D -->|Start Match| E[Match]
    D -->|Back| C
    E -->|time over| F[Winner / Result]
    E -->|Menu| B
    F -->|Rematch| E
    F -->|Main Menu| B
```

1. **Startup** – `Main.start` creates `Game`, which builds the scene, loads `css/style.css`, creates the settings and sound manager and shows the **Main Menu**.
2. **Player Setup** – enter two names and choose two different pen colours.
3. **Match Setup** – choose 3–15 minutes and press *Start Match*.
4. **Match** – `MatchSession` creates the table, pens, engine and renderers. READY / 3 / 2 / 1 / GO, then Player 1's turn. Each turn: aim → shoot → pens move → all stop → next player; timeouts skip turns.
5. **Scoring during the match** – a pen completely outside the table loses 1 point and respawns with protection.
6. **Result** – when the match timer ends, `WinnerView` shows the winner or a draw, final score, *Rematch* and *Main Menu*.

---

## 🧠 Design Decisions

| Decision | Reason |
|---|---|
| `GameEngine` has no drawing code and `MouseController` only converts coordinates | Rules and physics can be unit-tested without JavaFX; the mouse API (`canGrab`, `beginAim`, …) is the only door into the game |
| Separate **aiming** (`AimState` + `ShootingMechanism`) from **movement** (`PenPhysics`, `GameObject.update`) | Dragging can never move or rotate a pen; physics starts only at release (`Pen.launch`) |
| `GameEventListener` observer | Sound, effects and on-screen messages react to events without the engine knowing them |
| `Updatable`, `Renderer`, `Effect`, `View` abstractions | New objects, layers, effects and screens can be added without changing the loops |
| Capsule pens with a rigid-body impulse | Large pens collide realistically and spin on off-centre hits; the "completely outside the table" rule uses the segment-to-rectangle distance |
| Physics in sub-steps of at most 1/120 s | Fast pens cannot tunnel through each other |
| Turn logic in `TurnManager` + `TurnTimer`, phases `AIMING` and `MOVING` | "No new turn while any pen moves" and "10 s only while aiming" become simple rules; works for more than two players |
| `GameLoop` over `AnimationTimer` with a delta cap | Smooth rendering that stays stable after a long frame |
| New `MatchSession` for every match | Restart and rematch start clean; handlers and clips are released in `stop()` |
| Sounds generated in code | The project needs no binary audio assets |
| Fixed table size, canvas scaled by `MatchView` | Physics values are independent of the window size |

---

## 🔍 Code Quality and Implementation Highlights

- **70 Java files** in clearly named packages; no class mixes UI, rules and physics.
- **Immutability:** `Vector2D`, `Shot`, `CollisionResult`, `PlayerProfile` are immutable.
- **Template method:** `final GameObject.update()` calls the `onUpdate` hook.
- **Validated settings:** durations, volume and colours are checked inside `GameSettings`.
- **Fixed aiming:** the pen's position, angle and velocity stay unchanged while the player drags; this is covered by `GameEngineTest.penStaysCompletelyStillWhileAiming`.
- **Timeout handling:** on timeout the aim is cleared, `onTurnTimeout` is fired and the next player gets a fresh 10 seconds; the engine also has a 20-second safety stop for a moving phase.
- **Pause correctness:** pausing freezes both timers and cancels any drag.
- **Event cooldown** for collision effects avoids repeated sounds and bursts.
- **Resource cleanup:** `MouseController.detach()`, `SoundManager.dispose()` and `GameLoop` stop on shutdown.
- **Robust sound start:** if no audio device exists, `SoundManager` disables its clips instead of crashing.

---

## 🧪 Testing

The test sources are in `src/test/java/com/penfight`:

| Test class | Covers |
|---|---|
| `model/Vector2DTest`, `model/GeometryTest` | vector maths, segment distances, angle difference |
| `model/PenTest`, `model/TableTest` | pen grab test, launch, respawn, heavy vs standard, outside-table rule |
| `physics/ShootingMechanismTest` | direction, proportional power, clamping, minimum drag, configurable limits |
| `physics/PenPhysicsTest` | friction, stopping, travel estimate, spin damping |
| `physics/CollisionManagerTest` | separation, impulse, spin, symmetry, heavy pen |
| `core/TurnTimerTest`, `core/TurnManagerTest` | 10 s countdown, alternating turns, four-player order |
| `core/GameEngineTest` | first turn, inactive pen ignored, any-part grab, fixed pen while aiming, shot, turn switch, timeout, pause, scoring, match end |
| `manager/ScoreManagerTest`, `manager/TimerManagerTest` | scoring and match timer |

```bash
mvn test
```

---

## 🚀 Future Improvements

These are **proposals only** – they are not implemented.

- Pen type selector in Player Setup so that `HeavyPen` can be used in a match.
- Real 3–4 player matches (UI, result screen and session for N players; the turn logic already supports it).
- Online or LAN multiplayer.
- Simple AI opponent for single-player mode.
- Image-based classroom background and pen skins.
- Persistent high scores and match history.
- Gameplay recording / replay.
- Packaging as a runnable installer with `jlink` / `jpackage`.

---

## 👤 Author

**Tanvir Hossain**  
BSc in Software Engineering  
Institute of Information and Communication Technology (IICT)  
Shahjalal University of Science and Technology (SUST), Bangladesh

GitHub: [https://github.com/tanvir22999](https://github.com/tanvir22999)

---

<div align="center">

⭐ If you like the project, give the repository a star.

</div>
