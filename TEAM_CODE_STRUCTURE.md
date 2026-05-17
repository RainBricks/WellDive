# WellDive Java Code Structure Guide

This file explains where new Java classes should be added in this LibGDX project and how the codebase should be organized going forward.

## Project modules

This project has three code modules:

- `core`
- `android`
- `lwjgl3`

Each module has a different responsibility.

## Where teammates should write most game code

Most new game logic should go in:

- `core/src/main/java/com/WellDive/`

This is the shared game module used by both Android and desktop.

Put these kinds of classes in `core`:

- game logic
- screens
- player and enemy logic
- map logic
- collision logic
- UI built with LibGDX Scene2D
- asset loading
- utility classes used by the whole game

Do not put Android-only or desktop-only code in `core`.

## What should stay in `android`

Android-specific code should go in:

- `android/src/main/java/com/WellDive/android/`

This module should stay very small.

Only put Android platform code here, for example:

- `AndroidLauncher`
- Android permissions
- Android services or integrations
- code that directly uses Android SDK classes

Do not put shared gameplay classes here.

## What should stay in `lwjgl3`

Desktop-specific code should go in:

- `lwjgl3/src/main/java/com/WellDive/lwjgl3/`

This module should also stay small.

Only put desktop launcher and desktop-only integration code here, for example:

- `Lwjgl3Launcher`
- desktop window configuration
- desktop-only debugging helpers
- platform-specific file chooser or desktop integrations

Do not put shared gameplay classes here.

## Recommended package structure inside `core`

To keep the project maintainable, add new classes under feature-focused subpackages inside `core`.

Recommended layout:

```text
core/src/main/java/com/WellDive/
  Main.java
  game/
    GameApp.java
    GameConfig.java
  screens/
    MenuScreen.java
    GameScreen.java
    PauseScreen.java
  entities/
    Player.java
    Enemy.java
  components/
    HealthComponent.java
    MovementComponent.java
  systems/
    CollisionSystem.java
    SpawnSystem.java
  input/
    InputHandler.java
  assets/
    AssetLoader.java
  ui/
    Hud.java
    MainMenuView.java
  util/
    Constants.java
```

You do not need every folder immediately. Create packages only when they are needed.

## Practical rules for adding new classes

1. If the class is used by both Android and desktop, put it in `core`.
2. If the class imports `android.*`, put it in `android`.
3. If the class only changes desktop startup or desktop tools, put it in `lwjgl3`.
4. Keep launcher classes thin. Launchers should mostly configure the app and start `Main`.
5. Prefer creating new subpackages in `core` instead of adding everything directly next to `Main.java`.

## Assets

Shared assets should go in:

- `assets/`

Examples:

- textures
- sounds
- music
- bitmap fonts
- UI skins
- tile maps

Classes in `core` should load assets from `assets/`.

## Current package note

The current root package generated for this project is:

- `com.WellDive`

This works, and teammates should keep using it for now so the project stays consistent.

Java package names are usually all lowercase, so if the team wants cleaner conventions later, we can do one coordinated rename of the whole project instead of mixing styles.

## Current important files

- Shared game entry point: `core/src/main/java/com/WellDive/Main.java`
- Android launcher: `android/src/main/java/com/WellDive/android/AndroidLauncher.java`
- Desktop launcher: `lwjgl3/src/main/java/com/WellDive/lwjgl3/Lwjgl3Launcher.java`

## Short version

- Write almost all new game classes in `core`.
- Keep `android` only for Android-specific launcher and integrations.
- Keep `lwjgl3` only for desktop launcher and desktop-specific code.
- Organize `core` using subpackages such as `screens`, `entities`, `systems`, `ui`, and `util`.
