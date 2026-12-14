# Grow with Green

An Android app for managing indoor and outdoor grows — plants, grow spaces, watering and feeding schedules, and a photo journal, all laid out on a calendar.

## Features

- **Environments** — indoor, outdoor or greenhouse spaces with growing medium, light cycles (including a planned flip, e.g. 18/6 → 12/12) and a nutrient lineup.
- **Plants** — profile photo, plant type, breeder and strain (suggestions from real breeder catalogs, or type your own), genetics and stage.
- **Growing guide** — on each plant: where the strain or variety grows best outdoors, best practices for its genetics and growing medium, and sowing, planting-out and harvest dates for your location (pick a region or enter your latitude and frost dates). Photoperiod cannabis harvest is estimated from day length at your latitude; autoflowers, tomatoes, peppers, herbs and greens use frost dates.
- **Strain library** — its own tab, between Plants and Journal. Browse by breeder, or Generic for well-known strains, or search every lineup at once. Each cannabis strain gets recommendations for growing, feeding, watering, harvest, and drying and curing, tailored to autoflower or photoperiod, indica or sativa lean and (when picked from a plant) the growing medium. Start a new plant from a strain, or pick one while editing a plant to fill in breeder, strain, genetics and seed type. About 160 breeder strains (Royal Queen Seeds, Barney's Farm, Kannabia, Sensi Seeds, FastBuds, Exotic Genetix) carry the genetics and flowering times their breeders publish; the rest use typical figures for well-known strains or estimates from their genetics. The 40 well-known strains, and breeder versions of them such as "Blue Dream Auto", have a strain profile: lineage, dominant terpenes, aroma, commonly reported effects, colours, height, difficulty, yield and environment needs. Every strain gets typical height and target temperature, humidity and light for each stage. Search well-known strains by terpene, aroma or effect too.
- **Schedules** — water and feed every N days. Each logged watering restarts the countdown; missed ones show as overdue. One-tap Water/Feed buttons on each plant.
- **Calendar** — month view of waterings, feedings, light changes, harvest milestones and journal entries.
- **Journal** — notes and photos (camera or gallery), plus automatic history: waterings with pH/PPM, stage changes, new profile photos.
- **Harvest** — drying (days) and curing (weeks) with reminders when done; harvested and dead plants (with cause) move to an archive.
- **Reminders** — a daily notification of what's due, including overdue tasks.
- **Achievements** — badges for milestones, shown on the plant that earned them.
- **Look and feel** — a clean, iOS-inspired design: grouped grey backgrounds with white cards (black in dark mode), large titles, a flat tab bar, and iOS-style switches and segmented controls.
- **Damp autumns and recommended strains** — regions with heavy dew or rain before the first frost (the US Mid-Atlantic, Northeast, Midwest and Southeast, the Pacific Northwest, the UK and northern Europe, and others) show when the heavy dew usually starts, rate a strain only as a good fit if it's harvested within about two weeks of it, and add a "Heavy dew and autumn damp" section to each cannabis guide: site, clear roofs, airflow, daily bud-rot checks and drying. Autos get a sow-by date to finish before the dew. The Library's "Recommended for your area" lists well-known strains that finish in time, and in damp regions only those growers report hold up to mould.
- **Hardiness zones** — in North America you can refine a region (or a custom location) by USDA hardiness zone, 3a to 11, which sets average frost dates for that zone. A custom location can also be marked as having damp autumns.
- **Version label** — the foot of Settings shows the version name, build number, build type and the git commit the app was built from. Set `versionName` and `versionCode` in `app/build.gradle.kts`, and raise `versionCode` by one for each release.
- **Backup** — save everything (database and photos) to Google Drive or any location via the system file picker; restore after a reinstall.

## Building

Requirements: JDK 17 and the Android SDK (Android Studio includes both).

```sh
./gradlew assembleDebug        # build the debug APK → app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # run unit tests
```

Or open the project in Android Studio and press Run.

Tech: Kotlin, Jetpack Compose (Material 3), Room, WorkManager, Coil. Min SDK 26, target SDK 35.
