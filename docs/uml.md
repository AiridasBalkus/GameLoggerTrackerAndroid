# UML Diagrams

These diagrams describe the Game Backlog Tracker as submitted for CA2 (v2.0.0). They are written in [Mermaid](https://mermaid.js.org/), which GitHub renders directly when you view this file.

The app uses **Model-View-Presenter**. The model package holds the data, persistence, statistics and Steam code. Each screen in the views package is a View (an Activity that only binds widgets and displays data) paired with a Presenter (state, decisions, navigation and model access).

## Class diagram: data layer

Screens only use the `GameStore` interface through `AppData`, which is how the CA1 in-memory store was replaced by the JSON store without changing any screen.

```mermaid
classDiagram
    direction TB

    class GameBacklogApp {
        <<Application>>
        +onCreate()
        +newImageLoader(context) ImageLoader
    }

    class AppData {
        <<object>>
        +games: GameStore
        +settings: SettingsStore
        +initialize(context: Context)
    }

    class GameStore {
        <<interface>>
        +findAll() List~GameModel~
        +findOne(id: Long) GameModel?
        +create(game: GameModel)
        +createAll(newGames: List~GameModel~)
        +update(game: GameModel) Boolean
        +delete(id: Long) Boolean
        +deleteAll() Int
    }

    class GameJSONStore {
        -file: File
        -games: ArrayList~GameModel~
        -lastId: AtomicLong
        -gson: Gson
        -load()
        -save()
    }

    class GameMemStore {
        -games: ArrayList~GameModel~
        -lastId: AtomicLong
    }

    class SettingsStore {
        -prefs: SharedPreferences
        +themeMode: ThemeMode
        +steamId: String?
        +steamName: String?
        +steamAvatarUrl: String?
        +linkSteam(id, name, avatarUrl)
        +unlinkSteam()
    }

    class GameModel {
        <<data class>>
        +id: Long
        +title: String
        +platform: String
        +status: GameStatus
        +rating: Int
        +playtimeHours: Int
        +notes: String
        +coverUri: String?
        +steamAppId: Long?
        +validate()
    }

    class GameStatus {
        <<enumeration>>
        WISHLIST
        BACKLOG
        PLAYING
        COMPLETED
        DROPPED
        +label: String
        +colorRes: Int
    }

    class SortOption {
        <<enumeration>>
        TITLE
        RATING
        PLAYTIME
        RECENT
        +labelRes: Int
        +comparator: Comparator
    }

    class ThemeMode {
        <<enumeration>>
        LIGHT
        DARK
        SYSTEM
        +nightMode: Int
    }

    class BacklogStats {
        <<data class>>
        +total: Int
        +countByStatus: Map
        +totalHours: Int
        +averageRating: Double?
        +completionPercent: Int
        +from(games: List~GameModel~) BacklogStats
    }

    GameBacklogApp ..> AppData : initialize()
    AppData --> GameStore : games
    AppData --> SettingsStore : settings
    GameStore <|.. GameJSONStore : implements
    GameStore <|.. GameMemStore : implements
    GameJSONStore "1" o-- "*" GameModel : stores
    GameModel --> GameStatus : status
    SettingsStore --> ThemeMode : themeMode
    SortOption ..> GameModel : compares
    BacklogStats ..> GameModel : calculated from
```

## Class diagram: Steam integration

`SteamApi` makes the HTTP calls on `Dispatchers.IO` and maps the JSON with Gson. `SteamImporter` turns Steam games into `GameModel`s and uses `steamAppId` to avoid duplicates on a second import.

```mermaid
classDiagram
    direction LR

    class SteamApi {
        -apiKey: String
        -gson: Gson
        +resolveVanityUrl(name: String) String?
        +getPlayer(steamId: String) SteamPlayer?
        +getOwnedGames(steamId: String) List~SteamGame~
        +getAnimatedAvatarUrl(steamId: String) String?
        -get(path, params) String
    }

    class SteamProfileInput {
        <<sealed interface>>
        +parse(raw: String) SteamProfileInput
    }
    class Id {
        +steamId: String
    }
    class Vanity {
        +name: String
    }
    class Invalid {
        <<object>>
    }

    class SteamImporter {
        <<object>>
        +STEAM_PLATFORM: String
        +import(store: GameStore, steamGames: List~SteamGame~) ImportResult
        +coverUrl(appId: Long) String
    }

    class ImportResult {
        <<data class>>
        +added: Int
        +updated: Int
    }

    class SteamPlayer {
        <<data class>>
        +steamid: String
        +personaname: String?
        +avatarfull: String?
    }

    class SteamGame {
        <<data class>>
        +appid: Long
        +name: String?
        +playtimeForever: Int
    }

    class GameStore {
        <<interface>>
    }

    SteamProfileInput <|-- Id
    SteamProfileInput <|-- Vanity
    SteamProfileInput <|-- Invalid
    SteamApi ..> SteamPlayer : returns
    SteamApi ..> SteamGame : returns
    SteamImporter ..> SteamGame : reads
    SteamImporter ..> GameStore : createAll / update
    SteamImporter ..> ImportResult : returns
```

## Class diagram: Views and Presenters (MVP)

Every View creates its Presenter in `onCreate` and passes itself in. The View calls `doXxx()` methods on the Presenter; the Presenter calls `showXxx()` methods on the View. Views never use `AppData` directly.

```mermaid
classDiagram
    direction TB

    class MainView {
        +showStats(total, playing, completed)
        +showSteamProfile(name, avatarUrl)
        +showNoSteamProfile()
        +showMessage(messageRes)
    }
    class MainPresenter {
        +doLoadStats()
        +doLoadProfile()
        +doShowGameList()
        +doAddGame()
        +doShowStatistics()
        +doShowSettings()
        +doShowProfile()
    }

    class GameListView {
        -adapter: GameAdapter
        +showGames(games, libraryEmpty)
        +showSortLabel(option)
        +showSortMenu(current)
        +showDeleteConfirmation(game)
        +showMessage(message)
    }
    class GameListPresenter {
        -searchQuery: String
        -statusFilter: GameStatus?
        -sortOption: SortOption
        +doRefresh()
        +doSearch(query)
        +doFilter(status)
        +doSort(option)
        +doEditGame(game)
        +doDelete(game)
    }
    class GameAdapter {
        +updateGames(newGames)
    }
    class GameListener {
        <<interface>>
        +onGameClick(game)
        +onGameLongClick(game) Boolean
    }

    class AddEditView {
        +showEditMode()
        +showGame(game)
        +showCover(coverUri)
        +showTitleError()
        +showPlaytimeError()
    }
    class AddEditPresenter {
        -editingId: Long?
        -coverUri: String?
        +doSave(title, platform, status, rating, playtimeText, notes)
        +doSelectCover()
        +doCancel()
    }

    class SettingsView {
        +showTheme(mode)
        +showGameCount(count)
        +showDeleteAllConfirmation(count)
    }
    class SettingsPresenter {
        +doSetTheme(mode)
        +doRequestDeleteAll()
        +doDeleteAll()
    }

    class StatisticsView {
        +showStats(stats)
        +showEmpty()
    }
    class StatisticsPresenter {
        +doLoadStats()
    }

    class ProfileView {
        +showLinked(name, avatarUrl)
        +showNotLinked()
        +showLoading(loading)
        +showImportResult(added, updated)
    }
    class ProfilePresenter {
        -steamApi: SteamApi
        +doLinkSteam(rawInput)
        +doImportLibrary()
        +doUnlinkSteam()
    }

    class AppData {
        <<object>>
    }

    MainView --> MainPresenter
    MainPresenter --> MainView
    GameListView --> GameListPresenter
    GameListPresenter --> GameListView
    GameListView ..|> GameListener
    GameListView *-- GameAdapter
    GameAdapter ..> GameListener : item tap / long-press
    AddEditView --> AddEditPresenter
    AddEditPresenter --> AddEditView
    SettingsView --> SettingsPresenter
    SettingsPresenter --> SettingsView
    StatisticsView --> StatisticsPresenter
    StatisticsPresenter --> StatisticsView
    ProfileView --> ProfilePresenter
    ProfilePresenter --> ProfileView

    MainPresenter ..> AppData
    GameListPresenter ..> AppData
    AddEditPresenter ..> AppData
    SettingsPresenter ..> AppData
    StatisticsPresenter ..> AppData
    ProfilePresenter ..> AppData
```

## Use case diagram

One actor, the player, manages their own backlog. Steam is an external system. Adding and editing include validation; both delete actions include a confirmation. Basic user accounts were planned but moved to future work (dashed).

```mermaid
flowchart LR
    player(("🧑 Player"))
    steam[["Steam Web API"]]

    subgraph app ["Game Backlog Tracker"]
        direction TB
        view(["View game list"])
        search(["Search, filter and sort"])
        add(["Add game"])
        edit(["Edit game"])
        cover(["Choose cover art"])
        del(["Delete game"])
        delAll(["Delete all games"])
        validate(["Validate game"])
        confirm(["Confirm deletion"])
        stats(["View statistics"])
        theme(["Change theme"])
        link(["Link Steam account"])
        importLib(["Import Steam library"])
        accounts(["Sign up / log in"])
    end

    player --- view
    player --- search
    player --- add
    player --- edit
    player --- del
    player --- delAll
    player --- stats
    player --- theme
    player --- link
    player --- importLib
    player -.- accounts

    add -. "«include»" .-> validate
    edit -. "«include»" .-> validate
    add -. "«extend»" .-> cover
    edit -. "«extend»" .-> cover
    del -. "«include»" .-> confirm
    delAll -. "«include»" .-> confirm

    link --- steam
    importLib --- steam

    classDef planned stroke-dasharray: 5 5,opacity:0.6
    class accounts planned
```

## Sequence diagram: adding a game (MVP)

```mermaid
sequenceDiagram
    actor Player
    participant View as AddEditView
    participant Presenter as AddEditPresenter
    participant Store as AppData.games (GameJSONStore)

    Player->>View: fill in the form, tap "Save"
    View->>Presenter: doSave(title, platform, status, rating, playtimeText, notes)
    Presenter->>Presenter: trim input, parse playtime
    alt title empty or playtime invalid
        Presenter->>View: showTitleError() / showPlaytimeError()
        View-->>Player: error shown on the field
    else input valid
        Presenter->>Store: create(game)
        Store->>Store: game.validate()
        Store->>Store: assign id, add to list, save() to games.json
        Presenter->>View: showMessage("Game added")
        Presenter->>View: finish()
    end
```

## Sequence diagram: importing a Steam library

```mermaid
sequenceDiagram
    actor Player
    participant View as ProfileView
    participant Presenter as ProfilePresenter
    participant Api as SteamApi
    participant Steam as Steam Web API
    participant Importer as SteamImporter
    participant Store as AppData.games

    Player->>View: tap "Import library"
    View->>Presenter: doImportLibrary()
    Presenter->>View: showLoading(true)
    Presenter->>Api: getOwnedGames(steamId) (coroutine, Dispatchers.IO)
    Api->>Steam: GET IPlayerService/GetOwnedGames
    Steam-->>Api: JSON (games or empty response)
    alt profile private
        Api-->>Presenter: null
        Presenter->>View: showMessage(private profile)
    else network error
        Api-->>Presenter: IOException
        Presenter->>View: showMessage(couldn't reach Steam)
    else games returned
        Api-->>Presenter: List of SteamGame
        Presenter->>Importer: import(store, games)
        Importer->>Store: findAll() to match by steamAppId
        Importer->>Store: update() playtime of already-imported games
        Importer->>Store: createAll(new games), one save
        Importer-->>Presenter: ImportResult(added, updated)
        Presenter->>View: showImportResult(added, updated)
    end
    Presenter->>View: showLoading(false)
```
