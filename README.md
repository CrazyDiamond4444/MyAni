<p align="center">
  <img src="docs/play-store/feature-graphic.png" alt="MyAni: your anime and manga lists, beautifully in your pocket">
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin 2.4" src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="GraphQL with Apollo" src="https://img.shields.io/badge/GraphQL-Apollo%205-311C87?logo=graphql&logoColor=white">
</p>

# MyAni

MyAni is an Android app for [AniList](https://anilist.co). Track what you watch and read, see when the next episode airs, and keep up with the people you follow. It is written entirely in Kotlin and Jetpack Compose.

You can browse without an account. Sign in with AniList to use your lists, notifications and the community features.

## Screenshots

| Home | Title page | Airing calendar |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.jpg" width="250" alt="Home, with airing soon, this season and trending anime"> | <img src="docs/screenshots/details.jpg" width="250" alt="The page of an anime, with scores, genres and description"> | <img src="docs/screenshots/calendar.jpg" width="250" alt="The airing calendar, day by day"> |
| **Search** | **Character** | **Studio** |
| <img src="docs/screenshots/search.jpg" width="250" alt="Search across anime, manga, characters, staff, studios and users"> | <img src="docs/screenshots/character.jpg" width="250" alt="A character page with a biography and appearances"> | <img src="docs/screenshots/studio.jpg" width="250" alt="A studio page with its works"> |

## Features

**Your lists**
- Anime and manga lists, with search and six ways to sort
- Add an episode or chapter with one tap
- Edit status, progress, score, start and finish dates, notes, custom lists and privacy
- Works with all of AniList's scoring systems, from 100 points to smileys

**Discover**
- Airing soon, this season, trending and next season on Home
- A day-by-day airing calendar, which can show only what is on your list
- Search anime, manga, characters, staff, studios and users, with filters for genre, tag, season, format, status and country
- Title pages with characters and voice actors, staff, trailers, relations, recommendations, reviews and discussions

**Community**
- An activity feed of the people you follow, or of everyone on AniList
- Post a status, like and reply, and delete your own posts
- Read reviews, and join forum threads with nested replies
- Profiles with favorites, lists, followers and activity
- Block people to hide what they post in the app, and report posts and profiles to AniList

**Notifications**
- New episodes, replies, mentions, likes, messages, followers and more, checked in the background
- Tapping one opens the page it is about

**Made for Android**
- Dark and light themes
- AniList links can open right in the app

## How it's built

| | |
|---|---|
| **Language** | Kotlin, coroutines and Flow |
| **Interface** | Jetpack Compose, Material 3, Navigation Compose |
| **Data** | [AniList GraphQL API](https://docs.anilist.co) through Apollo Kotlin, with a normalized cache |
| **Structure** | MVVM with Hilt |
| **Storage** | DataStore |
| **Background work** | WorkManager |
| **Images** | Coil |

A few details worth a look:

- **Respecting the API's limits.** AniList allows few requests per minute, so detail pages are cached, and long sections load only when you scroll to them. If the limit is reached, reads fail with a clear message, while your edits wait and are sent afterwards. See [`RateLimitInterceptor`](app/src/main/java/com/example/myani/data/network/RateLimitInterceptor.kt).
- **Links into the app.** One router turns AniList web links into screens. See [`AniListUrlRouter`](app/src/main/java/com/example/myani/navigation/AniListUrlRouter.kt).
- **Tests without the network.** Compose UI tests run whole screens against a fake AniList. See [`HomeActivityTest`](app/src/androidTest/java/com/example/myani/ui/home/HomeActivityTest.kt).

## Build it yourself

You need a recent version of Android Studio with Android SDK 37, and a device or emulator with Android 8.0 or newer.

```bash
git clone https://github.com/CrazyDiamond4444/MyAni.git
cd MyAni
./gradlew installDebug
```

Run the unit tests with `./gradlew testDebugUnitTest`.

If you publish your own version, [register your own AniList client](https://anilist.co/settings/developer) with the redirect URL `myani://callback`, and put its ID in `app/build.gradle.kts`.

## About AniList

MyAni is an unofficial app. It isn't made or endorsed by AniList. Titles, images and community content come from AniList and belong to their respective owners.
