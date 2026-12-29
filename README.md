<img src="assets/logo.svg" width="96" alt="">

# Showroom

Every Material 3 Expressive element for Android, live, in one app. It does nothing useful.

- Controls, layout, motion and style, each in sections, as a gallery of moving tiles or as a list
- Hold any example to copy it for a message to your coding agent
- Search over every element and every library name on their pages
- Colours from the wallpaper, a seed, or a photo, with every palette style and contrast

A unit test holds the app to the claim: it fails when a public composable of `material3`, or one of the
35 `MaterialShapes`, is not shown anywhere.

## For agents

What a hold copies reads as part of a sentence: "Please use *the "Four tabs" example of Showroom’s Floating tab bar
(link)* where the light rail is." The link leads to a file in `examples/` with all the code of that one example, at the
version of the app it was copied from.

The files are written by `scripts/examples.sh` from the source of the app. A test fails when they are out of date, and CI
compiles them.

## Pictures

Where an element needs a picture, the app takes one of a person from the phone's own gallery. It looks
through the newest photos with a face detector that runs inside the app, and crops to the face it found.
Without access to the photos it draws a plain figure instead. The intro on the first launch asks for that access, and
About opens it again.

Nothing it sees leaves the phone. The app uses the network for one thing: asking GitHub for a newer
version. The face detector's library would report its use to Google, so the manifest takes out the part
that sends.

## Updates

The app looks for a newer release here when it opens and once a day while it stays open, and "Check for
updates" in About asks again. A release needs a tag such as `v1.2.0` and an APK signed with the same key.

## Building

Needs JDK 21 and the Android SDK, platform 37.

```sh
scripts/create-avd.sh     # once: a Pixel 10 Pro Fold emulator
scripts/emulator.sh       # boot it, headless
scripts/run.sh            # build, install, launch
scripts/fold.sh fold      # fold, unfold, state
scripts/shot.sh name      # screenshot into captures/
scripts/examples.sh       # write examples/ again after changing an element
scripts/symbols.sh        # fetch the Material Symbols the code refers to
```

`Catalog.kt` is the table of contents. An element is one `element(...)` in `elements/`: a tile for the
gallery and its specimens, one per library name. One that scrolls up and down is a `screen(...)` instead of a
`specimen(...)`: the page shows it still, and a tap opens it over the whole pane.

A composite is an element built from the library's own, such as the floating tab bar. It is written the same way,
and its section lists it in `composites`.

The font is Google Sans Flex under the SIL Open Font License, in `licenses/`.
