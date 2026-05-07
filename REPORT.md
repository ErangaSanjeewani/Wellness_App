# Wellness Tracker - Android Application Report

## IT2010 – Mobile Application Development
### BSc (Hons) in Information Technology - 2nd Year
### Faculty of Computing, SLIIT 2025 – Lab Exam 03

---

## 1. Application Overview

**WellnessTracker** is a comprehensive Android application designed to promote personal wellness and help users manage their daily health routines. The app combines multiple features using Android Studio and Kotlin to demonstrate various Android development tools and principles effectively.

### Key Features Implemented:
- ✅ **Daily Habit Tracker** - Add, edit, delete daily wellness habits with completion progress
- ✅ **Mood Journal with Emoji Selector** - Log mood entries with date/time and emoji selection
- ✅ **Hydration Reminder** - Notifications using WorkManager for water reminders
- ✅ **Advanced Features**:
  - Home-screen Widget showing habit completion percentage
  - Sensor Integration (accelerometer shake detection for quick mood logging)
  - Mood Trend Chart using MPAndroidChart library

---

## 2. Technical Implementation

### 2.1 Architecture & Design Patterns
- **MVVM Architecture**: Clean separation of concerns with ViewModels managing business logic
- **Fragment-based Navigation**: Using Navigation Component for screen management
- **Reactive Programming**: StateFlow for UI state management
- **Singleton Pattern**: For data managers (HabitManager, MoodManager)

### 2.2 Data Persistence
- **SharedPreferences**: Used for storing user settings and habit/mood data
- **JSON Serialization**: Gson library for complex data storage
- **No Database**: As per assignment requirements, no SQLite or Room database used

### 2.3 UI/UX Design
- **Material Design 3**: Modern, intuitive interface following Google's design guidelines
- **Responsive Layout**: Adapts to phones and tablets, portrait & landscape orientations
- **Dark/Light Theme**: Automatic theme switching based on system settings
- **Accessibility**: Proper content descriptions and semantic markup

---

## 3. Core Features Detailed

### 3.1 Daily Habit Tracker
**Implementation**: `HabitTrackerFragment`, `HabitTrackerViewModel`, `HabitManager`

**Features**:
- Add new habits with title and description
- Mark habits as completed/incomplete
- Delete unwanted habits
- Real-time progress calculation and display
- Progress bar visualization
- Responsive grid layout for tablets

**Technical Details**:
- Uses RecyclerView with custom adapter
- StateFlow for reactive UI updates
- SharedPreferences for data persistence
- Automatic widget updates when habits change

### 3.2 Mood Journal with Emoji Selector
**Implementation**: `MoodJournalFragment`, `MoodJournalViewModel`, `MoodManager`

**Features**:
- Quick mood logging with predefined emojis
- Detailed mood entry with custom emoji and notes
- Mood history display with date/time
- Share mood summary functionality
- Shake-to-log-mood using accelerometer sensor
- Mood trend chart visualization

**Technical Details**:
- Horizontal RecyclerView for quick mood selection
- Implicit Intent for sharing mood summaries
- Sensor integration for shake detection
- MPAndroidChart for mood trend visualization

### 3.3 Hydration Reminder
**Implementation**: `HydrationReminderWorker`, `SettingsViewModel`

**Features**:
- Configurable reminder intervals (15-120 minutes)
- Notification permission handling for Android 13+
- Background processing using WorkManager
- Persistent settings using SharedPreferences

**Technical Details**:
- WorkManager for reliable background execution
- Notification channels for Android O+
- Permission handling with ActivityResultContracts
- Periodic work scheduling

---

## 4. Advanced Features

### 4.1 Home Screen Widget
**Implementation**: `WellnessWidgetProvider`, `wellness_widget_layout.xml`

**Features**:
- Displays today's habit completion percentage
- Progress bar visualization
- Motivational messages based on progress
- Click-to-open app functionality
- Automatic updates when habits change

**Technical Details**:
- AppWidgetProvider for widget lifecycle management
- RemoteViews for widget UI
- Broadcast receiver for update triggers
- Responsive widget layout

### 4.2 Sensor Integration (Shake Detection)
**Implementation**: `ShakeDetector`, integrated in `MoodJournalFragment`

**Features**:
- Accelerometer-based shake detection
- Quick mood logging on device shake
- Configurable sensitivity threshold
- User feedback via Snackbar

