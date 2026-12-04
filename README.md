# MouseX Android

**Il mouse, senza limiti.** Un'app open source che rimappa i tasti del mouse collegato al tuo Android, regola la velocità del puntatore e trasforma rotella e tasti laterali in azioni di sistema.

MouseX è pensato per chi usa un mouse Bluetooth, USB o un touchpad su telefono, tablet o modalità desktop: è l'equivalente Android di MouseX per Windows, con Shizuku opzionale per i comandi privilegiati.

[![Ultima release](https://img.shields.io/github/v/release/realeo1704-a11y/mousex-android?label=release&color=C9F94E)](https://github.com/realeo1704-a11y/mousex-android/releases/latest)
[![Licenza MIT](https://img.shields.io/badge/license-MIT-C9F94E)](LICENSE)

| Home | Tasti |
| --- | --- |
| ![Home](docs/screenshots/home.png) | ![Tasti](docs/screenshots/buttons.png) |
| **Puntatore** | **Setup** |
| ![Puntatore](docs/screenshots/pointer.png) | ![Setup](docs/screenshots/setup.png) |

## Funzioni

- **Rimappatura dei 5 tasti** — sinistro, destro, rotella, laterale 1 e laterale 2. Ogni tasto può diventare tap, pressione lunga, indietro, home, app recenti, notifiche, quick settings, volume, controlli media, apertura di un'app o un comando shell.
- **Bridge del puntatore (Android 14+)** — tramite l'API `MotionEvent` di Android 14, MouseX intercetta i movimenti del mouse e reinvia tap e gesti con un `AccessibilityService`. Nessun root.
- **Rotella come gesto** — la rotella diventa uno swipe verticale/orizzontale con intensità e direzione configurabili.
- **Cursore MouseX** — overlay opzionale per vedere sempre il puntatore.
- **Velocità del puntatore** — scrive la velocità di sistema di Android (`pointer_speed`), con fallback via Shizuku.
- **Diagnostica live** — elenco in tempo reale di tasti, rotella e coordinate ricevute.
- **Preset pronti** — Default, Media, Presentazione, Navigazione.
- **Quick Settings tile** — attiva o mette in pausa il Bridge dal pannello rapido.

## Requisiti

| Funzione | Requisito |
| --- | --- |
| Diagnostica, velocità puntatore, dispositivi | Android 8.0+ (API 26) |
| Rimappatura e Bridge del mouse | Android 14+ (API 34) |
| Comandi shell e scrittura impostazioni senza permesso | [Shizuku](https://shizuku.rikka.app/) attivo |

## Installazione

1. Scarica l'APK dalla [pagina delle release](https://github.com/realeo1704-a11y/mousex-android/releases/latest).
2. Installa l'APK (serve consentire l'installazione da origini sconosciute per il browser o il file manager).
3. Apri MouseX → **Setup** e abilita il servizio di accessibilità **MouseX Bridge**.
4. Collega il mouse, apri **Tasti**, scegli un'azione e attiva il **Bridge** dalla Home.

### Shizuku (opzionale)

Shizuku permette di eseguire comandi con i permessi della shell senza root. Serve per:

- applicare la velocità del puntatore senza il permesso *Modifica impostazioni di sistema*;
- eseguire i comandi shell associati ai tasti.

Passi: installa Shizuku, avvialo via wireless debugging o ADB, poi in MouseX → **Setup** → **Autorizza**.

## Come funziona

Android 14 ha introdotto il supporto agli eventi generici del mouse per i servizi di accessibilità (`AccessibilityServiceInfo.setMotionEventSources` + `FLAG_SEND_MOTION_EVENTS`). Quando il Bridge è attivo, MouseX chiede le sorgenti mouse, touchpad e trackball e riceve gli eventi in `onMotionEvent`.

Poiché il sistema non consegna più quegli eventi alle app mentre il servizio li intercetta, MouseX reinvia tap e pressioni lunghe tramite `dispatchGesture` alla posizione del cursore. Questo è il motivo per cui il Bridge va messo in pausa quando usi app che gestiscono il mouse in modo nativo (browser desktop, Samsung DeX, emulatori).

## Privacy

MouseX non ha accesso a Internet, non raccoglie statistiche e non legge il contenuto delle schermate. Il servizio di accessibilità riceve solo eventi di puntamento e non usa `canRetrieveWindowContent`.

## Compilazione

```bash
git clone https://github.com/realeo1704-a11y/mousex-android.git
cd mousex-android
./gradlew assembleDebug
```

Requisiti: JDK 17, Android SDK 35. L'APK di debug finisce in `app/build/outputs/apk/debug/`.

Per una build release firmata, crea `keystore/release.jks` e imposta `MOUSEX_STORE_PASSWORD`, `MOUSEX_KEY_ALIAS` e `MOUSEX_KEY_PASSWORD`, poi:

```bash
./gradlew assembleRelease
```

## Limiti noti

- La rimappatura richiede Android 14 o successivo.
- Il Bridge non supporta ancora il trascinamento continuo con il tasto sinistro premuto.
- Su alcuni produttori il servizio di accessibilità può essere chiuso in background: escludi MouseX dall'ottimizzazione della batteria.
- La velocità del puntatore dipende dal fatto che il produttore rispetti `Settings.System.POINTER_SPEED`.

## English

MouseX Android is an open-source pointer toolkit for Android: remap mouse buttons, tune pointer speed, turn the wheel into gestures and inspect live mouse events. The button bridge relies on Android 14's accessibility motion-event API and needs no root. Shizuku is optional and enables shell commands and system-setting writes. Grab the APK from the releases page.

## Licenza

MIT — vedi [LICENSE](LICENSE).
