# A16 AR (source only: not compiled or device-tested)
## Build and install
1. Open this folder in Android Studio (JDK 17, SDK 36). If asked for a wrapper, use Gradle 8.11.1.
2. Connect the phone with USB debugging, then Run. Debug APK: Build > Build APK(s).
3. Release APK: Build > Generate Signed App Bundle / APK > APK, with your own key.
4. Audit: `sh audit.sh > audit.txt`

## Marker
Print any marker from the OpenCV 4x4_50 dictionary (search "ArUco generator 4x4"), with a white border.

## Test report (fill in on the SM-A166P)
| Check | Result |
|---|---|
| Launches | |
| Availability / session | |
| Camera | |
| Cube stays on marker | |
| FPS / PSS MB | |

## Limits
No ARCore plane detection, anchors, light estimation or 3D model loading yet.
Marker mode loses tracking when the marker is out of view. Intrinsics are estimated.
