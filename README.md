# MPEG-H ExoPlayer Demo

This software is an Android demo module demonstrating how to integrate the
[MPEG-H Audio](https://www.mpegh.com) user interface into an Android application
based on the [AndroidX Media](https://github.com/androidx/media) (ExoPlayer) framework.
It implements MPEG-H User Interface based on the [Fraunhofer IIS MPEG-H Browser UI](https://github.com/Fraunhofer-IIS/mpeg-h-browser-ui)
project, adapting the MPEG-H User Interface renderer as a webview overlay.

More detailed information about the demo module can be found in the
[Wiki](../../wiki).

## Overview

This demo module extends the standard AndroidX Media / ExoPlayer demo application and shows:

- How to retrieve the **MPEG-H AudioSceneConfig** XML message using the AndroidX Media
  set/get parameter extension API introduced in release r1.9.0
- How to send the **MPEG-H ActionEvent** XML message to control the
  audio scene (preset selection, language switching, accessibility features)
  using the AndroidX Media set/get parameter extension API introduced in release r1.9.0
- How to render an **MPEG-H Browser UI** as webview overlay and connect to
  set/get parameter extension API introduced in release r1.9.0

## Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest stable release)
- [AndroidX Media](https://github.com/androidx/media) source checkout, tag **r1.11.1** or later
- Android SDK and NDK as required by the AndroidX Media build configuration

## Build

The demo module is designed to be built as part of the Media3 source tree.

1. **Checkout Media3**

   ```sh
   git clone https://github.com/androidx/media.git
   cd media
   git checkout 1.11.1
   ```

2. **Checkout MPEG-H Decoder**

   Please follow the build instructions at https://github.com/androidx/media/blob/release/libraries/decoder_mpegh/README.md for the Checkout of MPEG-H Decoder.

   NOTE: As [AndroidX Media](https://github.com/androidx/media) doesn't yet use the latest version of the [Fraunhofer IIS MPEG-H Decoder](https://github.com/Fraunhofer-IIS/mpeghdec), please make sure to checkout r4.0.0:
   ```sh
   cd libraries/decoder_mpegh/src/main/jni && \
   git clone https://github.com/Fraunhofer-IIS/mpeghdec.git \
        --branch r4.0.0 \
        --depth=1 \
        libmpegh
   ```

3. **Add this demo module**

   Clone this repository into the `demos/` directory of your local Media3 copy:

   ```sh
   cd demos
   git clone https://github.com/Fraunhofer-IIS/mpeg-h-exoplayer-demo.git mpegh
   ```

4. **Register the module** (if not already included in `Media3Modules.kt`)

   Add the following line to `<media3>/build-logic-settings/src/main/kotlin/androidx/media3/buildlogic/Media3Modules.kt`:

   ```groovy
   "demo-mpegh" to Media3Module("demos/mpegh", includeInCompositeBuild = false),
   ```

5. **Build and deploy**

   Open the Media3 project root in Android Studio, select the `:demo-mpegh` run configuration, sync the project with gradle files and deploy to a connected Android device or emulator.

## Contributing

Contributions may be done through a pull request to the upstream repository.

- Create a fork based on the latest master branch.
- Apply changes to the fork.
- You may add the author names to [AUTHORS.md](./AUTHORS.md) if the changes are significant.
- Accept the CLA.
- Create a pull request to the upstream repository. The request must contain
  a detailed description of its purpose.

## Links

- [www.mpegh.com](https://mpegh.com)
- [Fraunhofer IIS MPEG-H Audio](https://www.iis.fraunhofer.de/en/ff/amm/broadcast-streaming/mpegh.html)
- [Fraunhofer IIS MPEG-H Decoder](https://github.com/Fraunhofer-IIS/mpeghdec)
- [Fraunhofer IIS MPEG-H Browser UI](https://github.com/Fraunhofer-IIS/mpeg-h-browser-ui)

## License

Please see the [LICENSE.txt](./LICENSE.txt) file for the terms of use that apply
to the software in this repository.

Fraunhofer supports the development of MPEG-H products and services by offering
additional software, documentation, and technical advice. In addition, it
operates the MPEG-H Trademark Program to ease interoperability testing of
end-products. Please visit [www.mpegh.com](https://mpegh.com) for more
information.

For more information, please contact amm-info@iis.fraunhofer.de
