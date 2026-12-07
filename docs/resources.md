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
