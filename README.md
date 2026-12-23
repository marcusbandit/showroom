<img src="assets/logo.svg" width="96" alt="">

# Showroom

Every Material 3 Expressive element for Android, live, in one app. It does nothing useful.

- Components, shapes, motion and style, each in sections, as a gallery of moving tiles or as a list
- Search over every element and every library name on their pages
- Apps: small ones built only from the parts on the other tabs
- Colours from the wallpaper, a seed, or a photo, with every palette style and contrast

A unit test holds the app to the claim: it fails when a public composable of `material3`, or one of the
35 `MaterialShapes`, is not shown anywhere.

## Pictures

Where an element needs a picture, the app takes one of a person from the phone's own gallery. It looks
through the newest photos with a face detector that runs inside the app, and crops to the face it found.
The app removes the network permission from its manifest, so nothing it sees can leave the phone. Without
access to the photos it draws a plain figure instead.

## Building

Needs JDK 21 and the Android SDK, platform 37.

```sh
scripts/create-avd.sh     # once: a Pixel 10 Pro Fold emulator
scripts/emulator.sh       # boot it, headless
scripts/run.sh            # build, install, launch
scripts/fold.sh fold      # fold, unfold, state
scripts/shot.sh name      # screenshot into captures/
scripts/symbols.sh        # fetch the Material Symbols the code refers to
```

`Catalog.kt` is the table of contents. An element is one `element(...)` in `elements/`: a tile for the
gallery and its specimens, one per library name. One that scrolls up and down is a `screen(...)` instead of a
`specimen(...)`: the page shows it still, and a tap opens it over the whole pane. A small app is one `scene(...)` in `scenes/`.

The font is Google Sans Flex under the SIL Open Font License, in `licenses/`.
