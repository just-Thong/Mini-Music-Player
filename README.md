# 🎵 Mini Music Player ✨

A **vibrant and colorful** music player built with **Java 23** and **Swing**, featuring stunning gradients, glass morphism effects, MVC architecture, and four classic design patterns.

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Design Patterns](#-design-patterns)
- [Project Structure](#-project-structure)
- [Installation & Setup](#-installation--setup)
- [How to Use](#-how-to-use)
- [Keyboard Shortcuts](#-keyboard-shortcuts)
- [Architecture](#-architecture)
- [Screenshots](#-screenshots)

---

## ✨ Features

### Core Functionality
- **Import MP3 files** from folders with automatic metadata extraction (title, artist, album, cover art)
- **Playback controls**: Play, Pause, Next, Previous, Seek, Volume
- **Multiple playback modes**: Sequential, Shuffle, Repeat One, Repeat All (Strategy Pattern)
- **Real-time search** for songs by title, artist, or album
- **Like/Unlike songs** with undo/redo support (Command Pattern)
- **Delete songs from library** with 🗑️ icon (MP3 files are NOT deleted from disk)
- **Undo/Redo Import**: Ctrl+Z to delete imported songs, Ctrl+Y to re-add them
- **Playlist management**: Create, edit, delete playlists, drag-and-drop songs
- **Recently Added**, **Most Played**, and **Favorites** sections

### Technical Highlights
- **MVC Architecture** for clean separation of concerns
- **Singleton Pattern** for database and player controller
- **Strategy Pattern** for flexible playback modes
- **Observer Pattern** for reactive UI updates
- **Command Pattern** for undo/redo operations
- **SQLite database** for persistent storage
- **Vibrant UI Theme** with gradients, glass morphism, and colorful accents

### 🎨 Visual Design
- **Gradient Backgrounds** - Beautiful purple-to-pink gradients throughout
- **Colorful Accents** - Electric blue, vibrant pink, neon green, and orange
- **Glass Morphism** - Semi-transparent panels with blur effects
- **Glow Effects** - Buttons and borders with luminous glows
- **Smooth Animations** - Hover effects and transitions

---

## 🛠 Tech Stack

| Component | Technology | Version |
|-----------|------------|---------|
| **Language** | Java | 23 |
| **Build Tool** | Maven | 3.x |
| **UI Framework** | Swing + FlatLaf | 3.4 |
| **Database** | SQLite | 3.46.0.0 |
| **Audio Playback** | JLayer (MP3) | 1.0.1 |
| **Metadata** | JAudioTagger | 3.0.1 |

### Maven Dependencies

```xml
<dependencies>
    <dependency>
        <groupId>org.xerial</groupId>
        <artifactId>sqlite-jdbc</artifactId>
        <version>3.46.0.0</version>
    </dependency>
    <dependency>
        <groupId>com.formdev</groupId>
        <artifactId>flatlaf</artifactId>
        <version>3.4</version>
    </dependency>
    <dependency>
        <groupId>javazoom</groupId>
        <artifactId>jlayer</artifactId>
        <version>1.0.1</version>
    </dependency>
    <dependency>
        <groupId>net.jthink</groupId>
        <artifactId>jaudiotagger</artifactId>
        <version>3.0.1</version>
    </dependency>
</dependencies>
```

---

## 🎨 Design Patterns

This project demonstrates **4 classic design patterns**:

### 1️⃣ Singleton Pattern

**Purpose**: Ensure only one instance exists for critical components.

**Implementation**:
- `AppDatabase` - Single database connection manager
- `PlayerController` - Single audio playback controller

```mermaid
classDiagram
    class AppDatabase {
        -static AppDatabase instance
        -Connection connection
        -AppDatabase()
        +static getInstance() AppDatabase
        +getConnection() Connection
        +close()
    }
    class PlayerController {
        -static PlayerController instance
        -JLayerAdapter audioPlayer
        -PlayerState playerState
        -PlayerController()
        +static getInstance() PlayerController
        +play() void
        +pause() void
    }
```

### 2️⃣ Strategy Pattern

**Purpose**: Define a family of algorithms (playback modes) and make them interchangeable.

**Implementation**:
- `PlayOrderStrategy` interface
- Concrete strategies: `SequentialStrategy`, `ShuffleStrategy`, `RepeatOneStrategy`, `RepeatAllStrategy`

```mermaid
classDiagram
    class PlayOrderStrategy {
        <<interface>>
        +getName() String
        +getNextSong() Song
        +getPreviousSong() Song
        +reset() void
    }
    class SequentialStrategy {
        +getName() String
        +getNextSong() Song
        +getPreviousSong() Song
    }
    class ShuffleStrategy {
        -List~Song~ shuffledPlaylist
        +getName() String
        +getNextSong() Song
        +getPreviousSong() Song
        +reset() void
    }
    class RepeatOneStrategy {
        +getName() String
        +getNextSong() Song
        +getPreviousSong() Song
    }
    class RepeatAllStrategy {
        +getName() String
        +getNextSong() Song
        +getPreviousSong() Song
    }
    PlayOrderStrategy <|.. SequentialStrategy
    PlayOrderStrategy <|.. ShuffleStrategy
    PlayOrderStrategy <|.. RepeatOneStrategy
    PlayOrderStrategy <|.. RepeatAllStrategy
```

### 3️⃣ Observer Pattern

**Purpose**: Notify UI components when player state changes.

**Implementation**:
- `PlayerState` (Subject) notifies observers every 200ms
- `PlayerObserver` interface
- Observers: `PlayerBar`, `SongsView`

```mermaid
classDiagram
    class PlayerState {
        -List~PlayerObserver~ observers
        -Song currentSong
        -boolean isPlaying
        -int currentPositionSec
        +addObserver(observer)
        +removeObserver(observer)
        -notifyObservers()
        +setPlaying(boolean)
        +setCurrentSong(Song)
    }
    class PlayerObserver {
        <<interface>>
        +onPlayerStateChanged(PlayerState)
    }
    class PlayerBar {
        +onPlayerStateChanged(PlayerState)
    }
    class SongsView {
        +onPlayerStateChanged(PlayerState)
    }
    PlayerState --> PlayerObserver : notifies
    PlayerObserver <|.. PlayerBar
    PlayerObserver <|.. SongsView
```

### 4️⃣ Command Pattern

**Purpose**: Encapsulate actions as objects to support undo/redo.

**Implementation**:
- `Command` interface with `execute()` and `undo()`
- Commands: `AddToPlaylistCommand`, `RemoveFromPlaylistCommand`, `ToggleLikeSongCommand`, `ReorderPlaylistCommand`
- `CommandManager` manages undo/redo stacks

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute() boolean
        +undo() boolean
        +getDescription() String
    }
    class CommandManager {
        -Stack~Command~ undoStack
        -Stack~Command~ redoStack
        +executeCommand(Command)
        +undo() boolean
        +redo() boolean
        +canUndo() boolean
        +canRedo() boolean
    }
    class ToggleLikeSongCommand {
        -SongService songService
        -Song song
        -boolean originalLiked
        +execute() boolean
        +undo() boolean
    }
    class AddToPlaylistCommand {
        -PlaylistService playlistService
        -int playlistId
        -Song song
        +execute() boolean
        +undo() boolean
    }
    Command <|.. ToggleLikeSongCommand
    Command <|.. AddToPlaylistCommand
    CommandManager --> Command : manages
```

---

## 📁 Project Structure

```
mini-music-player/
├── pom.xml
└── src/main/java/com/example/player/
    ├── Main.java                          # Entry point
    ├── config/
    │   ├── AppConfig.java                 # FlatLaf setup
    │   └── Constants.java                 # App constants
    ├── db/
    │   └── AppDatabase.java               # 🔹 Singleton: Database manager
    ├── model/
    │   ├── Song.java                      # Song entity
    │   ├── Playlist.java                  # Playlist entity
    │   ├── PlayerState.java               # 🔹 Observer: Subject
    │   └── observer/
    │       └── PlayerObserver.java        # 🔹 Observer: Interface
    ├── dao/
    │   ├── SongDao.java                   # DAO interface
    │   ├── PlaylistDao.java               # DAO interface
    │   └── impl/
    │       ├── SongDaoImpl.java           # JDBC implementation
    │       └── PlaylistDaoImpl.java       # JDBC implementation
    ├── service/
    │   ├── SongService.java               # Business logic
    │   ├── PlaylistService.java           # Business logic
    │   └── ScanService.java               # Folder scanning
    ├── audio/
    │   ├── PlayerController.java          # 🔹 Singleton: Playback control
    │   ├── JLayerAdapter.java             # MP3 playback wrapper
    │   ├── PlayOrderStrategy.java         # 🔹 Strategy: Interface
    │   └── impl/
    │       ├── SequentialStrategy.java    # 🔹 Strategy: Sequential
    │       ├── ShuffleStrategy.java       # 🔹 Strategy: Shuffle
    │       ├── RepeatOneStrategy.java     # 🔹 Strategy: Repeat One
    │       └── RepeatAllStrategy.java     # 🔹 Strategy: Repeat All
    ├── command/
    │   ├── Command.java                   # 🔹 Command: Interface
    │   ├── CommandManager.java            # 🔹 Command: Manager
    │   ├── AddToPlaylistCommand.java      # 🔹 Command: Add song
    │   ├── RemoveFromPlaylistCommand.java # 🔹 Command: Remove song
    │   ├── ToggleLikeSongCommand.java     # 🔹 Command: Like/Unlike
    │   └── ReorderPlaylistCommand.java    # 🔹 Command: Reorder
    ├── ui/
    │   ├── AppFrame.java                  # Main window
    │   ├── components/
    │   │   ├── PlayerBar.java             # 🔹 Observer: UI component
    │   │   ├── Sidebar.java               # Navigation sidebar
    │   │   ├── SongTable.java             # Song list table
    │   │   └── SearchField.java           # Real-time search
    │   ├── views/
    │   │   ├── HomeView.java              # Home dashboard
    │   │   ├── SongsView.java             # All songs view
    │   │   ├── PlaylistsView.java         # Playlist management
    │   │   └── SettingsView.java          # Settings & scan
    │   └── util/
    │       ├── UIUtils.java               # UI helpers
    │       └── Icons.java                 # Vector icons
    └── util/
        ├── TimeFmt.java                   # Time formatting
        ├── ImageUtil.java                 # Image processing
        └── Preferences.java               # Settings persistence
```

---

## 🚀 Installation & Setup

### Prerequisites

- **JDK 23** or higher
- **Maven 3.x**
- **NetBeans 19+** (optional, but recommended)

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd mini-music-player
```

### Step 2: Build with Maven

```bash
mvn clean package
```

This will:
1. Download all dependencies
2. Compile the source code
3. Create a fat JAR with all dependencies in `target/mini-music-player-1.0.0.jar`

### Step 3: Run the Application

#### Option A: Using Maven
```bash
mvn exec:java
```

#### Option B: Using the JAR
```bash
java -jar target/mini-music-player-1.0.0.jar
```

#### Option C: Using NetBeans
1. Open NetBeans
2. **File → Open Project** → Select `mini-music-player` folder
3. Right-click project → **Run**

---

## 📖 How to Use

### 1. Import Music (3 ways)

#### Method 1: From Home Screen (Recommended)
1. Open the app - you'll see a **"📂 Import Music"** button (pink-orange gradient) on the home screen
2. Click the button
3. Select a folder containing MP3 files
4. Wait for the import to complete
5. Your songs will appear in all sections!

**💡 Tip**: After importing, use **Edit → Undo (Ctrl+Z)** to remove imported songs. Use **Redo (Ctrl+Y)** to re-add them!

#### Method 2: From Settings
1. Click **Settings** (⚙️) in the sidebar
2. Find the **"Music Library"** section
3. Click **"📂 Import Music Folder"**
4. Select your music folder
5. Monitor the progress bar

#### Method 3: From Sidebar
1. Click on **Songs** in the sidebar
2. Look for the import option in the top bar

### 2. Browse and Manage Songs

- **Home**: See recently added, most played, and favorite songs
- **Songs**: View all imported songs with search
- **Playlists**: Create and manage custom playlists
- **Favorites**: View all liked songs

### 3. Delete Songs from Library

Want to remove a song from your library?

1. Go to **Songs**, **Home**, or **Playlists** view
2. Find the song you want to remove
3. Click the **🗑️ (trash icon)** in the last column
4. Confirm deletion
5. ✅ Song is removed from database (MP3 file is NOT deleted from your computer)

**Note**: Deleting a song only removes it from the app's library. Your actual MP3 file remains on your computer.

### 4. Undo/Redo Import

**New in v1.1!**

- **After importing**: Press **Edit → Undo (Ctrl+Z)** to DELETE all just-imported songs
- **After undo**: Press **Edit → Redo (Ctrl+Y)** to RE-ADD deleted songs
- **Can undo/redo multiple times** if you imported multiple times

**Example**:
```
1. Import 10 songs → ✅ Added to library
2. Ctrl+Z (Undo) → ❌ Deleted 10 songs
3. Ctrl+Y (Redo) → ✅ Re-added 10 songs
```

### 5. Playback Controls

- **Double-click** a song to play
- Use **Play/Pause**, **Next**, **Previous** buttons in the player bar
- **Seek** by dragging the progress slider
- **Adjust volume** with the volume slider
- **Change playback mode** with the dropdown (Sequential/Shuffle/Repeat)

### 6. Manage Playlists

1. Go to **Playlists** view
2. Click **"+ New"** to create a playlist
3. Drag songs from the song table to the playlist (future enhancement)
4. Use **Undo/Redo** (Ctrl+Z / Ctrl+Y) to revert changes

### 7. Like Songs

- Click the **♡** icon next to a song to like/unlike
- Changes are recorded in the database
- Use **Ctrl+Z** to undo

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| `Space` | Play / Pause |
| `Ctrl + →` | Next Song |
| `Ctrl + ←` | Previous Song |
| `Ctrl + Z` | Undo |
| `Ctrl + Y` | Redo |

---

## 🏗 Architecture

### MVC Pattern

```
┌─────────────────────────────────────────────────────────┐
│                         View (UI)                        │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │  HomeView    │  │   SongsView   │  │ PlaylistsView│ │
│  │  PlayerBar   │  │  SearchField  │  │  SongTable   │ │
│  └──────────────┘  └───────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ▲
                          │ updates
                          │
┌─────────────────────────────────────────────────────────┐
│                    Controller (Logic)                    │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │PlayerControl │  │CommandManager │  │  AppFrame    │ │
│  └──────────────┘  └───────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ▲
                          │ queries/commands
                          │
┌─────────────────────────────────────────────────────────┐
│                      Model (Data)                        │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │ SongService  │  │PlaylistService│  │  ScanService │ │
│  │   SongDao    │  │  PlaylistDao  │  │  AppDatabase │ │
│  └──────────────┘  └───────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### Database Schema

```sql
CREATE TABLE song (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    path TEXT UNIQUE NOT NULL,
    title TEXT,
    artist TEXT,
    album TEXT,
    duration_sec INTEGER,
    liked INTEGER DEFAULT 0,
    play_count INTEGER DEFAULT 0,
    artwork BLOB
);

CREATE TABLE playlist (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT UNIQUE NOT NULL
);

CREATE TABLE playlist_song (
    playlist_id INTEGER NOT NULL,
    song_id INTEGER NOT NULL,
    position INTEGER NOT NULL,
    PRIMARY KEY (playlist_id, song_id),
    FOREIGN KEY (playlist_id) REFERENCES playlist(id) ON DELETE CASCADE,
    FOREIGN KEY (song_id) REFERENCES song(id) ON DELETE CASCADE
);

CREATE TABLE app_settings (
    key TEXT PRIMARY KEY,
    value TEXT
);
```

Database file location: `D:\Downloads\2212469_NguyenThanhHuyThong_MusicPlayer\Database\music_player.db`

**New in v1.1**: Database is now stored in a fixed location for easier backup and management.

You can open the database folder directly from **Settings → Database Location → 📁 Open Folder**

---

## 🎨 UI Features

### Vibrant Gradient Theme 🌈
- **Purple Gradients** - Deep purple (#240046) to bright purple (#9D4EDD)
- **Colorful Accents**:
  - 💜 Purple (#9D4EDD) - Primary
  - 💗 Pink (#FF006E) - Secondary
  - 💙 Electric Blue (#3A86FF)
  - 🧡 Orange (#FF6B35)
  - 💚 Neon Green (#06FFA5)
- **Smooth gradients** on sidebar and player bar
- **Glow effects** on hover and active states
- **Vibrant borders** with accent colors
- **Glass morphism** for modern look

### Interactive Components
- **Gradient Sidebar** - Purple gradient with colorful menu items
- **Colorful Buttons** - Each with unique gradient (pink-to-orange, blue-to-green)
- **Glowing Search Bar** - Purple border that glows pink on focus
- **Gradient Player Bar** - Horizontal gradient at bottom
- **Section Headers** - Each section has its own accent color

## 📸 Screenshots

### Home View
- **Prominent Import Button** in green (#1DB954)
- Recently Added, Most Played, and Favorites sections
- Clean layout with section headers

### Songs View
- Real-time search functionality
- Sortable columns
- Like/Unlike with visual feedback

### Playlists View
- Create/edit/delete playlists
- Drag-and-drop song management (future)

### Player Bar
- Artwork display
- Play/Pause/Next/Previous controls
- Seek slider with time display
- Volume control
- Playback mode selector

---

## 🧪 Testing

To test the application:

1. **Import MP3 files** from your music library
2. **Play songs** and verify metadata is displayed correctly
3. **Test playback modes**: Sequential, Shuffle, Repeat One, Repeat All
4. **Test undo/redo import**: Import songs, then Ctrl+Z to delete, Ctrl+Y to re-add
5. **Test delete**: Click 🗑️, confirm deletion, verify MP3 file still exists
6. **Test search**: Type in the search field and verify real-time filtering
7. **Test keyboard shortcuts**: Space, Ctrl+→, Ctrl+←, Ctrl+Z, Ctrl+Y

---

## 🐛 Known Limitations & Recent Fixes

### ✅ Recently Fixed & Added

#### v1.1.1 (Latest)
1. **Seek Fixed** - ✅ FIXED: Seeking now works correctly, doesn't restart from beginning
2. **Volume Control** - ✅ IMPROVED: Added Java Sound API volume control (system-level)
3. **Duration Accuracy** - ✅ IMPROVED: Uses JLayer frame counting for accurate duration

#### v1.1.0
1. **Delete Songs** - ✨ NEW: Click 🗑️ icon to remove songs from library
2. **Fixed Database Path** - ✨ NEW: Database now in `D:\Downloads\2212469_NguyenThanhHuyThong_MusicPlayer\Database`
3. **Open Database Folder** - ✨ NEW: Button in Settings to open database folder in explorer
4. **Undo/Redo Import** - ✨ NEW: Ctrl+Z to delete imported songs, Ctrl+Y to re-add them

#### v1.0.1
1. **Pause Button** - ✅ FIXED: Pause now properly stops audio playback
2. **Large Files** - ✅ IMPROVED: Better support for files up to 100MB
3. **Resume Playback** - ✅ FIXED: Resume now continues from paused position
4. **Error Handling** - ✅ IMPROVED: Better error messages for file issues

### ⚠️ Current Limitations
1. **Volume control**: Volume control works via system-level API. May not work on all systems.
2. **Seek accuracy**: Seeking is approximate (±1-2 seconds) due to MP3 frame-based navigation.
3. **MP3 only**: Only MP3 format is supported. Other formats (FLAC, WAV) not supported yet.
4. **Very large files**: Files >100MB may have performance issues. Recommended: <100MB (≈1.5 hours at 128kbps).
5. **Corrupted MP3s**: Files with invalid headers may import but not play. Re-encode with VLC to fix.

### 📝 File Size Recommendations
- **< 20 MB**: ✅ Excellent performance
- **20-50 MB**: ✅ Good (warning logged)
- **50-100 MB**: ⚠️ OK but may be slower
- **> 100 MB**: ❌ Not recommended (may cause OutOfMemory)

**Tip**: If a file doesn't play, check its size and try converting to lower bitrate (128kbps recommended).

See [KNOWN_ISSUES.md](KNOWN_ISSUES.md) for detailed information.

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Commit your changes: `git commit -am 'Add new feature'`
4. Push to the branch: `git push origin feature/my-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License.

---

## 👥 Authors

- **Mini Music Player Team**
- Built as a demonstration of design patterns and modern Java Swing development

---

## 🙏 Acknowledgments

- **FlatLaf** for the modern Look and Feel
- **JLayer** for MP3 playback
- **JAudioTagger** for metadata extraction
- **SQLite** for lightweight database management
- **Spotify** for UI/UX inspiration

---

## 📞 Support

For issues or questions, please open an issue on GitHub.

**Enjoy your music! 🎶**