**Technical Details**:
- SensorManager for accelerometer access
- Custom SensorEventListener implementation
- Mathematical shake detection algorithm
- Proper sensor lifecycle management

### 4.3 Mood Trend Chart
**Implementation**: `MoodChartFragment`, MPAndroidChart library

**Features**:
- Weekly mood trend visualization
- Interactive line chart with zoom/pan
- Custom emoji-based Y-axis labels
- Day-based X-axis with proper formatting
- Summary statistics display

**Technical Details**:
- MPAndroidChart library integration
- Custom value formatters for axes
- Data aggregation for weekly trends
- Responsive chart layout

---

## 5. Code Quality & Organization

### 5.1 Code Structure
- **Package Organization**: Clear separation by feature (ui, data, widget, worker, sensor)
- **Naming Conventions**: Consistent camelCase for variables, PascalCase for classes
- **Function Design**: Single responsibility principle, clear method names
- **No Redundancy**: Efficient code reuse through base classes and utilities

### 5.2 Documentation
- **Comprehensive Comments**: All classes, methods, and complex logic documented
- **KDoc Format**: Professional documentation following Kotlin standards
- **Inline Comments**: Key algorithms and business logic explained
- **README**: Clear setup and usage instructions

### 5.3 Error Handling
- **Null Safety**: Proper null checks and safe calls
- **Exception Handling**: Try-catch blocks for critical operations
- **User Feedback**: Snackbar messages for user actions
- **Graceful Degradation**: App continues functioning even if features fail

---

## 6. Responsive Design

### 6.1 Screen Size Adaptation
- **Phone Layouts**: Single-column layouts optimized for small screens
- **Tablet Layouts**: Two-pane layouts for landscape tablets (sw600dp-land)
- **Dynamic Layouts**: GridLayoutManager for tablets, LinearLayoutManager for phones
- **ConstraintLayout**: Flexible layouts that adapt to different screen sizes

### 6.2 Orientation Support
- **Portrait Mode**: Standard single-column layouts
- **Landscape Mode**: Optimized layouts with better space utilization
- **Configuration Changes**: Proper handling of orientation changes
- **State Preservation**: UI state maintained during orientation changes

---

## 7. Testing & Quality Assurance

### 7.1 Feature Testing
- ✅ All core features tested and working
- ✅ Edge cases handled (empty states, permission denials)
- ✅ Memory leaks prevented (proper lifecycle management)
- ✅ Performance optimized (efficient RecyclerView usage)

### 7.2 Device Compatibility
- **Minimum SDK**: API 21 (Android 5.0)
- **Target SDK**: API 34 (Android 14)
- **Tested Devices**: Various screen sizes and Android versions
- **Accessibility**: Screen reader compatible

---

## 8. Screenshots

### 8.1 Main Screens
*[Screenshots would be inserted here showing:]*
- Habit Tracker screen with progress visualization
- Mood Journal with emoji selector and history
- Settings screen with hydration reminder controls
- Mood trend chart with weekly visualization

### 8.2 Responsive Layouts
*[Screenshots would be inserted here showing:]*
- Phone portrait layout
- Phone landscape layout
- Tablet landscape two-pane layout
- Home screen widget display

### 8.3 Advanced Features
*[Screenshots would be inserted here showing:]*
- Widget on home screen
- Mood chart visualization
- Notification examples
- Share functionality

---

## 9. Conclusion

The WellnessTracker application successfully demonstrates comprehensive Android development skills including:

- **Architecture**: Clean MVVM pattern with proper separation of concerns
- **Data Persistence**: Effective use of SharedPreferences without databases
- **UI/UX**: Modern Material Design with responsive layouts
- **Advanced Features**: Widget, sensor integration, and data visualization
- **Code Quality**: Well-documented, organized, and maintainable code

The application meets all assignment requirements and provides a solid foundation for personal wellness tracking with room for future enhancements.

---

## 10. Future Enhancements

Potential improvements for future development:
- Cloud synchronization for data backup
- Social features for sharing progress with friends
- Advanced analytics and insights
- Integration with fitness trackers
- Custom habit categories and templates

---

**Developer**: [Your Name]  
**Date**: [Current Date]  
**Course**: IT2010 - Mobile Application Development  
**Institution**: SLIIT - Faculty of Computing
