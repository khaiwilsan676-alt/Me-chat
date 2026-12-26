# Me chat + Edits

This repository contains two separate Android applications:

- **MeChat** — existing social application, package `com.mechat.app`.
- **Edits** — standalone video editor application, package `com.edits.app`, in the `edits/` Gradle module.

## Build MeChat APK

Open **Actions → Build MeChat APK → Run workflow**. The generated APK is available in the workflow artifacts.

## Build Edits APK

Open **Actions → Build Edits Video Editor APK → Run workflow**. Download the `Edits-video-editor-debug-apk` artifact from the completed workflow run.

## Edits editor starter features

- Import a video from the Android media picker.
- Preview the selected clip with playback controls.
- Set trim start and end positions.
- Adjust preview playback speed from 0.5x to 2x.
- Export the selected video section as MP4 using AndroidX Media3 Transformer.
- Keep Edits as a separate installable application; the existing MeChat app module is not replaced.

Exported files are stored in the Edits app-specific Movies/Edits folder. This is the first functional editor milestone. Music mixing, text overlays, filters, transitions, multi-clip tracks, project persistence and advanced export controls remain future implementation work.
