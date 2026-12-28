# Test Cases: About us

**Source:** Exploratory testing of https://www.demoblaze.com/ (sessions s01, s05)
**Date:** 2026-12-22

## Scope
In scope: **About us** navbar link, the `About us` modal (`#videoModal`) with a Video.js player (big play button `.vjs-big-play-button`, controls Pause, Mute, Picture-in-Picture, Fullscreen) and **Close** / `×`.
Out of scope: Video content quality, streaming performance.

## Assumptions & open questions
- Observed in headless Chromium: the player starts (Pause control shown, `Remaining Time -18:30`) but shows `Loaded: 0.00%`; in another run the console logged `VIDEOJS: ERROR: (CODE:4 MEDIA_ERR_SRC_NOT_SUPPORTED)` and `https://hls.demoblaze.com/about_demo_hls_600k00000.ts` failed with `ERR_BLOCKED_BY_ORB`. This may be a headless codec limit; must be confirmed in a headed browser before logging it as a defect.
- In one run, the modal **Close** button could not be clicked after starting the video (timed out). [QUESTION] Is the Close button covered by the player controls? Needs a headed check.

## Summary
| ID | Title | Type | Technique | Priority | Automate |
|---|---|---|---|---|---|
| TC_ABOUT_001 | Verify that About us opens a modal with a video player | Positive | UC | Medium | Yes |
| TC_ABOUT_002 | Verify that the video starts playing when Play is clicked | Positive | UC | Low | No (media playback, unreliable headless) |
| TC_ABOUT_003 | Verify that the About us modal closes with Close and with the x icon | UI/UX | ST | Low | Yes |
| TC_ABOUT_004 | Verify that the video stops when the modal is closed | UI/UX | ST | Low | No (needs audio/visual check) |

## Test cases

### TC_ABOUT_001: Verify that About us opens a modal with a video player
- **Type / Technique / Priority:** Positive / UC / Medium
- **Preconditions (Arrange):** Fresh session on home page
- **Test data:** none
- **Steps (Act):** 1. Click **About us**
- **Expected result (Assert):** Modal titled `About us` is visible; it contains a video player with a **Play Video** button (`.vjs-big-play-button`) and a **Close** button
- **Automation candidate:** Yes

### TC_ABOUT_002: Verify that the video starts playing when Play is clicked
- **Type / Technique / Priority:** Positive / UC / Low
- **Preconditions (Arrange):** Fresh session; About us modal open; headed browser
- **Test data:** none
- **Steps (Act):** 1. Click the Play button 2. Wait 5 seconds
- **Expected result (Assert):** Video picture moves; progress/remaining time changes; `Loaded` greater than 0 %; no `VIDEOJS: ERROR` in the console
- **Automation candidate:** No (media playback, headless Chromium cannot decode the stream)

### TC_ABOUT_003: Verify that the About us modal closes with Close and with the x icon
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session; About us modal open (video not started)
- **Test data:**
  | close control |
  |---|
  | **Close** button (`#videoModal .modal-footer button`) |
  | `×` icon (`#videoModal .close`) |
- **Steps (Act):** 1. Click the close control for the row
- **Expected result (Assert):** Modal is hidden; home page is usable (navbar links clickable)
- **Automation candidate:** Yes

### TC_ABOUT_004: Verify that the video stops when the modal is closed
- **Type / Technique / Priority:** UI/UX / ST / Low
- **Preconditions (Arrange):** Fresh session; headed browser; About us modal open and video playing
- **Test data:** none
- **Steps (Act):** 1. Click **Close**
- **Expected result (Assert):** Modal is hidden and audio stops. [ASSUMPTION] video should pause on close
- **Automation candidate:** No (audio/visual check)

## Traceability
| Requirement / rule | Test cases |
|---|---|
| About us shows company video | TC_ABOUT_001, TC_ABOUT_002 |
| Modal can be closed | TC_ABOUT_003, TC_ABOUT_004 |
