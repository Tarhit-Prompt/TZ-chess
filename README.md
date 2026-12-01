# TZ Chess

Minimalist Android chess application built in Kotlin with Jetpack Compose and high-refresh-rate (up to 120 FPS) frame-paced animation.

## Features

- Complete FIDE-compliant chess rules: legal move validation, castling (kingside and queenside), en passant, pawn promotion, check, checkmate, stalemate, insufficient material, and move history (SAN).
- Built-in AI opponent with adjustable depth levels (Casual, Club, Master) using alpha-beta pruning with piece-square evaluation.
- Minimalist visual design system with crisp vector geometry, zero emojis, light and dark minimalist themes, and trophy milestones.
- High-refresh-rate (120 FPS) rendering via Compose `withFrameNanos` spring/lerp interpolation, hardware-accelerated `graphicsLayer` transforms, and Android 11+ high-refresh display mode request.

## Building the APK

1. Open the `tz-chess-android` folder in Android Studio (Ladybug or newer recommended) with Android SDK 35 installed.
2. Sync Gradle and run **Build > Build Bundle(s) / APK(s) > Build APK(s)**, or run via terminal:
   ```bash
   ./gradlew assembleDebug
   ```
3. The generated APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.
