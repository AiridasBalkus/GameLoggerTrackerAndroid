# Game Backlog Tracker
An Android app for keeping track of the games you want to play, are playing and have finished. Built in Kotlin with Android Studio for the Mobile Application Development 1 module (CA1 and CA2).

**Author:** Airidas Balkus (20107228)

## Features

### CA1
- Scrollable list of cards showing each game's title, platform, status, star rating, playtime and notes.
- Add games with a title, platform, status (Wishlist, Backlog, Playing, Completed, Dropped), a 0 to 5 star rating, playtime in hours and notes.
- Edit games with every field pre-filled, and delete games with a confirmation dialog.
- Backlog summary on the main menu (total, playing and completed counts).
- Colour-coded status badges, an empty-state message and input validation.
- Search by title or platform, and filter by status with chips; search and filter work together.

### CA2
- JSON persistence: games are saved to `games.json` with Gson after every change and reloaded on startup.
- Cover art: pick an image from the device for each game; it is shown on the form and on every card (Coil).
- Card gestures: tap a game to edit it, long-press to delete it (with confirmation).
- Sorting: Title, Rating, Playtime or Recently added from a popup menu; the choice is remembered.
- Model validation: `GameModel.validate()` is enforced by the store on every create and update.
- Splash screen using the AndroidX SplashScreen API.
- Navigation drawer and toolbars: drawer on the main screen; toolbars with Up navigation on every other screen.
- Settings: Light / Dark / System theme (saved and applied at startup) and "Delete all games".
- Statistics: games, hours played, average rating, completion percentage and a per-status breakdown.
- Steam integration (Steam Web API):
  - Link a Steam account by profile URL, SteamID64 or custom name.
  - Shows the Steam display name and avatar (animated avatars supported) on the Profile screen, the main toolbar and the drawer header.
  - Import the owned games library with playtime and cover images. Games are matched by Steam app ID, so importing again never creates duplicates and only updates playtime.
- Logging with Timber throughout the app.

## Screenshots
<!-- Replace these with CA2 screenshots -->
| Main menu | Game list | Add / edit |
|---|---|---|
| ![Main menu](docs/Screenshots/Main_menu-CA2.jpg) | ![Game list](docs/Screenshots/Game_List_CA2.jpg) | ![Add game](docs/Screenshots/Add_Edit_CA2.jpg) |

## Architecture
The app follows the **Model-View-Presenter (MVP)** pattern from the module's Placemark lectures.

- **Model** (`models` package)
  - `GameModel` data class with `validate()`, plus the `GameStatus`, `SortOption` and `ThemeMode` enums.
  - `GameStore` interface for the CRUD operations, implemented by `GameJSONStore` (Gson, used by the app) and `GameMemStore` (in-memory, from CA1). Screens only depend on the interface.
  - `SettingsStore` keeps the theme and the linked Steam account in SharedPreferences.
  - `BacklogStats` calculates the statistics from the game list.
  - `AppData` is the single place the stores are created, initialised once by the `GameBacklogApp` Application class.
  - `models.steam`: `SteamApi` (Steam Web API calls on a background coroutine), `SteamProfileInput` (parses a URL, ID or custom name) and `SteamImporter` (turns Steam games into `GameModel`s without duplicates).
- **Views and Presenters** (`views` package, one sub-package per screen): Main, GameList, AddEdit, Settings, Statistics and Profile. Each Activity is a "dumb" View that binds widgets and forwards every event to its Presenter (`doXxx()` methods). The Presenter holds the screen's state, talks to the model and tells the View what to show (`showXxx()` methods).

Class, use case and sequence diagrams are in [docs/uml.md](docs/uml.md). They are written in Mermaid, so GitHub renders them when you open the file.

## Development process
Each feature started as a GitHub issue, was built on its own `feature/issue-N-...` branch, merged through a pull request into `Develop`, and released to `main` with a tag (`v0.1.0` to `v2.0.0`).

## Running the app
1. Clone the repository and open it in Android Studio.
2. **Steam features (optional):** get a Steam Web API key from https://steamcommunity.com/dev/apikey and add it to `local.properties` (this file is not committed):
   ```
   STEAM_API_KEY=your_key_here
   ```
   Without a key, the app works normally and the Profile screen shows a message instead of linking.
3. Let Gradle sync, then run on an emulator or a device with Android 7.0 (API 24) or later.
4. To import a library, the Steam profile's game details must be set to **Public**.

## AI usage
AI assistance was used during this project. What it was used for is described in [docs/AI_Usage.md](docs/AI_Usage.md).

## Built with
- Kotlin, coroutines
- AndroidX (AppCompat, RecyclerView, core-splashscreen, lifecycle)
- Material Components (Material 3)
- Gson (JSON persistence and Steam responses)
- Coil 3 with GIF and OkHttp network support (images)
- Timber (logging)
- Steam Web API

## References
- Mobile App Development 1 lab notes (SETU, tutors.dev): RecyclerView listener refactor, image picker and validation, JSON persistence, MVP.
- Steam Web API: https://steamcommunity.com/dev, https://developer.valvesoftware.com/wiki/Steam_Web_API, https://steamapi.xpaw.me/IPlayerService (GetAnimatedAvatar).
- Android developer documentation: SplashScreen API, AppCompatDelegate night mode, Activity Result APIs, coroutines and lifecycleScope.
- Coil documentation: https://coil-kt.github.io/coil/
