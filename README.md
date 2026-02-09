# MP3 Player (JavaFX Desktop Application)

## Overview
This project is a **desktop-based MP3 player** implemented in **Java with a JavaFX user interface**.
The application allows users to manage and play audio files, organize them in playlists,
and sort tracks by different criteria.

The focus of the project is on **object-oriented design**, **audio handling**, and
**clean separation between playback logic, data models, and UI interaction**.

---

## Features
- Play audio files (MP3 / WAV)
- Playlist management
- Sorting tracks by:
  - Title
  - Author
  - Album
  - Duration
- JavaFX-based graphical user interface
- Exception handling for unsupported or non-playable files

---

## Project Structure
The application is structured into multiple logical components:

### Core Audio Model
- `AudioFile.java` – Base abstraction for audio files
- `SampledFile.java` – Audio files with sample-based playback
- `TaggedFile.java` – Audio files with metadata (artist, album, title)
- `Mp3File.java` / `WavFile.java` – Format-specific implementations

### Factory & Player Logic
- `AudioFileFactory.java` – Creates audio file instances based on file type
- `Player.java` – Controls playback logic
- `NotPlayableException.java` – Handles invalid or unsupported audio files

### Playlist Management
- `PlayList.java` – Manages collections of audio files
- `ControllablePlayListIterator.java` – Iteration and navigation within playlists

### Sorting & Comparison
- `SortCriterion.java` – Defines available sorting strategies
- `TitleComparator.java`
- `AuthorComparator.java`
- `AlbumComparator.java`
- `DurationComparator.java`

### User Interface
- `Song.java` – Represents a track in the UI
- `SongTable.java` – JavaFX table view for displaying songs

---

## Technical Focus
- JavaFX UI development
- Object-oriented design principles
- Factory pattern
- Comparator pattern for flexible sorting
- Exception handling
- Separation of UI, logic, and data models

---

## What I Learned
- Designing a modular desktop application in Java
- Handling audio playback and metadata
- Implementing extensible sorting mechanisms
- Connecting JavaFX UI components with backend logic
- Writing maintainable and readable object-oriented code

---

## Limitations
- No streaming support
- Local audio files only
- No persistence of playlists between sessions

---

## How to Run
1. Open the project in a Java-compatible IDE
2. Ensure JavaFX is properly configured
3. Run the main application class
4. Load audio files and start playback

---

## Why This Project Matters
This project demonstrates practical **Java desktop development** skills,
solid **OOP design**, and the ability to build a **non-trivial application**
with clear structure and extensibility.
