# TaskReminder iOS

## Setup Instructions

### 1. Open in Xcode
- Open Xcode 15+
- File → New → Project
- Choose "iOS App" template
- Product Name: TaskReminder
- Interface: SwiftUI
- Storage: SwiftData
- Language: Swift

### 2. Add Widget Extension
- File → New → Target
- Choose "Widget Extension"
- Product Name: TaskReminderWidget
- Include Configuration Intent: No
- Click Finish

### 3. Add Files
Copy the following files to your Xcode project:

**Main App Target:**
- Task.swift
- TaskRepository.swift
- CompleteTaskIntent.swift
- TaskReminderApp.swift
- ContentView.swift
- Info.plist

**Widget Target:**
- TaskWidget.swift
- TaskReminderWidgetBundle.swift

**Shared (both targets):**
- Task.swift
- CompleteTaskIntent.swift

### 4. Configure Targets

**Main App:**
- Add SwiftData framework
- Add URL scheme in Info.plist: `taskreminder://`
- Minimum iOS: 17.0

**Widget Extension:**
- Add SwiftData framework
- Add AppIntents framework
- Supported Families: Large, Extra Large
- Minimum iOS: 17.0

### 5. Build & Run
- Select iPhone or iPad simulator
- Build and run (Cmd+R)
- Add widget to home screen

## Features

✅ Large widget (iPhone) and XL widget (iPad)
✅ Interactive checkbox using AppIntents
✅ Native frosted glass (.thinMaterial)
✅ Deep linking (taskreminder://add)
✅ Recurring tasks (Daily/Weekly)
✅ SwiftData persistence
✅ Real-time widget updates

## Widget Interaction

- **Tap checkbox**: Complete task (creates next recurring instance)
- **Tap + button**: Opens app to Add Task sheet
- **Tap widget**: Opens main app

## Deep Link Format

```
taskreminder://add  → Opens Add Task sheet
```
