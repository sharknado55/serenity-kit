# serenity-kit

The look that [Serenity](https://github.com/sharknado55/serenity-launcher) and its sister apps share: liquid and frosted glass, colours, type, springs, and the controls made from them. One Android library module in Kotlin, built on Compose foundation, without Material.

The rules for using it are in [DESIGN.md](DESIGN.md).

## What is in it

| File | What it holds |
|---|---|
| `Kit.kt` | `Look`, the choices an app makes, and `Kit.look`, where it hands them over |
| `Frost.kt` | Turns a picture into frosted glass and an accent |
| `Lens.kt`, `Glass.kt`, `Liquid.kt` | The lens, `Modifier.glass`, `Backdrop`, `Fade`, and shapes that move like drops |
| `Colour.kt`, `Type.kt`, `Motion.kt` | `Ink`, `Type`, `Motion`, and how screens and swipes move |
| `Controls.kt`, `Slider.kt`, `Signs.kt` | Words, buttons, fields, switches, choices, the colour wheel, sliders, line icons |
| `Page.kt`, `Overlays.kt` | Settings pages, menus, bottom cards, questions, short messages |

## Use it in an app

The kit needs Android 7 (API 24). Liquid glass needs Android 13, and older phones get frosted glass.

1. Add it as a submodule:

       git submodule add https://github.com/sharknado55/serenity-kit

2. Include its module in `settings.gradle.kts`:

       include(":kit")
       project(":kit").projectDir = file("serenity-kit/kit")

3. Add `implementation(project(":kit"))` to the app. The app's build brings the Android and Kotlin plugins, so the kit names no versions for them. It works with Android Gradle plugin 8.7.3 and Kotlin 2.0.21, and with 9.1.1 and 2.2.10, where Kotlin is built in. It is made with SDK 35.

4. Hand over the look once, before anything is drawn. Override what your users can change and leave out the rest:

   ```kotlin
   class App : Application() {
       override fun onCreate() {
           super.onCreate()
           Kit.look = object : Look {
               override val accent get() = settings.accent
               override val frost get() = scene?.frost
               override val clear get() = scene?.clear
           }
       }
   }
   ```

   The kit saves nothing. Values kept in Compose state redraw whatever uses them.

5. Make the glass from what lies behind the app, away from the main thread. Without a picture it is a gradient of the colours:

   ```kotlin
   scene = Frost.make(width, height, colours = listOf(0xFF16283F.toInt()), liquid = Kit.liquid) { w, h -> null }
   ```

Glass shows what is behind it, so it has to be drawn again when it moves. Give `LocalMoves` something that reads the scroll or the animation. `Page`, `Card` and `Slider` already do.

## Licence

Copyright (C) 2026 sharknado55. serenity-kit is free software under the [GNU General Public License, version 3](LICENSE). It comes without any warranty. An app that includes it has to be under a licence that fits.

- The way the glass bends light is adapted from [Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) by Kyant, Copyright 2025 Kyant, under the Apache License 2.0. What was changed is noted in `Lens.kt`.
- Google Sans Flex is under the SIL Open Font License.

Both licences are in `kit/src/main/assets/licences`, so they are part of every app that uses the kit.
