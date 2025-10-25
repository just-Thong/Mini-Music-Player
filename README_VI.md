# 🎵 Mini Music Player ✨

Một **trình phát nhạc đầy màu sắc và sinh động** được xây dựng bằng **Java 23** và **Swing**, với gradient tuyệt đẹp, hiệu ứng glass morphism, kiến trúc MVC, và bốn mẫu thiết kế kinh điển.

## 📋 Mục Lục

- [Tính Năng](#-tính-năng)
- [Công Nghệ](#-công-nghệ)
- [Mẫu Thiết Kế](#-mẫu-thiết-kế)
- [Cấu Trúc Dự Án](#-cấu-trúc-dự-án)
- [Cài Đặt & Chạy](#-cài-đặt--chạy)
- [Hướng Dẫn Sử Dụng](#-hướng-dẫn-sử-dụng)
- [Phím Tắt](#️-phím-tắt)
- [Kiến Trúc](#-kiến-trúc)

---

## ✨ Tính Năng

### Chức Năng Cơ Bản
- **Import file MP3** từ thư mục với tự động trích xuất metadata (tên bài, nghệ sĩ, album, ảnh bìa)
- **Điều khiển phát nhạc**: Play, Pause, Next, Previous, Seek, Volume
- **Nhiều chế độ phát**: Sequential (tuần tự), Shuffle (ngẫu nhiên), Repeat One (lặp một bài), Repeat All (lặp tất cả) - Strategy Pattern
- **Tìm kiếm real-time** theo tên bài, nghệ sĩ, hoặc album
- **Thích/Bỏ thích bài hát** với hỗ trợ undo/redo (Command Pattern)
- **Quản lý playlist**: Tạo, sửa, xóa playlist
- **Xóa bài hát khỏi thư viện**: Click icon 🗑️ để xóa (file MP3 không bị xóa khỏi máy)
- **Undo/Redo Import**: Ctrl+Z để xóa các file vừa import, Ctrl+Y để thêm lại
- **Phần Recently Added**, **Most Played**, và **Favorites**

### Điểm Nổi Bật Kỹ Thuật
- **Kiến trúc MVC** để tách biệt rõ ràng
- **Singleton Pattern** cho database và player controller
- **Strategy Pattern** cho các chế độ phát linh hoạt
- **Observer Pattern** cho cập nhật UI tự động
- **Command Pattern** cho undo/redo
- **SQLite database** lưu trữ cố định
- **Giao diện rực rỡ** với gradient, glass morphism, và màu sắc đa dạng

### 🎨 Thiết Kế Giao Diện
- **Gradient Backgrounds** - Gradient tím-hồng đẹp mắt
- **Màu Sắc Đa Dạng** - Xanh điện, hồng rực, xanh neon, và cam
- **Glass Morphism** - Panel trong suốt với hiệu ứng blur
- **Hiệu Ứng Phát Sáng** - Button và viền phát sáng
- **Animation Mượt Mà** - Hiệu ứng hover và chuyển động

---

## 🛠 Công Nghệ

| Thành Phần | Công Nghệ | Phiên Bản |
|-----------|-----------|-----------|
| **Ngôn Ngữ** | Java | 23 |
| **Build Tool** | Maven | 3.x |
| **UI Framework** | Swing + FlatLaf | 3.4 |
| **Database** | SQLite | 3.46.0.0 |
| **Phát Nhạc** | JLayer (MP3) | 1.0.1 |
| **Metadata** | JAudioTagger | 3.0.1 |

---

## 🎨 Mẫu Thiết Kế

Dự án này minh họa **4 mẫu thiết kế kinh điển**:

### 1️⃣ Singleton Pattern

**Mục đích**: Đảm bảo chỉ có một instance cho các thành phần quan trọng.

**Triển khai**:
- `AppDatabase` - Quản lý kết nối database duy nhất
- `PlayerController` - Controller phát nhạc duy nhất

### 2️⃣ Strategy Pattern

**Mục đích**: Định nghĩa họ các thuật toán (chế độ phát) và làm chúng có thể thay thế lẫn nhau.

**Triển khai**:
- `PlayOrderStrategy` interface
- Các strategy cụ thể: `SequentialStrategy`, `ShuffleStrategy`, `RepeatOneStrategy`, `RepeatAllStrategy`

### 3️⃣ Observer Pattern

**Mục đích**: Thông báo cho các component UI khi trạng thái player thay đổi.

**Triển khai**:
- `PlayerState` (Subject) thông báo observers mỗi 200ms
- `PlayerObserver` interface
- Observers: `PlayerBar`, `SongsView`

### 4️⃣ Command Pattern

**Mục đích**: Đóng gói các hành động thành objects để hỗ trợ undo/redo.

**Triển khai**:
- `Command` interface với `execute()` và `undo()`
- Commands: `ImportSongsCommand`, `AddToPlaylistCommand`, `RemoveFromPlaylistCommand`, `ToggleLikeSongCommand`
- `CommandManager` quản lý undo/redo stacks

---

## 📁 Cấu Trúc Dự Án

```
mini-music-player/
├── pom.xml
└── src/main/java/com/example/player/
    ├── Main.java                          # Entry point
    ├── config/
    │   ├── AppConfig.java                 # FlatLaf setup
    │   └── Constants.java                 # Hằng số ứng dụng
    ├── db/
    │   └── AppDatabase.java               # 🔹 Singleton: Quản lý Database
    ├── model/
    │   ├── Song.java                      # Entity bài hát
    │   ├── Playlist.java                  # Entity playlist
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
    │   └── ScanService.java               # Quét thư mục
    ├── audio/
    │   ├── PlayerController.java          # 🔹 Singleton: Điều khiển phát nhạc
    │   ├── JLayerAdapter.java             # MP3 playback wrapper
    │   ├── PlayOrderStrategy.java         # 🔹 Strategy: Interface
    │   └── impl/
    │       ├── SequentialStrategy.java    # 🔹 Strategy: Tuần tự
    │       ├── ShuffleStrategy.java       # 🔹 Strategy: Ngẫu nhiên
    │       ├── RepeatOneStrategy.java     # 🔹 Strategy: Lặp 1
    │       └── RepeatAllStrategy.java     # 🔹 Strategy: Lặp tất cả
    ├── command/
    │   ├── Command.java                   # 🔹 Command: Interface
    │   ├── CommandManager.java            # 🔹 Command: Manager
    │   ├── ImportSongsCommand.java        # 🔹 Command: Import với Undo/Redo
    │   ├── AddToPlaylistCommand.java      # 🔹 Command: Thêm bài
    │   ├── RemoveFromPlaylistCommand.java # 🔹 Command: Xóa bài
    │   ├── ToggleLikeSongCommand.java     # 🔹 Command: Thích/Bỏ thích
    │   └── ReorderPlaylistCommand.java    # 🔹 Command: Sắp xếp lại
    ├── ui/
    │   ├── AppFrame.java                  # Cửa sổ chính
    │   ├── components/
    │   │   ├── PlayerBar.java             # 🔹 Observer: UI component
    │   │   ├── Sidebar.java               # Thanh menu
    │   │   ├── SongTable.java             # Bảng danh sách bài hát
    │   │   └── SearchField.java           # Tìm kiếm real-time
    │   ├── views/
    │   │   ├── HomeView.java              # Trang chủ
    │   │   ├── SongsView.java             # Tất cả bài hát
    │   │   ├── PlaylistsView.java         # Quản lý playlist
    │   │   └── SettingsView.java          # Cài đặt
    │   └── util/
    │       ├── UIUtils.java               # UI helpers
    │       ├── GradientPanel.java         # Panel với gradient
    │       ├── ColorfulButton.java        # Button màu sắc
    │       └── Icons.java                 # Vector icons
    └── util/
        ├── TimeFmt.java                   # Format thời gian
        ├── ImageUtil.java                 # Xử lý ảnh
        └── Preferences.java               # Lưu cài đặt
```

---

## 🚀 Cài Đặt & Chạy

### Yêu Cầu

- **JDK 23** trở lên
- **Maven 3.x**
- **NetBeans 19+** (tùy chọn, nhưng khuyến nghị)

### Bước 1: Clone Repository

```bash
git clone <repository-url>
cd mini-music-player
```

### Bước 2: Build với Maven

```bash
mvn clean package
```

Lệnh này sẽ:
1. Tải tất cả dependencies
2. Compile source code
3. Tạo fat JAR với tất cả dependencies trong `target/mini-music-player-1.0.0.jar`

### Bước 3: Chạy Ứng Dụng

#### Option A: Dùng Maven
```bash
mvn exec:java
```

#### Option B: Dùng JAR
```bash
java -jar target/mini-music-player-1.0.0.jar
```

#### Option C: Dùng NetBeans
1. Mở NetBeans
2. **File → Open Project** → Chọn thư mục `mini-music-player`
3. Right-click project → **Run** (hoặc F6)

---

## 📖 Hướng Dẫn Sử Dụng

### 1. Import Nhạc (3 cách)

#### Cách 1: Từ Trang Chủ (Khuyến Nghị)
1. Mở app - bạn sẽ thấy nút **"📂 Import Music"** màu hồng-cam ở góc trên
2. Click nút
3. Chọn thư mục chứa file MP3
4. Đợi import hoàn tất
5. Bài hát sẽ xuất hiện ở tất cả các phần!

**💡 Mẹo**: Sau khi import, dùng **Edit → Undo (Ctrl+Z)** để xóa các bài vừa import. Dùng **Redo (Ctrl+Y)** để thêm lại!

#### Cách 2: Từ Settings
1. Click **Settings** (⚙️) ở thanh sidebar
2. Tìm phần **"Music Library"**
3. Click **"📂 Import Music Folder"**
4. Chọn thư mục nhạc của bạn
5. Theo dõi thanh progress

#### Cách 3: Từ Sidebar
1. Click **Songs** ở sidebar
2. Tìm nút import ở thanh trên

### 2. Xem và Quản Lý Bài Hát

- **Home**: Xem bài hát mới thêm, phát nhiều nhất, và yêu thích
- **Songs**: Xem tất cả bài hát với tìm kiếm
- **Playlists**: Tạo và quản lý playlist
- **Favorites**: Xem tất cả bài hát đã thích

### 3. Xóa Bài Hát Khỏi Thư Viện

Muốn xóa bài hát khỏi thư viện?

1. Vào **Songs**, **Home**, hoặc **Playlists**
2. Tìm bài hát muốn xóa
3. Click **🗑️ (icon thùng rác)** ở cột cuối cùng
4. Xác nhận xóa
5. ✅ Bài hát bị xóa khỏi database (file MP3 KHÔNG bị xóa khỏi máy tính)

**Lưu ý**: Xóa bài hát chỉ xóa khỏi thư viện app. File MP3 thật vẫn còn trên máy tính của bạn.

### 4. Undo/Redo Import

**Tính năng mới v1.1!**

- **Sau khi import**: Bấm **Edit → Undo (Ctrl+Z)** để XÓA tất cả bài hát vừa import
- **Sau khi undo**: Bấm **Edit → Redo (Ctrl+Y)** để THÊM LẠI các bài hát đã xóa
- **Có thể undo/redo nhiều lần** nếu bạn import nhiều lần

**Ví dụ**:
```
1. Import 10 bài hát → ✅ Thêm vào thư viện
2. Ctrl+Z (Undo) → ❌ Xóa 10 bài hát
3. Ctrl+Y (Redo) → ✅ Thêm lại 10 bài hát
```

### 5. Điều Khiển Phát Nhạc

- **Double-click** vào bài hát để phát
- Dùng **Play/Pause**, **Next**, **Previous** ở thanh player dưới cùng
- **Seek** bằng cách kéo thanh progress
- **Điều chỉnh volume** với thanh volume
- **Đổi chế độ phát** với dropdown (Sequential/Shuffle/Repeat)

### 6. Quản Lý Playlist

1. Vào **Playlists** view
2. Click **"+ New"** để tạo playlist
3. Dùng **Undo/Redo** (Ctrl+Z / Ctrl+Y) để hoàn tác thay đổi

### 7. Thích Bài Hát

- Click icon **♡** bên cạnh bài hát để thích/bỏ thích
- Thay đổi được lưu vào database
- Dùng **Ctrl+Z** để undo

---

## ⌨️ Phím Tắt

| Phím Tắt | Chức Năng |
|----------|-----------|
| `Space` | Play / Pause |
| `Ctrl + →` | Bài Tiếp Theo |
| `Ctrl + ←` | Bài Trước Đó |
| `Ctrl + Z` | Undo (Hoàn tác) |
| `Ctrl + Y` | Redo (Làm lại) |

---

## 🏗 Kiến Trúc

### Mẫu MVC

```
┌─────────────────────────────────────────────────────────┐
│                         View (UI)                        │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │  HomeView    │  │   SongsView   │  │ PlaylistsView│ │
│  │  PlayerBar   │  │  SearchField  │  │  SongTable   │ │
│  └──────────────┘  └───────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ▲
                          │ cập nhật
                          │
┌─────────────────────────────────────────────────────────┐
│                    Controller (Logic)                    │
│  ┌──────────────┐  ┌───────────────┐  ┌──────────────┐ │
│  │PlayerControl │  │CommandManager │  │  AppFrame    │ │
│  └──────────────┘  └───────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
                          ▲
                          │ truy vấn/lệnh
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

**Vị trí database**: `D:\Downloads\2212469_NguyenThanhHuyThong_MusicPlayer\Database\music_player.db`

**Mới trong v1.1**: Database giờ được lưu ở vị trí cố định để dễ backup và quản lý.

Bạn có thể mở thư mục database trực tiếp từ **Settings → Database Location → 📁 Open Folder**

---

## 🎨 Tính Năng Giao Diện

### Chủ Đề Gradient Rực Rỡ 🌈
- **Gradient Tím** - Tím đậm (#240046) đến tím sáng (#9D4EDD)
- **Màu Sắc Đa Dạng**:
  - 💜 Tím (#9D4EDD) - Chính
  - 💗 Hồng (#FF006E) - Phụ
  - 💙 Xanh Điện (#3A86FF)
  - 🧡 Cam (#FF6B35)
  - 💚 Xanh Neon (#06FFA5)
- **Gradient mượt mà** trên sidebar và thanh player
- **Hiệu ứng phát sáng** khi hover và active
- **Viền rực rỡ** với màu accent
- **Glass morphism** cho giao diện hiện đại

### Component Tương Tác
- **Sidebar Gradient** - Gradient tím với menu item đầy màu sắc
- **Button Đa Màu** - Mỗi button có gradient riêng (hồng-cam, xanh-lục)
- **Search Bar Phát Sáng** - Viền tím phát sáng hồng khi focus
- **Player Bar Gradient** - Gradient ngang ở đáy
- **Section Headers** - Mỗi phần có màu accent riêng

---

## 🧪 Testing

Để test ứng dụng:

1. **Import file MP3** từ thư viện nhạc của bạn
2. **Phát nhạc** và kiểm tra metadata hiển thị đúng
3. **Test chế độ phát**: Sequential, Shuffle, Repeat One, Repeat All
4. **Test undo/redo**: Import nhạc, sau đó Ctrl+Z để xóa, Ctrl+Y để thêm lại
5. **Test xóa bài**: Click 🗑️, xác nhận xóa, kiểm tra file MP3 vẫn còn
6. **Test search**: Gõ vào ô tìm kiếm và kiểm tra lọc real-time
7. **Test phím tắt**: Space, Ctrl+→, Ctrl+←, Ctrl+Z, Ctrl+Y

---

## 🐛 Hạn Chế Hiện Tại & Các Sửa Đổi Gần Đây

### ✅ Đã Sửa & Thêm Mới

#### v1.1.1 (Mới Nhất)
1. **Seek Đã Fix** - ✅ ĐÃ SỬA: Kéo thanh tiến độ giờ hoạt động đúng, không restart từ đầu
2. **Điều Chỉnh Volume** - ✅ CẢI THIỆN: Thêm volume control qua Java Sound API (system-level)
3. **Duration Chính Xác** - ✅ CẢI THIỆN: Dùng JLayer đếm frames để tính duration chính xác

#### v1.1.0
1. **Xóa Bài Hát** - ✨ MỚI: Click icon 🗑️ để xóa bài khỏi thư viện
2. **Database Vị Trí Cố Định** - ✨ MỚI: Database giờ ở `D:\Downloads\2212469_NguyenThanhHuyThong_MusicPlayer\Database`
3. **Mở Thư Mục Database** - ✨ MỚI: Nút trong Settings để mở thư mục database
4. **Undo/Redo Import** - ✨ MỚI: Ctrl+Z để xóa file vừa import, Ctrl+Y để thêm lại

#### v1.0.1
1. **Nút Pause** - ✅ ĐÃ SỬA: Pause giờ dừng nhạc đúng cách
2. **File Lớn** - ✅ CẢI THIỆN: Hỗ trợ tốt hơn cho file đến 100MB
3. **Resume Phát Nhạc** - ✅ ĐÃ SỬA: Resume giờ tiếp tục từ vị trí đã pause
4. **Xử Lý Lỗi** - ✅ CẢI THIỆN: Thông báo lỗi rõ ràng hơn

### ⚠️ Hạn Chế Hiện Tại
1. **Điều chỉnh volume**: Volume control hoạt động qua system-level API. Có thể không hoạt động trên mọi hệ thống.
2. **Độ chính xác seek**: Seek chỉ chính xác ±1-2 giây do MP3 dùng frame-based navigation.
3. **Chỉ MP3**: Chỉ hỗ trợ format MP3. Chưa hỗ trợ FLAC, WAV.
4. **File rất lớn**: File >100MB có thể chậm. Khuyến nghị: <100MB (≈1.5 giờ ở 128kbps).
5. **MP3 bị lỗi**: File có header không hợp lệ có thể import nhưng không phát được. Re-encode bằng VLC để fix.

### 📝 Khuyến Nghị Kích Thước File
- **< 20 MB**: ✅ Hiệu suất xuất sắc
- **20-50 MB**: ✅ Tốt (có cảnh báo trong log)
- **50-100 MB**: ⚠️ OK nhưng có thể chậm
- **> 100 MB**: ❌ Không khuyến nghị (có thể OutOfMemory)

**Mẹo**: Nếu file không phát được, kiểm tra kích thước và thử convert sang bitrate thấp hơn (128kbps khuyến nghị).

---

## 🤝 Đóng Góp

Mọi đóng góp đều được chào đón! Vui lòng làm theo hướng dẫn:

1. Fork repository
2. Tạo feature branch: `git checkout -b feature/tinh-nang-moi`
3. Commit thay đổi: `git commit -am 'Thêm tính năng mới'`
4. Push lên branch: `git push origin feature/tinh-nang-moi`
5. Mở Pull Request

---

## 📄 License

Dự án này được cấp phép theo MIT License.

---

## 👥 Tác Giả

- **Mini Music Player Team**
- Xây dựng để minh họa design patterns và phát triển Java Swing hiện đại

---

## 🙏 Cảm Ơn

- **FlatLaf** cho giao diện hiện đại
- **JLayer** cho phát nhạc MP3
- **JAudioTagger** cho trích xuất metadata
- **SQLite** cho database nhẹ
- **Spotify** cho cảm hứng UI/UX

---

## 📞 Hỗ Trợ

Nếu có vấn đề hoặc câu hỏi, vui lòng mở issue trên GitHub.

**Tận hưởng âm nhạc! 🎶**

