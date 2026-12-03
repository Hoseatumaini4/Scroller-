# Mindful Scroll (Android 11 or newer)

Controls TikTok and Instagram only when you allow it: auto-scroll, daily time limit,
check-ins, skip filter, and daily growth habits (body, soul, mind, career, spirit).

## 1. Host the folders on GitHub
1. Create a free account at github.com and a new repository.
2. Unzip this project and upload everything, keeping the same folders.
3. Make sure `.github/workflows/build.yml` is there. It is a hidden folder and is easy
   to miss. If missing: Add file > Create new file, type that full path, paste the contents.

## 2. Add the AI model
Download the zip from https://github.com/GantMan/nsfw_model/releases/tag/1.1.0
If it contains a `.tflite` file, rename it `nsfw.tflite` and upload it to
`app/src/main/assets/`. Check the model's license before sharing your app.
The app shows "AI image filter: READY" when the file loads.

## 3. Build and install
1. Open the Actions tab > Build APK > Run workflow.
2. When it is green, download `MindfulScroll-apk`, unzip, and install on your phone.
3. If Android blocks the permission: Settings > Apps > Mindful Scroll > menu (three dots)
   > Allow restricted settings.
4. Open the app, choose apps and limits, tap Save, then enable it in Accessibility.

## Stop it any time
Switch off Auto-scroll, or turn the service off in Accessibility settings.

## Know the limits
- The filter reduces unsafe videos but cannot catch all. A video may show for a second or two.
  Also turn on TikTok Restricted Mode and set Instagram sensitive content to "Less".
- It may wrongly skip harmless videos (sport, swimming). Lower strictness if so.
- Violence is only filtered by blocked words, not by the image model.
- It swipes wherever you are in an allowed app, so turn Auto-scroll on only for videos.
  The filter can also swipe on non-video screens.
- Automating these apps may break their terms of service. Use at your own risk.
- "Activeness" is a check-in after a set number of auto-scrolls; it does not sense your attention.
- Screens are checked on the phone only. The app has no internet permission.
