# Countdown Widget - Android App

## Project Structure
```
CountdownWidget/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/countdown/widget/
│   │       │   ├── MainActivity.kt
│   │       │   ├── CountdownWidget.kt
│   │       │   ├── CountdownWidgetService.kt
│   │       │   ├── data/
│   │       │   │   ├── Event.kt
│   │       │   │   ├── EventDao.kt
│   │       │   │   └── EventDatabase.kt
│   │       │   └── ui/
│   │       │       └── AddEventActivity.kt
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml
│   │       │   │   ├── activity_add_event.xml
│   │       │   │   ├── widget_countdown.xml
│   │       │   │   └── item_event.xml
│   │       │   ├── xml/
│   │       │   │   └── countdown_widget_info.xml
│   │       │   └── values/
│   │       │       ├── colors.xml
│   │       │       ├── strings.xml
│   │       │       └── themes.xml
│   │       └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Setup Instructions
1. Open Android Studio
2. File → New → Project from existing sources (or just create new Empty Activity project)
3. Replace/create each file as listed above
4. Connect your Pixel 7a via USB, enable Developer Options + USB Debugging
5. Click Run (green play button)
"# countdown-widget" 
