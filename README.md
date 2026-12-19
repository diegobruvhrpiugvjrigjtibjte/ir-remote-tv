<div align="center">

# IR Remote TV

**A tiny Android infrared remote for almost every TV, with voice commands: 107 brands, 348 remotes, app shortcuts, a touchpad for smart-TV menus and an automatic model finder. Under 200 KB, offline, no ads.**

[![Release](https://img.shields.io/github/v/release/diegobruvhrpiugvjrigjtibjte/ir-remote-tv)](https://github.com/diegobruvhrpiugvjrigjtibjte/ir-remote-tv/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)
[![Android 4.4+](https://img.shields.io/badge/Android-4.4%2B-3ddc84)](docs/en/01-install.md)

[Website](https://ir-remote-tv.vaultsemplice.com) · [Download APK](https://github.com/diegobruvhrpiugvjrigjtibjte/ir-remote-tv/releases/latest) · [Documentation](docs/README.md) · **English** · [Italiano](README.it.md)

<img src="docs/images/power-signal.svg" alt="The real power signal the app generates for a Hisense TV" width="760">

</div>

## What it does

- **107 brands, 348 remotes** from the public Flipper-IRDB database: Samsung, LG, Sony, Hisense, TCL, Philips, Panasonic, Sharp, Toshiba, Vizio, Grundig, JVC, Haier, Blaupunkt, Telefunken, RCA and many more ([full list](docs/en/03-supported-brands.md))
- **Every key**: power, volume, channels, input, arrows, OK, menu, home, back, exit, info, guide, settings, numbers, colour keys, playback, subtitles, sleep, teletext
- **App shortcuts**: YouTube, Netflix, Prime Video, Disney+, Spotify, when the original remote has them
- **Looks like a real remote**: one screen, no scrolling, drawn keys with Netflix, YouTube, Prime Video and Disney+ styles
- **Voice commands**: tap the mic and say "volume up", "channel 5", "Netflix", in English or Italian (uses the phone's speech service, offline when available)
- **Touchpad**: drag on the D-pad to move through smart-TV menus, tap for OK
- **Model finder**: tries the power code of every model of a brand, or of every brand, until the TV reacts
- **Hold to repeat** for volume, channels and arrows; vibration on every key
- **English and Italian**, following the phone's language
- **Snow on the buttons** from 1 December to 8 January: it settles on the keys and slides off when you press them. Turn it on or off whenever you like from the ⋯ menu
- **Signals generated on the phone**: NEC, NECext, NEC42, Samsung32, Sony SIRC, Philips RC5/RC6 and raw codes

## Requirements

A phone with an **infrared transmitter**, such as the Samsung Galaxy S4/S5/Note 3/Note 4 or many Xiaomi models. The Galaxy S6 and later (S20+ included) have none. Android 4.4 or later.

## Install

Download `IR-Remote-TV-2.3.1.apk` from the [latest release](https://github.com/diegobruvhrpiugvjrigjtibjte/ir-remote-tv/releases/latest), open it on the phone, allow unknown sources and install. Step by step: [Install](docs/en/01-install.md).

Coming from 2.1 or older? Uninstall it first: since 2.2 the APK is signed with its own key, so Android does not install it over the old one. You only have to pick your brand again.

## Use

1. Tap the brand, search yours.
2. Point the **top edge** of the phone at the TV and press the red **power** key.
3. Nothing happens? Open **⋯ → Find the right ... model** and tap the status line when the TV reacts.

Keys are labelled like a TV remote; menus are in English or Italian. See the [user guide](docs/en/02-user-guide.md).

## Documentation

| English | Italiano |
|---|---|
| [1. Install](docs/en/01-install.md) | [1. Installazione](docs/it/01-installazione.md) |
| [2. User guide](docs/en/02-user-guide.md) | [2. Guida utente](docs/it/02-guida-utente.md) |
| [3. Supported brands](docs/en/03-supported-brands.md) | [3. Marche supportate](docs/it/03-marche-supportate.md) |
| [4. How it works](docs/en/04-how-it-works.md) | [4. Come funziona](docs/it/04-come-funziona.md) |
| [5. Build from source](docs/en/05-build-from-source.md) | [5. Compilare dai sorgenti](docs/it/05-compilare.md) |
| [6. Troubleshooting and FAQ](docs/en/06-troubleshooting-faq.md) | [6. Problemi e FAQ](docs/it/06-problemi-faq.md) |

## Build

```bash
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

Details and database regeneration: [Build from source](docs/en/05-build-from-source.md).

## Status

26 automated tests pass, including one that encodes every button of every remote in the database, the voice commands in both languages and the real screens on phone and tablet sizes. Real-world testing is ongoing on a Galaxy S4 with a Hisense TV: if a brand does not respond, please open an issue with brand and TV model.

## License

App code [MIT](LICENSE). Remote database derived from [Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB), CC0 1.0 (see [NOTICE](NOTICE)).
