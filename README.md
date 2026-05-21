# WellDive

A [libGDX](https://libgdx.com/) project. libGDX provides the core framework of the game, including the application lifecycle, screen management, input handling, UI rendering, asset loading, audio playback, and Tiled map support.


## Design Patterns

#### Singleton Pattern:
* /assets/GameAssets.java
* /net/HeartbeatManager.java
* /storage/UserDataManager.java
* Ensures global uniqueness for core system managers. It prevents redundant memory allocation for heavy multimedia resources (GameAssets), avoids concurrent network state conflicts (HeartbeatManager), and provides a single source of truth for player progression (UserDataManager). It also supports lazy initialization, meaning instances are created only when first accessed, optimizing the game's startup time.

#### Factory Pattern:
* /game/factory/
* Centralizes the highly complex assembly of ECS components into dedicated factories, completely hides the boilerplate setup from the caller and allowing new enemy types or items to be added seamlessly without modifying existing spawner logic.
#### Composite Pattern
* /ui/ItemSelectorWidget.java
* /ui/UserInfoWidget.java
* /ui/PlayerUI.java
* /ui/EndScreenOverlay.java
* /ui/PauseScreenOverlay.java
* Leverages LibGDX's Scene2D architecture to treat individual UI elements (Labels, Buttons) and complex groupings (Tables, Widgets) uniformly. This tree-like hierarchy allows parent containers to automatically propagate rendering, state updates, and layout resizing to all nested children through a single method call, greatly simplifying UI lifecycle management

#### Template Method Pattern
* /screens/
* Defines the strict lifecycle and rendering skeleton in a base class. Subclasses are only required to implement specific, designated steps, which eliminates redundant boilerplate code and ensures a robust, consistent render pipeline across all game states.

#### Strategy Pattern
* /ecs/components/EnemyComponent.java, deathStrategy
* /ecs/systems/weapon/
* Encapsulates specific behaviors into interchangeable, pluggable “strategy". This eliminates the need for hardcoded switch statements or deep subclassing.

## Testing & Login
* The account below has completed all levels and achieved some of the achievements.
* Email: test@a.com
* Password: 123
* If you want to start over from the beginning, you can just register an account (Email does not need to be a real one).


## Running the App
* All the dependencies have been added in the gradle file.
* Normally, you only need to clone the repository and build/run it.
