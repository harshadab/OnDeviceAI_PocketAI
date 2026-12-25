# PocketAI

PocketAI is an Android chat application that runs a small language model
locally on the device. It is built with Kotlin and Jetpack Compose, and
uses LiteRT-LM for on-device inference.

The goal of the project is to provide a private, offline-capable AI chat
experience without sending prompts to a remote inference service.

> **Project status:** The app has successfully downloaded and verified
> the model, initialized LiteRT-LM, generated real responses on a
> physical Android device, streamed response text into the Compose UI,
> and persisted chat messages with Room.

## Table of contents

-   [Features](#features)
-   [Technology stack](#technology-stack)
-   [Architecture](#architecture)
-   [How the app works](#how-the-app-works)
-   [Model details](#model-details)
-   [Development setup](#development-setup)
-   [Implementation history](#implementation-history)
-   [Current limitations and notes](#current-limitations-and-notes)
-   [Possible next improvements](#possible-next-improvements)

## Features

-   Chat interface built with Jetpack Compose.
-   Local chat history persisted using Room.
-   On-device text generation using LiteRT-LM.
-   Model download from Hugging Face with progress reporting.
-   SHA-256 checksum verification after download.
-   Streaming model output displayed in the chat UI.
-   Automatic scrolling toward the latest chat content.
-   Dependency injection with Hilt.

## Technology stack

  Area                      Technology
  ------------------------- -----------------------------------------
  Language                  Kotlin
  UI                        Jetpack Compose, Material 3
  Architecture              MVVM with Clean Architecture principles
  Dependency injection      Hilt
  Annotation processing     KSP
  Local database            Room
  Asynchronous work         Kotlin Coroutines and Flow
  On-device inference       LiteRT-LM
  Model                     Qwen3 0.6B, INT4
  Minimum Android version   API 26 (Android 8.0)
  Package                   `com.pocketai.app`
  Build structure           Single Gradle app module

## Architecture

The project separates UI, domain logic, and data/inference
implementation.

``` text
com.pocketai.app
├── data
│   ├── ai
│   │   └── LiteRTModelManager.kt
│   └── ...
├── domain
│   ├── model
│   │   └── ChatMessage.kt
│   ├── repository
│   │   ├── AIRepository.kt
│   │   └── ChatRepository.kt
│   └── ...
├── presentation
│   └── chat
│       ├── components
│       │   └── AssistantMessageBubble.kt
│       └── ...
└── ui
    └── theme
```

This is a representative view of the important packages and files
discussed during implementation, not a complete inventory of every
source file.

### Main responsibilities

-   **Presentation:** Compose screens and reusable chat components
    render the conversation and collect state from the ViewModel.
-   **ViewModel:** `HomeViewModel` exposes UI state, model download
    state, and the current streaming response.
-   **Domain:** Use cases coordinate sending messages; repository
    interfaces define contracts independent of the underlying storage or
    inference engine.
-   **Data:** Repository implementations connect domain contracts to
    Room and LiteRT-LM.
-   **AI runtime:** `LiteRTModelManager` owns the LiteRT-LM
    engine/conversation lifecycle and streams generated messages.

### Important domain models and interfaces

`ChatMessage` represents a stored chat message:

``` kotlin
data class ChatMessage(
    val id: String,
    val content: String,
    val role: MessageRole,
    val timestamp: Long
)

enum class MessageRole {
    USER,
    ASSISTANT
}
```

The chat repository exposes message observation and persistence:

``` kotlin
interface ChatRepository {
    fun getMessages(): Flow<List<ChatMessage>>
    suspend fun sendMessage(
        content: String,
        role: MessageRole
    ): ChatMessage
}
```

The AI repository exposes generated text as a Flow:

``` kotlin
interface AIRepository {
    fun generateResponse(prompt: String): Flow<String>
}
```

Using `Flow<String>` allows the UI to receive generated text
incrementally rather than waiting for the entire answer.

## How the app works

### 1. First launch and model availability

1.  `HomeScreen` asks `HomeViewModel` to check whether the model is
    available.
2.  If the model is not present, the app displays the model download
    screen.
3.  The downloader retrieves the model file from the pinned Hugging Face
    revision.
4.  The downloaded file is checked using its expected SHA-256 checksum.
5.  Once the model is available, the chat interface can be shown.

The downloaded model is stored locally so it does not need to be
downloaded again on every app launch.

### 2. Sending a message

The message flow is:

1.  The user enters text and presses **Send**.
2.  `HomeViewModel.sendMessage()` starts a coroutine.
3.  `SendChatMessageUseCase` validates the input and saves the user
    message through `ChatRepository`.
4.  The use case collects the Flow returned by
    `AIRepository.generateResponse()`.
5.  Each emitted text chunk is passed to the ViewModel callback.
6.  The ViewModel appends each chunk to its `streamingResponse` state.
7.  Compose observes that state and redraws the streaming assistant
    message.
8.  When generation completes, the complete assistant response is saved
    to the chat repository.

### 3. On-device inference and streaming

`AIRepositoryImpl` delegates generation to `LiteRTModelManager`.

The manager initializes the LiteRT-LM engine and conversation, then uses
the asynchronous conversation API (`sendMessageAsync`) to receive a Flow
of model messages. The generated text is extracted from each message's
`contents` and emitted to the repository collector.

The implementation uses a mutex around access to the active conversation
to avoid concurrent generation operations using the same conversation
instance.

The runtime dependency used during implementation was:

``` kotlin
implementation("com.google.ai.edge.litertlm:litertlm-android:0.19.0")
```

The exact dependency declaration should be checked against the current
Gradle version catalog or app module build file.

## Model details

PocketAI currently uses **Qwen3 0.6B INT4** in LiteRT-LM format.

-   Hugging Face repository: `litert-community/Qwen3-0.6B`
-   Pinned revision: `e6bb3e4a1eb3f663153f0c1c12b735d64be657a7`
-   File: `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm`
-   Approximate download size: 345 MB
-   SHA-256:

``` text
03e7da1eb1108b50dffaa9bb52cc7bcbad2eb0c66ca990267f480c1e545d2856
```

Model URL:

``` text
https://huggingface.co/litert-community/Qwen3-0.6B/resolve/e6bb3e4a1eb3f663153f0c1c12b735d64be657a7/Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm
```

The revision is pinned so that the model download points to a specific
repository version rather than a moving branch.

## Development setup

### Requirements

-   Android Studio with a compatible Android Gradle Plugin/Kotlin setup.
-   JDK version required by the project's Gradle configuration.
-   Android SDK with API 26 available as the minimum supported platform.
-   A physical Android device or emulator for testing.
-   Internet access for the initial model download.

### Open and build

1.  Clone or download this repository.
2.  Open the project root in Android Studio.
3.  Allow Gradle sync to complete.
4.  Confirm that the app module includes the required Compose, Hilt/KSP,
    Room, Coroutines, and LiteRT-LM dependencies.
5.  Build and run the app on an Android device.
6.  On first launch, allow the model download to finish and pass
    checksum verification.
7.  Open the chat and send a short test prompt.

No API key or remote inference endpoint is required for the local model
generation path described here.

> This README does not prescribe exact Gradle or Android Studio version
> numbers because those project configuration values were not recorded
> in the implementation notes. Use the versions declared in the
> repository.

## Implementation history

The following summarizes the main development milestones completed so
far.

1.  **Created the Android project**
    -   Started with an Android Studio Empty Activity project.
    -   Used Kotlin and Jetpack Compose.
    -   Set the application package to `com.pocketai.app`.
    -   Set the minimum SDK to API 26.
    -   Kept the project in a single app Gradle module.
2.  **Established the architecture**
    -   Organized code around presentation, domain, and data
        responsibilities.
    -   Adopted MVVM and Clean Architecture principles.
    -   Configured Hilt for dependency injection.
    -   Configured KSP for annotation processing.
    -   Verified that the Hilt setup builds successfully.
3.  **Implemented chat persistence**
    -   Added the chat message domain model and message roles.
    -   Added the chat repository abstraction.
    -   Implemented Room-backed message persistence.
    -   Verified that chat messages remain available after restarting
        the app.
4.  **Built the chat UI**
    -   Created the PocketAI chat screen using Compose.
    -   Added user and assistant message bubbles.
    -   Applied the dark purple/blue visual theme.
    -   Connected the screen to ViewModel UI state.
5.  **Added model downloading**
    -   Added a model download flow with progress reporting.
    -   Used a pinned Hugging Face model revision.
    -   Added SHA-256 checksum verification.
    -   Verified that the downloaded model remains on the device after
        an app restart.
6.  **Integrated LiteRT-LM**
    -   Added the LiteRT-LM Android runtime (`0.19.0`).
    -   Created `LiteRTModelManager` to own engine and conversation
        setup.
    -   Configured CPU inference.
    -   Added a conversation system instruction for PocketAI.
    -   Successfully initialized the model and received a real
        model-generated response on the physical device.
7.  **Added streaming generation**
    -   Defined `AIRepository.generateResponse()` as a Flow of text.
    -   Implemented streaming using LiteRT-LM's `sendMessageAsync()`
        API.
    -   Collected text chunks in the AI repository and use case.
    -   Updated `HomeViewModel` to append chunks to a `StateFlow`.
    -   Updated Compose to observe and display the streaming response.
    -   Added logging to verify that model output reached the
        repository, ViewModel, and UI.
8.  **Saved completed assistant responses**
    -   Updated `SendChatMessageUseCase` to accumulate streamed chunks.
    -   Persisted the completed assistant response through
        `ChatRepository` after generation finishes.
9.  **Improved chat scrolling**
    -   Added a `LazyListState` to the chat list.
    -   Connected the state to `LazyColumn`.
    -   Added an effect to scroll toward the newest message as the
        conversation or streaming response changes.
10. **Investigated layout spacing**
    -   Checked the assistant bubble's internal layout and the chat list
        spacing.
    -   Adjusted list spacing during debugging.
    -   Confirmed that the chat UI is now displaying correctly.

## Current limitations and notes

-   **First response can be slow:** On the test Galaxy A32 4G (4 GB RAM,
    MediaTek Helio G80), model startup and first-token generation took
    tens of seconds in observed tests. This is device- and
    runtime-dependent.
-   **Small local model:** Qwen3 0.6B is compact enough for the target
    on-device experiment, but its response quality and reasoning
    capability are limited compared with larger models.
-   **CPU backend:** The current manager is configured for CPU
    inference. Performance may vary across devices.
-   **Streaming chunks:** Some emitted runtime messages can contain
    empty text. The UI should ignore or harmlessly handle empty chunks.
-   **Error presentation:** During implementation, generation errors
    were stored in a ViewModel error state. Ensure the UI presents those
    errors clearly before shipping.
-   **Lifecycle and resource management:** Review engine/conversation
    cleanup and initialization behavior when changing navigation, app
    lifecycle, or repeated generation flows.

## Possible next improvements

-   Keep the model engine initialized between messages when appropriate,
    and verify that repeated calls do not unnecessarily reload it.
-   Add a visible loading/thinking indicator while waiting for the first
    generated token.
-   Add cancellation for an in-progress response.
-   Improve error messages and retry behavior for failed downloads or
    inference.
-   Add tests for use cases, repositories, and ViewModel state
    transitions.
-   Measure startup time, time to first token, generation speed, and
    memory use on several devices.
-   Review model/runtime lifecycle and release native resources at the
    correct time.
-   Add conversation management, such as creating, renaming, and
    deleting chats.

## Contributing

Contributions are welcome. Before changing the inference pipeline,
verify the LiteRT-LM API against the exact runtime version used by the
project. Some APIs available in newer documentation may not exist in
version `0.19.0`.

When debugging generation, useful checkpoints are:

1.  Does `LiteRTModelManager` receive non-empty model output?
2.  Does `AIRepositoryImpl` emit the text?
3.  Does `SendChatMessageUseCase` receive each chunk?
4.  Does `HomeViewModel.streamingResponse` update?
5.  Does the Compose screen collect and render the updated state?

This makes it easier to isolate whether a problem is in inference, Flow
collection, ViewModel state, persistence, or UI rendering.
