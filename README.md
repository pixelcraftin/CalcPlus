# Calc Plus

**Calc Plus** is a lightweight (< 5MB), responsive, open-source mobile calculator application built in Kotlin using Jetpack Compose. Its design is heavily inspired by the minimalist, industrial dot-matrix design language of **Nothing OS**.

The project is fully compliant with open-source licensing guidelines, incorporating Google's open-source **Doto font** (SIL OFL) and is licensed under the **GNU General Public License v3.0 (GPL-3.0)**, making it ready for safe publication on GitHub and the Google Play Store.

---

## Features

1. **Simple Mode:**
   - Standard math operators: `+`, `-`, `×`, `÷`, `%`.
   - Real-time expression rendering (sub-result preview as you type).
   - Dynamic auto-scaling typography to prevent expression clipping.
   - Interactive, smart brackets `()` engine.

2. **Scientific Mode:**
   - Expanded keyboard layout.
   - Trigonometric functions (`sin`, `cos`, `tan`) supporting live `DEG` / `RAD` angle mode switching.
   - Logarithms (`ln`, `log`), roots (`√`), powers (`^`, `x²`), factorials (`x!`), and constants (`π`, `e`).

3. **Unit Converter Mode:**
   - Multi-category offline conversion engine supporting 13 distinct categories:
     - *Angle, Area, Currency, Data, Energy, Length, Power, Pressure, Speed, Temperature, Time, Volume, Weight.*
   - Dual-card value displays with scrollable popup selection dialogs.
   - Soft numeric keyboard with unit swap button (`⇅`) for fast offline operations.

4. **More Mode (Utilities):**
   - **EMI Calculator:** Loan Principal, annual Interest, and Tenure (months) with interest breakdown card.
   - **Bill Splitter:** Bill amount, tip percentage, and party size with clean per-person splits.
   - **BMI Calculator:** Metric Height & Weight entries with a color-coded classification indicator bar.

5. **Appearance Customization:**
   - Theme Selection: *System default, Light mode, Dark (OLED black) mode.*
   - Keypad Button Shape: Toggle buttons between *Rounded Rectangle* tiles and *Circle* keys.
   - Font Style: Swap between *Dot Matrix (Doto Font)* and *System Font*.

6. **Legal & Transparency:**
   - In-app credits acknowledging design influences and open-source typography creators.
   - Complete legal licensing screens displaying full GPL v3.0 guidelines and third-party licenses.

---

## Project Structure

The project follows a clean, modular layer organization:

```text
/app/src/main/java/com/pixelcraftin.calcplus/app/
├── data/
│   ├── Converters.kt          # Unit conversion math formulas
│   ├── MathEngine.kt          # EMI, BMI, Split-bill helpers
│   └── UnitData.kt            # Unit definitions for 13 categories
├── ui/
│   ├── components/
│   │   ├── DisplayPanel.kt    # Scale-adaptive calculation view
│   │   ├── HeaderBar.kt       # Sub-screen header toolbars
│   │   ├── KeypadButton.kt    # spring anim + haptic keypad keys
│   │   └── SettingTile.kt     # Reusable settings list row items
│   ├── screens/
│   │   ├── CalculatorViewModel.kt # Shared math logic and states
│   │   ├── ConverterScreen.kt # Unit conversion UI panel
│   │   ├── CreditsScreen.kt   # Acknowledgments
│   │   ├── LicenseScreen.kt   # GPL v3.0 license terms display
│   │   ├── MainScreen.kt      # Scaffold, topbar, history logs
│   │   ├── OpenSourceLibrariesScreen.kt # Dependency disclosures
│   │   ├── ScientificScreen.kt # Advanced math operators keypad
│   │   ├── SimpleScreen.kt    # Standard calculator keypad
│   │   ├── SettingsScreen.kt  # Customization dialog controllers
│   │   └── UtilitiesScreen.kt # EMI, BMI, Split-bill panel
│   ├── theme/
│   │   ├── Color.kt           # Nothing OS hex color codes
│   │   ├── Theme.kt           # Dark/Light Material schemes
│   │   ├── Type.kt            # Font family configurations
│   │   └── Shapes.kt          # Rect / Circle toggle calculations
│   └── navigation/
│       ├── NavGraph.kt        # Jetpack Navigation controller
│       └── ScreenRoutes.kt    # Declared route paths
├── utils/
│   ├── ExpressionEvaluator.kt # Recursive descent parse solver
│   └── PreferencesManager.kt  # SharedPreferences persistence
└── MainActivity.kt            # App edge-to-edge entry point
```

---

## Build & Run Instructions

### Prerequisites
- **JDK 21** installed.
- **Android SDK** installed (SDK level 34 is targeted).
- Windows, macOS, or Linux command-line.

### Building via Android Studio
1. Open Android Studio.
2. Select **File > Open** and select the `calculator` folder.
3. Android Studio will automatically resolve Gradle dependencies.
4. Connect an Android device or emulator (API 24+) and click **Run**.

### Building via Command Line (Gradle Wrapper)
To generate the Gradle Wrapper locally on your system, you can invoke:
```bash
gradle wrapper
```
Once the wrapper files are generated, compile and verify the project using:
```bash
# Clean project
./gradlew clean

# Build Debug APK (outputs to app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Run unit tests
./gradlew test
```

---

## Open-Source Contributions & Guidelines

We welcome open-source contributions to **Calc Plus**!
- If you find a bug or have a suggestion, please open a GitHub Issue.
- To submit code changes, fork the repository, make your changes on a feature branch, and submit a Pull Request.
- **Licensing Constraint:** All additions or changes must adhere to the GNU GPL v3.0 guidelines. No proprietary or closed-source code is permitted.
