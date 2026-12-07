# Resources

`app/src/main/res/` holds the files that are resources used in the app: icons, fonts, colours and the window theme. At build time Android gives each one an ID in the generated `R` class, so Kotlin uses them as `R.font.xxx` or `R.drawable.xxx`, and XML uses them as `@style/xxx` or `@mipmap/xxx`.

| Folder               | Contents                                                                  |
| -------------------- | ------------------------------------------------------------------------- |
| `drawable/`          | `ic_launcher_foreground` (app icon symbol), `ic_google_logo` (Google "G") |
| `font/`              | Plus Jakarta Sans in four weights                                         |
| `mipmap-anydpi-v26/` | Launcher icon for Android 8.0+                                            |
| `mipmap-anydpi/`     | Fallback launcher icon for Android 7.x                                    |
| `values/`            | Default app colours                                                       |
| `values-night/`      | Dark mode default colour                                                  |

## References

| Resource        | File(s)                        | Source                                                                                                                                                                                                                       | Licence                                                                                      |
|-----------------|--------------------------------| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| App icon symbol | `ic_launcher_foreground.xml`   | ["Volunteer Activism", Google Material Symbols](https://fonts.google.com/icons?icon.query=volunteer&icon.size=24&icon.color=%23e3e3e3&selected=Material+Symbols+Outlined:volunteer_activism:FILL@0;wght@400;GRAD@0;opsz@24&icon.platform=android) | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)                            |
| Google "G" logo | `ic_google_logo.xml`           | [Sign in with Google branding guidelines](https://developers.google.com/identity/branding-guidelines)                                                                                                                       | Google's branding guidelines (used unchanged, only on the "Continue with Google" button)     |
| Font            | `font/plus_jakarta_sans_*.ttf` | [Plus Jakarta Sans, Google Fonts](https://fonts.google.com/specimen/Plus+Jakarta+Sans)                                                                                                                                     | [SIL Open Font License 1.1](https://openfontlicense.org)                                     |
| Other Icons     | Kotlin code                    | [Material Icons](https://fonts.google.com/icons), from the `androidx.compose.material:material-icons-extended` library                                                                                                     | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)                            |
