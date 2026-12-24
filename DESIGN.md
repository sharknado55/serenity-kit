# Design rules for every app

Code uses only the tokens below. They live in `Colour.kt`, `Type.kt` and `Motion.kt`. What only one app has is in that app's own `DESIGN.md`.

## Principles

1. One thing is big. Everything else is quiet.
2. Never make the user wait.
3. Reach first: what is used most sits in the lower half.
4. Simple on the surface, depth in settings.

## Type

Google Sans Flex by default, roundness axis at 100. Sizes in sp, tracking in em. An app may let the user change the font, the thickness and the size.

| Token | Size | Weight | Tracking | Use |
|---|---|---|---|---|
| `title` | 68 | 700 | -0.045 | The name of a page |
| `head` | 43 | 700 | -0.03 | Cards, sheets, questions |
| `name` | 31 | 700 | -0.03 | The name on top of a menu |
| `section` | 24 | 700 | -0.02 | A part of a page |
| `large` | 21 | 500 | 0 | Short texts, fields, search hits |
| `body` | 18 | 500 | 0 | Rows, buttons |
| `small` | 14 | 400 | 0 | Row details |
| `label` | 14 | 500 | 0 | Names under icons |

Sentence case everywhere. Buttons say what they do. Page titles shrink to fit instead of breaking inside a word.

## Space and shape

- Spacing steps: 4, 8, 12, 16, 20, 28 dp. Screen edge 28 for text, 16 for panels.
- Touch targets are at least 44 dp.
- Radii: card 32, sheet 36, pill = half the height.

## Colour

- White text. Secondary text is white at 78%.
- Accent: the colour that stands out most in the picture behind the app, moved to a readable lightness. Strength is measured from grey to pure, not as saturation, so near-black pixels with a trace of blue do not count. Black, white, grey and sepia pictures get a neutral silver-blue. Without a picture it is `#0A9BFF`.
- Text on the accent is black or white, whichever has more contrast (`Ink.on`). Thin lines in the accent use `Ink.bright`.
- Scrim over a frosted background: `#0A0E14`, 45% behind settings, sheets and cards, 30% behind a menu.

## Glass

1. Shrink the picture to 1/10 size, blur it once, brighten it. Keep that one small bitmap.
2. Each panel draws the matching region of that bitmap, so it lines up with what is behind it.
3. Add a white fill at 13%, then a 1 dp edge: white 34% at the top falling to 9% at the bottom.

- **Off:** flat `#1C2430`, no bitmap.
- **No picture:** the same recipe over a soft gradient made from up to three colours.
- **Liquid:** Android 13 and later only, and the default there. Where nothing lies between glass and picture (`LocalClear`), the pane is clear in the middle and bends the picture over a rim of 30 dp, or 42% of its shorter side. Colours split a little towards the corners, and the edge is lit where it faces the light or turns away from it. Over blurred pages the same lens uses the frosted picture.
- **Liquid everywhere:** menus, bars, switches, choice pills and messages use the same lens. Shapes that flow into each other share one lens over their joined outline. Main buttons are glass with 76% of the accent in it.
- **Bright pictures:** the glass is darkened to 42% lightness on average. Glass behind words also holds back its brightest parts: above 46% lightness only 30% of the rest is kept.

## Sliders

A 14 dp track with a small white pill. Held, the pill swells into clear glass that magnifies the track behind it: the colour ends in a round front inside, the rim catches light, and the glass stretches as it is pulled and gives a little past the ends. It never jumps under the finger.

## Icons

Line icons on a 24 by 24 grid, 2 units thick, round ends and corners, no fills (`Sign`). They are white, or in the accent where they name the content.

## Motion

Springs only, always interruptible, scaled by the speed of the `Look`.

| Token | Damping | Stiffness | Use |
|---|---|---|---|
| `glide` | 1.00 | 400 | Pages and tabs. Never past the goal |
| `swift` | 1.00 | 640 | Something large pulled in by the finger |
| `land` | 0.84 | 420 | A bar coming down |
| `rise` | 0.84 | 340 | Full screens and cards |
| `follow` | 0.82 | 380 | Pages moving sideways, sizes |
| `pop` | 0.62 | 520 | Press release, messages |
| `drip` | 0.70 | 330 | A menu pulled out of what was held |
| `calm` | 0.90 | 200 | Anything that should not hurry |
| `ease` | 1.00 | 260 | A whole page changing size |
| `front`, `back` | 0.72, 0.78 | 900, 260 | The two ends of a drop |

- Press: scale to 0.93 at once, release with `pop`.
- Drags follow the finger 1:1 and resist past the edge at 30%. A flick (160 dp/s or more) goes one step on from where things were already heading, so quick flicks add up. Slower swipes go where they would coast to in 0.3 s (`settle`, `resist`).
- Springs run to within 0.04 % of their goal (`Motion.fine`). Compose's own 1 % is a visible jump on something as wide as the screen.
- Nothing only fades. A screen comes up from below and grows from 0.9 (`rises`), a card wells up from the bottom edge (`wells`).
- With the system's animations off, everything jumps to its end state.

### Drops

Controls and glass that move do it like water (`Liquid.kt`). Text and lists never do.

- Switch knobs, choice pills and highlights have a front that hurries ahead and a back that follows. The longer they get, the thinner.
- Two shapes that come close join in a neck, which thins out and snaps: a menu pulled out of what was held, a round button dripping off the end of its bar.

## Menus and questions

- What is behind a menu stays in place, blurred, and only what was held is sharp. It fades once the blurred picture is ready, so nothing flickers.
- A menu never lies over what it came from: it opens above, else below, else beside it.
- Removing something comes with Undo in the message. What can't be undone is asked first, in a card that says what will happen.
