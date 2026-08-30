# Changelog

## 1.1.0

- Added a once-per-launch check for newer stable GitHub releases after the first world join.
- Added one clickable local chat notice when an update is available.
- Kept checks asynchronous, fail-closed, and free of gameplay or identity data.
- Added strict release-response, version, and trusted-link validation.

## 1.0.1

- Corrected standing eye height during every rendered camera frame.
- Removed the initial one-frame camera dip by reading live Sneak-key state.
- Preserved actual Sneak state, movement, pose, collision, ledge protection, and networking.
- Added configurable fishing-rod-only activation.
- Published sanitized source and release metadata under `finalpantasy`.
