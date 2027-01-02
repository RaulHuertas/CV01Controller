# CV01Controller

A G-Code generator for the Creality CV01 laser engraver. This application allows you to load an image, adjust its position and size within the laser's workspace, and generate G-Code for engraving.
## Testing the laser engraver
The CV01 uses marlin. Some observationations about the CV01 marlin implementation:
- M106 S5 -> laser min power
- M106 S255 -> laser max power
- M107 -> laser off
- M0 -> pause program
- G28 -> return to home
- F0 -> slower speed(stop)
- F36000-> highest speed
- It only moves in one axis at a time, so it will move in a zig-zag pattern when engraving an image.
- Precision in both x and y axis is 0.1mm

## Running the application
Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and
options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
    - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
    - Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- Web app:
    - Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
    - JS target (slower, supports older browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

## Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- Web tests:
    - Wasm target: `./gradlew :app:shared:wasmJsTest`
    - JS target: `./gradlew :app:shared:jsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

#TODO
- Fix y image coordinates(DONE)
- Alternate between horizontal and vertical lines when engraving(DONE)
- Fixed logo (DONE)
- Generate code (DONE)
- Preview image (DONE)
- Teclado cubre los números (DONE)
- Preview image, using native code (DONE)
- Invert y image coordinates (DONE)