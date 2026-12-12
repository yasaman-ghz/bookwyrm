# BookWyrm

<p align="center">
  <img src="app/src/main/bookwyrmlogo-playstore.png" alt="BookWyrm logo" width="160">
</p>

**BookWyrm** is an Android app for book and coffee lovers in Halifax. It shows libraries, bookshop cafés, comic and game stores, and little free libraries on an interactive Mapbox map, and you can save favourites with your own notes. The data is stored on the device in a Room database.

---

## Team

| Name | GitHub | Role |
|------|--------|------|
| Yasaman | [@yasaman-ghz](https://github.com/yasaman-ghz) | Repository Owner & Project Lead |
| Francis | [@Eishieis](https://github.com/Eishieis) | Developer |
| Brendan | [@Brendan-Henshaw](https://github.com/Brendan-Henshaw) | Data Lead |
| Abigail | [@abby-bytes](https://github.com/abby-bytes) | Design Lead |
| Max | [@MaxGazley](https://github.com/MaxGazley) | Developer |

---

## Screenshots

| Splash | Map | Category filter |
|:---:|:---:|:---:|
| <img src="docs/images/splash.png" width="220"> | <img src="docs/images/map.png" width="220"> | <img src="docs/images/filter.png" width="220"> |

| Spot details | Recommended spots | Favourites |
|:---:|:---:|:---:|
| <img src="docs/images/info-card.png" width="220"> | <img src="docs/images/recommendations.png" width="220"> | <img src="docs/images/favourites.png" width="220"> |

---

## Core Features

- **Interactive map of Halifax book spots.** A Mapbox map starts centred on Halifax and shows 19 points of interest from the bundled database. Each pin is colour-coded by category.
- **Four categories of spots:**
  - 🟠 Libraries 
  - 🟤 Bookshops and cafés
  - 🟢 Comic stores and local game stores
  - ⚫ Little free libraries 
- **Spot details.** Tap any pin to open a card with a photo, the category, a description, the address and postal code, opening hours, and a link to the spot's website if it has one.
- **Favourites.** Tap the heart on a spot's card to save it, and tap it again to remove it. The **Favorites** tab lists every saved spot.
- **Local data.** Every spot ships in `app/src/main/assets/database/bookwyrm.db`, which Room copies into the app on first launch. The app never needs a server to load its spots.
- **Bottom navigation.** Switch between the **Map** and **Favorites** tabs.

---

## Major Enhancements

### 1. Personal notes on favourites
You can attach your own note to any saved spot, such as *"try the oat latte"* or *"quiet study space upstairs."* Notes are saved in the app's Room database, so they're still there after you close and reopen the app.

**How to use it:**
1. Open the **Favorites** tab.
2. Tap **Add note** on a saved spot. If it already has a note, the button says **Edit note**.
3. Type your note and tap **Save**. Tap **Cancel** to leave it unchanged.
4. To remove a note, open it, clear the text and tap **Save**.

### 2. Category filters with colour-coded pins
Every point of interest belongs to one of four categories, and each category has its own pin colour so you can tell them apart at a glance:

| Pin | Category |
|:---:|---|
| 🟠 Orange | Library |
| 🟤 Brown | Bookshop / Café |
| 🟢 Green | Comic Store / Local Game Store |
| ⚫ Grey | Mini Free Library |

The **GUIDE** panel in the top-right corner of the map doubles as a legend and a filter.

**How to use it:**
1. Tap a category in the **GUIDE** panel, such as *Library*. Only that category's pins stay on the map, and the category is highlighted.
2. Tap another category to switch the filter.
3. Tap the selected category again, or tap **All**, to show every pin again.

---

### Small Enhancements

#### Add *and* remove favourites with the heart toggle
The heart icon on a spot's info card works both ways. Tap it once to save the spot, and it fills in. Tap it again to remove the spot, and it goes back to an outline. You don't need to go to the Favorites tab to remove a spot, and the same spot can't be saved twice.

**How to use it:** tap any pin on the map to open its card, then tap the ♡ in the top-right corner.

#### Live location tracking
The map follows your position in real time. When the device's location changes while you're on the Map screen, the camera moves straight to the new spot. You don't need to refresh, reopen or switch tabs. Location updates every 3 seconds or every 5 metres moved. Tracking stops automatically when the map isn't on screen, to save battery.

**How to use it:**
1. Allow location access when the app asks on launch.
2. On a real phone, just move around. On the emulator, open **Extended Controls (⋯) → Location**, choose a new point and click **Set Location**. The map flies to it straight away.

#### Clickable website links
If a spot has a website, its info card shows the link with an ↗ icon. Tapping it opens the spot's actual website in your browser. Links saved without `https://` are fixed automatically so they still open.

**How to use it:** open a spot's info card and tap the underlined website link.

#### Recommended spots
A bar at the bottom of the map says *"See our recommended spots below!"*. It opens a scrolling row of photo cards for our five recommended places:

1. **Keshen Goodman Public Library** (Library)
2. **Trident Booksellers & Café** (Bookshop/Café)
3. **Cape and Cowl Comics and Collectibles** (Comic Store/LGS)
4. **Halifax Central Library** (Library)
5. **Morley's Coffee / Taz Records / Friction Books** (Bookshop/Café)

**How to use it:** tap the bar or swipe it up to open the tray, then tap a card to jump to that spot's info card. Tap the bar again or swipe it down to close the tray.

---

## Design

### Colour palette

From `ui/theme/Color.kt` and `ui/theme/Theme.kt`:

| Swatch | Name | Hex | Used for |
|:---:|------|------|------|
| ![](https://placehold.co/24x24/B59672/B59672.png) | Warm Tan | `#B59672` | Primary colour: top bar, bottom nav, links, favourite heart |
| ![](https://placehold.co/24x24/4A3B2C/4A3B2C.png) | Espresso Brown | `#4A3B2C` | Headings, text on light backgrounds, selected nav item |
| ![](https://placehold.co/24x24/3A3A3A/3A3A3A.png) | Charcoal Grey | `#3A3A3A` | Tertiary colour: body text, recommendations tray |
| ![](https://placehold.co/24x24/7D8C7A/7D8C7A.png) | Muted Sage | `#7D8C7A` | Secondary colour: category chips, recommendation cards |
| ![](https://placehold.co/24x24/EAE8E5/EAE8E5.png) | Soft Grey | `#EAE8E5` | Surface variant |
| ![](https://placehold.co/24x24/FAF9F7/FAF9F7.png) | Warm Off-White | `#FAF9F7` | Background, cards, guide panel |
| ![](https://placehold.co/24x24/F5F5F5/F5F5F5.png) | Screen Background | `#F5F5F5` | Main screen background behind the map and list |
| ![](https://placehold.co/24x24/1C1A18/1C1A18.png) | Dark Background | `#1C1A18` | Background and surface in the dark theme |
| ![](https://placehold.co/24x24/17243A/17243A.png) | Splash Navy | `#17243A` | Splash screen background |
| ![](https://placehold.co/24x24/E3E1C3/E3E1C3.png) | Logo Cream | `#E3E1C3` | Launcher icon background |

**Map pin colours** (from `res/drawable/baseline_location_on_24_*.xml`):

| Swatch | Category | Hex |
|:---:|------|------|
| ![](https://placehold.co/24x24/F38C0E/F38C0E.png) | Library | `#F38C0E` |
| ![](https://placehold.co/24x24/8B4007/8B4007.png) | Bookshop/Café | `#8B4007` |
| ![](https://placehold.co/24x24/0B5D1E/0B5D1E.png) | Comic Store/LGS | `#0B5D1E` |
| ![](https://placehold.co/24x24/595959/595959.png) | Mini Free Library | `#595959` |
| ![](https://placehold.co/24x24/000000/000000.png) | Other (fallback) | `#000000` |

### Typography

From `ui/theme/Type.kt`. The app uses the system font families; no custom fonts are bundled.

| Style | Family | Weight | Used for |
|------|------|------|------|
| `titleLarge` | Serif | Bold (700) | Screen titles, spot names |
| `bodyLarge` | Sans Serif | Normal (400) | Descriptions, recommendation titles |
| `labelMedium` | Sans Serif | Medium (500) | Addresses, hours, nav labels |
| `labelSmall` | Sans Serif | SemiBold (600) | Eyebrow labels ("HELLO, BOOKWYRMS!"), guide panel |


---

## How to Run

### Requirements
| | |
|---|---|
| **Android Studio** | Quail	2026.1 |
| **Min SDK** | 26 (Android 8.0) |
| **Target / compile SDK** | 37 |
| **Java** | 11 |
| **Device** | An emulator or phone with Google Play services (the location features need it) |

### Permissions
| Permission | Why it's needed |
|---|---|
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Shows your position on the map. Asked at launch, and the app still works if you deny it. |
| `INTERNET` | Loads the Mapbox map tiles. |

### API keys
BookWyrm uses a **public** Mapbox access token (it starts with `pk.`), stored in:

```
app/src/main/res/values/mapbox_access_token.xml
```

This file is already in the repo, so the app builds and runs as cloned. To use your own token, create one at [account.mapbox.com](https://account.mapbox.com/) and replace the value in that file. Never commit a secret token (one starting with `sk.`).

> A secret `MAPBOX_DOWNLOADS_TOKEN` is **not** needed. The Mapbox SDK this project uses (v11.35) downloads without one.

### Sample data
None is needed. All 19 spots are bundled in `app/src/main/assets/database/bookwyrm.db`, and the Favorites tab starts empty.

### Steps
1. Clone the repo:
   ```bash
   git clone https://github.com/yasaman-ghz/bookwyrm.git
   ```
2. Open the folder in Android Studio and let Gradle sync.
3. Start an emulator with API 26 or later and a Google Play system image, or plug in a phone.
4. Press **Run ▶**.
5. Allow location access when the app asks. On the emulator, set a Halifax location in *Extended Controls → Location*.

---

## Tech Stack

- **Kotlin** and **Jetpack Compose** (Material 3)
- **Mapbox Maps SDK for Android** v11.35.2 with the Compose extension
- **Room 3** (3.0.3) with a pre-populated database and the bundled SQLite driver
- **Google Play services Location** (fused location provider)
- **Coil 3** for loading images

---

## Git & Branching Strategy

- **`main`** always holds working, tested code. Never push directly to `main`.
- **Branch names** use a prefix: `feature/short-description`, `data/short-description` or `docs/short-description`.
- **Merging:** every change goes through a pull request, which the Repository Owner reviews and merges.
