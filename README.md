# Mario Coin Catcher

A small native Android 2D coin-catching game.

## Gameplay
- Touch the left or right half of the screen to move Mario in that direction.
- Catch falling coins to earn one point each.
- Every 10 coins advances the level and increases coin speed.
- Tap **EXIT** to leave the game.

## Build
This project uses Android Gradle Plugin 8.7.3 and Java 17.

```bash
gradle assembleDebug
gradle assembleRelease
```

The GitHub Actions workflow builds a signed release APK, uploads a workflow artifact retained for **7 days**, and attaches the APK to a GitHub Release when a version tag such as `v1.0.0` is pushed.

## Version
- Version name: 1.0.0
- Version code: 1
