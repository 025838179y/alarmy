# BedLock AI — architecture and MVP plan

## Product boundaries
- Camera monitoring is explicit, visible, and user-stoppable.
- No face templates, biometric identity matching, hidden capture, forced device lockout, power-menu interception, volume-key interception, or uninstall prevention.
- Frames are processed locally in memory. The MVP does not save or upload camera frames.
- Uncertain camera/vision results are shown as uncertain; they are never silently treated as an empty bed.

## Proposed package structure
- ui/: Compose screens and design system
- alarm/: alarm definitions, weekday rules, scheduling and state machine
- camera/: CameraX lifecycle, camera health, framing and sampling
- vision/: bed-zone geometry, image features and on-device occupancy inference
- audio/: sound catalogue, mixer and rotation strategy
- permissions/: runtime permissions and rationale screens
- data/: DataStore repositories and migrations
- service/: user-started camera foreground service and notification

## State machine
- SCHEDULED: waiting for the configured start.
- MONITORING_OCCUPIED: occupancy estimate is above the configured threshold; alarm is active.
- BED_EMPTY: the bed zone has remained clear for the configured confirmation window; sound is paused while visible monitoring continues.
- UNCERTAIN: camera unavailable, framing changed, low confidence, or conflicting signals. Show status and ask for user attention.
- FINISHED: configured end time reached; release camera and audio resources.

Transitions from BED_EMPTY back to MONITORING_OCCUPIED require a high-confidence positive result sustained across multiple samples to reduce false alarms. Hysteresis should use separate enter/exit thresholds.

## Computer vision approach
1. Calibration: capture a small set of empty-bed reference frames from the fixed camera position. Let the user draw a polygon around the mattress.
2. Registration: use static room features (headboard, wall corners, furniture edges) to estimate whether the camera moved. If registration confidence is low, mark the setup as needing recalibration.
3. Photometric normalization: use grayscale, local contrast normalization and gradient/edge features; do not classify by bedding color.
4. Candidate features: background difference after alignment, edge density, silhouette/shape changes, optical flow, and temporal consistency inside the bed polygon.
5. Model: evaluate a compact TFLite image classifier/segmenter trained for bed-zone occupancy, with explicit classes such as empty, occupied, pet/ambiguous, and unknown. Do not assume ordinary pose estimation can see a person fully hidden under bedding.
6. Decision layer: combine model confidence and geometric/temporal features with hysteresis. If pet-vs-person confidence is poor, report ambiguous rather than claim person detection.
7. Evaluation: build a consented test set across bedding types, day/night lighting, blankets, pillows, pets, camera offsets and different rooms. Measure false-empty and false-occupied rates separately.

A normal RGB phone camera cannot guarantee detection of a fully covered person. A blanket can hide the body contour, and a pet or moved pillow can produce similar shape changes. Screen-as-flash is not a dependable night-vision solution: it can disturb sleep, change shadows, and still fail to expose the bed correctly. Prefer a small, steady, indirect ambient night light and a camera health/brightness warning.

## Android service and permissions
- CAMERA is requested at runtime after an explanatory screen.
- Camera foreground service declares FOREGROUND_SERVICE and FOREGROUND_SERVICE_CAMERA, plus foregroundServiceType="camera".
- Start the service only from a visible user interaction after permission grant; display an ongoing notification with a stop action.
- Android 14+ checks the camera foreground-service type and while-in-use camera permission. Android 15+ blocks launching a camera foreground service from BOOT_COMPLETED. A reboot receiver may restore alarm scheduling, but must not silently restart camera capture.
- POST_NOTIFICATIONS is requested on Android 13+ so the user can see service status.
- Exact alarm permission is separate and should be requested only when exact scheduling is a core user-facing feature.
- AccessibilityService, overlay, Device Admin and kiosk restrictions are not needed for the MVP and are intentionally excluded.

## Roadmap
1. Foundation (current): Kotlin + Compose shell, permission rationale, visible CameraX foreground service, local-only frame sampling.
2. Calibration: preview, camera angle/lighting checks, user-drawn bed polygon, local reference frames.
3. Vision prototype: image registration, grayscale/edge features, occupancy confidence and unknown state.
4. Alarm engine: multiple schedules, weekdays, start/end, exact alarm handling and state machine.
5. Audio: bundled original tones, user-selected mix/rotation, standard alarm audio behavior.
6. Reliability: reboot scheduling without restarting camera, charging check, thermal/battery guardrails, camera failure recovery.
7. Validation: test on several Android 14–16 devices and real room conditions; publish limitations and measured accuracy.

## Suggested validation metrics
- False-empty rate (most important quality metric).
- False-occupied rate and nuisance alarm rate.
- Camera interruption recovery rate.
- Battery drain and device temperature over a representative monitoring window.
- Performance under camera shifts and lighting changes.
