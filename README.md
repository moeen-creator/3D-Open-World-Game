# 3D Open World — UI Foundation

Native Android Java UI foundation for the confirmed five-state game flow:
1. Loading (0–100%, approximately 15 seconds)
2. Welcome / Let's Go
3. Home (Start and Settings)
4. Settings
5. Gameplay HUD preview (opened from Start)

## Platform
- Minimum Android: 11 (API 30)
- Compile / target SDK: 36
- Java 17
- Edge-to-edge window layout with transparent system bars and inset handling.

## Scope
This is the UI foundation only. The gameplay HUD is a visual placeholder. Real 3D world rendering,
map/buildings, player movement, running, combat, vehicles, and other gameplay functions are not
implemented yet and can be added in later stages.

## Build
Open this folder in Android Studio with Android SDK 36 installed, or run:
`gradle assembleDebug`

GitHub Actions workflow is included for the `game-development` branch and pull requests to `main`.
