# Ivy Wallet: Material 3 Expressive

[![Latest release](https://img.shields.io/github/v/release/NatsuCamellia/ivy-wallet)](https://github.com/NatsuCamellia/ivy-wallet/releases/latest)
[![CI](https://github.com/NatsuCamellia/ivy-wallet/actions/workflows/ci.yml/badge.svg)](https://github.com/NatsuCamellia/ivy-wallet/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

A redesign of [Ivy Wallet](https://github.com/Ivy-Apps/ivy-wallet), the open source money manager for Android, built
on **Material 3 Expressive**. Ivy Wallet was created by the Ivy Apps team, and upstream development ended in
November 2024. This fork continues it with a new look while keeping your data fully compatible with the original app.

|                       Home                        |                       Accounts                        |                        Categories                         |                       Net worth                        |
|:-------------------------------------------------:|:-----------------------------------------------------:|:---------------------------------------------------------:|:------------------------------------------------------:|
|       ![Home](docs/screenshots/home.png)          |       ![Accounts](docs/screenshots/accounts.png)      |       ![Categories](docs/screenshots/categories.png)      |       ![Net worth](docs/screenshots/net-worth.png)     |
|                **Add transaction**                |                     **Settings**                      |                      **Widgets**                          |                     **Dark theme**                     |
| ![Add transaction](docs/screenshots/add-transaction.png) | ![Settings](docs/screenshots/settings.png)     |       ![Widgets](docs/screenshots/widgets.jpg)            |    ![Dark theme](docs/screenshots/home-dark.png)       |

## Highlights

- **Material 3 Expressive throughout**: stock M3 components, large expressive titles, tonal balance banners, and
  Google Sans Flex typography.
- **A calmer Home**: the selected period as a big title, overdue and upcoming payments merged into one Due section,
  All / Expense / Income filter chips, and flat transaction rows with sticky day headers that show category,
  account, description and tags at a glance.
- **Accounts and Categories as main tabs**: a balance banner over flat account rows, and categories split by
  expense and income with their share of the month.
- **Net worth chart**: tap the balance banner to see how your net worth changed over 1M, 3M, 6M, 1Y or all time,
  with a month-by-month breakdown.
- **Redesigned Settings and widgets**: grouped settings pages, and home screen widgets that follow your system
  colors.

## Theming

The app follows your system colors (Material You) and offers light, dark and AMOLED black themes.

![Home in light, dark and AMOLED black themes, and with a different system color](docs/screenshots/theming.png)

## Download

Get the latest APK from [GitHub Releases](https://github.com/NatsuCamellia/ivy-wallet/releases/latest).
Android 12 or newer is required.

## Switching from Ivy Wallet

The UI and some behavior differ from the original app, but the data format is exactly the same, so backups move
freely in both directions:

1. In Ivy Wallet, open **Settings** and choose **Backup data** (not "Export to CSV").
2. In this app, choose **Import backup file** during onboarding, or **Settings > Import & Export** later, and pick
   the ZIP file.

This app installs as `net.natsucamellia.ivywallet`, so it can sit next to the original Ivy Wallet while you try it.

## For developers

The app is written in 100% Kotlin and Jetpack Compose. The main libraries:

- **UI**: Jetpack Compose, Material 3, Glance (widgets)
- **Architecture**: Hilt, Kotlin Coroutines and Flow, [Arrow](https://arrow-kt.io/)
- **Data**: Room, DataStore, Ktor client, Kotlinx Serialization
- **Testing**: JUnit 4, Kotest, Paparazzi (screenshot tests)
- **Build and lint**: Gradle KTS with convention plugins and version catalogs, Detekt, Ktlint, Slack's compose-lints

To build it you need Java 17+ and the latest stable Android Studio. The upstream
[Developer Guidelines](docs/Guidelines.md) still describe the architecture, and
[CI Troubleshooting](docs/CI-Troubleshooting.md) shows how to run the CI checks locally. Data compatibility with
upstream is the one hard rule: entities, migrations, the backup format and preference keys must never change.

## Credits

Ivy Wallet was built by [Iliyan Germanov](https://github.com/ILIYANGERMANOV), the Ivy Apps team and many
contributors. This fork would not exist without their work. See the
[original repository](https://github.com/Ivy-Apps/ivy-wallet) for its history.

<a href="https://github.com/Ivy-Apps/ivy-wallet/graphs/contributors">
  <img alt="Ivy Wallet contributors" src="https://contrib.rocks/image?repo=Ivy-Apps/ivy-wallet" />
</a>

### Creative contributors

People who helped Ivy Wallet in creative ways that GitHub can't capture:

<div style="text-align: center">
    <img src="https://avatars.githubusercontent.com/u/62771583?v=4" width="100px;" alt="Stefan Ilijev"/><br>
    <strong>Stefan Ilijev</strong><br>
    <small>Co-founder and designer of Ivy Wallet. Created the <a href="https://www.figma.com/file/kSwIa07jcHEHZXo6rzx7dn/Design-System?node-id=0%3A1&mode=dev">Ivy design system</a>.</small>
    <br/>
    <br/>
</div>

<div style="text-align: center">
    <img src="https://avatars.githubusercontent.com/u/86833171?v=4" width="100px;" alt="Aditya"/><br>
    <strong><a href="https://github.com/adx69">Aditya</a></strong><br>
    <br/>
</div>

<div style="text-align: center">
    <img src="https://avatars.githubusercontent.com/u/130169485?v=4" width="100px;" alt="Shymom"/><br>
    <strong><a href="https://github.com/SHYMOM">Shymom</a></strong><br>
    <br/>
</div>

## License

[GPL-3.0](LICENSE), the same as the original Ivy Wallet.
