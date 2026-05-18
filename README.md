# WellDive

A [libGDX](https://libgdx.com/) project. libGDX provides the core framework of the game, including the application lifecycle, screen management, input handling, UI rendering, asset loading, audio playback, and Tiled map support.


## Design Patterns

* **Dependency Injection/Interface Abstraction:** Used for platform-specific features like `ImagePicker`. This allows the `core` module to trigger platform-specific implementations without direct dependencies.
* **Entity–Component–System (ECS):** Used as the main gameplay architecture. Game objects such as the player, enemies, bullets, and collectibles are represented as entities composed of reusable components, while systems handle logic such as movement, physics, collision, or rendering.

## Testing & Login
* The account below has completed all levels and achieved some of the achievements.
* Email: test@a.com
* Password: 123456
* If you want to start over from the beginning, you can just register an account (Email does not need to be a real one).


## Running the App
* All the dependencies have been added in the gradle file.
* Normally, you only need to clone the repository and build/run it.
