# SIM activation (Jetpack Compose UI)

A small Compose app that walks a subscriber through pick, check and result, with the state held in one ViewModel.

## Decisions

**Everything runs on the device.** A retail agent activates a SIM by confirming the buyer is the person on the ID they presented. A phone at the agent phone should keep working when the network does not, and biometric images should not travel for a simple check.

**Liveness before the match.** A spoof should never get a similarity score to argue about.

**One thing per project.** `CheckViewModel` exposes a `StateFlow<CheckState>` (Idle, Working, Passed, Failed). The Compose screen renders each state, and the engine call runs on `FaceEngine.worker`, posting back to the flow.

**Thresholds live in one file.** `Policy.kt`, because the right numbers depend on your cameras: 0.80 for matching and 0.55 for liveness are where I started.

**Agents are in shops with mixed lighting and shaky hands. Take the still on a tap instead of grabbing a moving frame.**

## Setup

Download the Android SDK from the FaceOnLive repo (https://github.com/FaceOnLive/Face-Recognition-SDK-Android) and copy the aar files into `app/libs/`. You need a licence key. The machine code comes from `FaceSdk.machineCode(context)`; put the key you get back in `local.properties` as `face.license`. Open the folder in Android Studio (Hedgehog or newer, JDK 17) and let Gradle sync. Plug in an arm64 phone and run the `app` configuration. Pick a photo of someone already enrolled (enrol with the gallery project first, or add records another way).

## Credit and related

Built on the on-device FaceOnLive SDK ([Android SDK](https://github.com/FaceOnLive/Face-Recognition-SDK-Android), [liveness SDK](https://github.com/FaceOnLive/Face-Liveness-Detection-SDK-Android)). Nothing is uploaded for the check itself.

Part of a bigger sign-up flow? There is a server-side agent for the whole thing: [FaceOnLive/idv-agent](https://github.com/faceonlive/idv-agent).
