# JARVIS-PC System Architecture & Implementation Plan

## 1. Overview

**JARVIS-PC** is a modular, AI-powered desktop assistant for Windows. It operates as a background service with an optional high-fidelity UI. The system employs a "Hybrid Intelligence" approach: high-speed deterministic logic for system control, and probabilistic AI (LLM/NLP) for natural language understanding and ambiguity resolution.

## 2. Technology Stack Recommendation

We recommend **Python** as the core language due to its dominance in AI/ML and strong Windows automation libraries.

| Component                | Technology                | Rationale                                                                                                              |
| ------------------------ | ------------------------- | ---------------------------------------------------------------------------------------------------------------------- |
| **Core Language**        | **Python 3.10+**          | Extensive AI library support, rapid development.                                                                       |
| **GUI Framework**        | **PyQt6 / PySide6**       | Native Windows feel, supports transparency/overlays for "Iron Man" look, system tray integration.                      |
| **Wake Word**            | **openWakeWord**          | Free, runs locally on CPU, high accuracy, low latency.                                                                 |
| **Speech-to-Text (STT)** | **Faster-Whisper**        | Highly accurate local transcription (State-of-the-Art). GPU accelerated if available.                                  |
| **Intelligence (NLP)**   | **Hybrid: Regex + LLM**   | Regex/Keyword for sub-second commands. Local LLM (via Ollama/LlamaCPP) or Cloud API (Gemini/OpenAI) for complex logic. |
| **Text-to-Speech (TTS)** | **Edge-TTS / Pyttsx3**    | `Edge-TTS` for high-quality natural voices (online). `pyttsx3` for offline backup.                                     |
| **System Control**       | **pywinauto, psutil, os** | Direct Windows API interaction for opening apps/files.                                                                 |
| **Database**             | **SQLite / JSON**         | Simple storage for user preferences, command history, and custom macros.                                               |

## 3. Modular Architecture

The system follows a **Service-Oriented Architecture (SOA)** within a single application process.

### Core Modules:

1.  **`Brain` (Orchestrator)**
    - Central event loop.
    - Receives input from `Ear`.
    - Decides which sub-module handles the request (Command vs Conversation).
    - Sends output to `Mouth` and `UI`.

2.  **`Ear` (Listening Engine)**
    - **Wake Word Thread**: Continuously monitors audio stream for "Hello Jarvis". Ring buffer audio processing.
    - **STT Engine**: Activates only after wake word. Records audio -> Transcribes to text.

3.  **`Mouth` (Speaking Engine)**
    - Queue-based text-to-speech.
    - Handles interruptions (Stop speaking if wake word detected again).

4.  **`SkillManager` (Capabilities)**
    - **`AppControl`**: Launch/Close apps.
    - **`FileSearch`**: Indexed search (windows index or `Everything` SDK).
    - **`SystemOp`**: Volume, Scroll, Shutdown.
    - **`WebOp`**: Google search, open URLs.

5.  **`Insight` (NLP & Context)**
    - classifies intent (`intent_classifier`).
    - Extracts slots (Context: "Open _sushil.jpg_").
    - Uses LLM for disambiguation if parameters are missing.

6.  **`Interface` (GUI)**
    - System Tray Icon.
    - Floating "Orb" or "Bar" for visual feedback (listening/processing/answering).

## 4. Folder Structure

```text
jarvis-pc/
├── main.py                 # Entry point
├── config.yaml             # User settings (Wake word sensitivity, paths)
├── requirements.txt        # Dependencies
├── assets/                 # Icons, sound effects
│   ├── sounds/
│   └── icons/
├── core/                   # Kernel logic
│   ├── __init__.py
│   ├── system.py           # Brain class (The Coordinator)
│   ├── listener.py         # Wake Word + STT
│   ├── speaker.py          # TTS engine
│   └── processor.py        # NLP / Intent Router
├── skills/                 # Capability modules
│   ├── __init__.py
│   ├── applications.py     # App opening/closing logic
│   ├── files.py            # File search logic
│   └── web.py              # Browser interactions
└── ui/                     # Graphical Interface
    ├── __init__.py
    ├── overlay.py          # Floating widget
    └── tray.py             # System tray menu
```

## 5. Core Logic Workflow (Happy Path)

1.  **Idle State**: `Ear` analyzes audio frames. CPU usage < 1%.
2.  **Wake Detected**: `Ear` signals `Brain`.
3.  **Feedback**: `Brain` triggers `Mouth` ("Yes?") + `UI` (Pulse animation).
4.  **Command Listen Mode**: `Ear` records next 5 seconds (VAD-gated).
5.  **Transcription**: Audio -> Text ("Open Chrome").
6.  **Processing**: `Insight` checks regex matches.
    - _Match:_ `AppControl` -> `open("Chrome")`.
    - _No Match:_ Pass to LLM -> "What is the intent?".
7.  **Execution**: `Skill` performs action.
8.  **Confirmation**: `Mouth` says "Opening Google Chrome".
9.  **Return to Idle**.

## 6. Error Handling Strategy

- **Microphone Disconnect**: Auto-retry logic with UI notification ("Mic not found").
- **Ambiguity Loop**:
  - If `FileSearch` returns multiple `sushil.jpg`:
    - Assistant pauses execution.
    - Prompt: "I found multiple files. One in Downloads, one in Desktop. Which one?"
    - State machine waits for immediate user response.
- **Crash Recovery**: Watchdog script to restart `main.py` if it crashes silently.

## 7. Next Steps (Roadmap)

1.  **Phase 1 (Skeleton)**: Setup Folder structure, Hello World Wake Word, Basic TTS.
2.  **Phase 2 (Control)**: Implement App opening and Basic System commands.
3.  **Phase 3 (Intelligence)**: Integrate STT (Whisper) and Basic NLP.
4.  **Phase 4 (UI)**: Add the "Iron Man" style overlay.
