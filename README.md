# MouseX Android

**Il mouse, senza limiti.** Un'app open source che rimappa i tasti del mouse collegato al tuo Android, regola la velocità del puntatore, trasforma la rotella in gesti e ti lascia scegliere temi e cursore.

MouseX è pensato per chi usa un mouse Bluetooth, USB o un touchpad su telefono, tablet o modalità desktop: è l'equivalente Android di MouseX per Windows, con Shizuku opzionale per i comandi privilegiati.

[![Ultima release](https://img.shields.io/github/v/release/realeo1704-a11y/mousex-android?label=release&color=C9F94E)](https://github.com/realeo1704-a11y/mousex-android/releases/latest)
[![Licenza MIT](https://img.shields.io/badge/license-MIT-C9F94E)](LICENSE)

| Home | Aspetto |
| --- | --- |
| ![Home](docs/screenshots/home.png) | ![Aspetto](docs/screenshots/personalize.png) |
| **Cursori** | **Editor cursore** |
| ![Cursori](docs/screenshots/cursor-styles.png) | ![Editor cursore](docs/screenshots/cursor-studio.png) |
| **Tasti** | **Puntatore** |
| ![Tasti](docs/screenshots/buttons.png) | ![Puntatore](docs/screenshots/pointer.png) |
| **Setup** | **Temi** |
| ![Setup](docs/screenshots/setup.png) | ![Temi](docs/screenshots/themes.png) |

## Funzioni

- **Rimappatura dei 5 tasti** — sinistro, destro, rotella, laterale 1 e laterale 2. Ogni tasto può diventare tap, pressione lunga, indietro, home, app recenti, notifiche, quick settings, volume, controlli media, apertura di un'app o un comando shell.
- **Bridge del puntatore (Android 14+)** — tramite l'API `MotionEvent` di Android 14, MouseX intercetta i movimenti del mouse e reinvia tap e gesti con un `AccessibilityService`. Nessun root.
- **Rotella come gesto** — la rotella diventa uno swipe verticale/orizzontale con intensità e direzione configurabili. I notch vengono accodati e inviati uno alla volta, così non si perdono più rotelline.
- **Sei cursori originali** — Anello, Freccia, Mirino, Punto, Rombo e Lampo: forme diverse, disegnate da zero e visibili anche nelle anteprime dei selettori.
- **Cursori disegnati** — apri **Crea**, traccia una forma con il dito, dalle un nome e salvala. Il disegno diventa un puntatore vero, viene salvato sul dispositivo e può essere eliminato quando vuoi.
- **4 temi inclusi** — Ink (scuro lime), Neon, Paper (chiaro) e Ocean. Ogni tema ricalcola superfici, testi e contrasto.
- **Temi personalizzati** — crea un tema con nome, sfondo, accento e secondario; MouseX genera automaticamente le superfici e corregge il contrasto. I temi restano salvati sul dispositivo e si possono eliminare.
- **Velocità del puntatore** — scrive la velocità di sistema di Android (`pointer_speed`), con fallback via Shizuku.
- **Diagnostica live** — elenco in tempo reale di tasti, rotella e coordinate ricevute.
- **Preset pronti** — Default, Media, Presentazione, Navigazione.
- **Quick Settings tile** — attiva o mette in pausa il Bridge dal pannello rapido.

> I sei cursori e i temi sono disegni originali di MouseX. Non contengono asset di terze parti e non sono affiliati ad altri produttori.

## Requisiti

| Funzione | Requisito |
| --- | --- |
| Diagnostica, temi, velocità puntatore, dispositivi | Android 8.0+ (API 26) |
| Rimappatura, Bridge del mouse e cursore sopra le app | Android 14+ (API 34) |
| Comandi shell e scrittura impostazioni senza permesso | [Shizuku](https://shizuku.rikka.app/) attivo |

## Installazione

1. Scarica l'APK dalla [pagina delle release](https://github.com/realeo1704-a11y/mousex-android/releases/latest).
2. Installa l'APK (serve consentire l'installazione da origini sconosciute per il browser o il file manager).
3. Apri MouseX → **Setup** e abilita il servizio di accessibilità **MouseX Bridge**.
4. Collega il mouse, apri **Tasti**, scegli un'azione e attiva il **Bridge** dalla Home.
5. Apri **Aspetto** per cambiare tema, colore, dimensione e stile del cursore.

### Shizuku (opzionale)

Shizuku permette di eseguire comandi con i permessi della shell senza root. Serve per:

- applicare la velocità del puntatore senza il permesso *Modifica impostazioni di sistema*;
- eseguire i comandi shell associati ai tasti.

Passi: installa Shizuku, avvialo via wireless debugging o ADB, poi in MouseX → **Setup** → **Autorizza**.

## Temi e cursore

La scheda **Aspetto** raccoglie tutta la personalizzazione:

- **Tema** — Ink, Neon, Paper, Ocean oppure un tema creato da te. Il selettore colori usa sfondo, accento e secondario; testi, bordi e superfici vengono derivati e resi leggibili automaticamente.
- **Cursore** — interruttore *Mostra cursore MouseX*, anteprima dal vivo, slider 20–96 dp e colore. Il cursore viene disegnato in un overlay sopra le app solo quando il Bridge è attivo.
- **Stili inclusi** — Anello (cerchio luminoso), Freccia (freccia piena con bordo), Mirino (tacche e punto), Punto (pallino con alone), Rombo (rombo centrato sul click) e Lampo (stella a quattro punte con bagliore).
- **Cursori disegnati** — il pulsante **Crea** apre un foglio da disegno. La punta in alto a sinistra del riquadro è il punto di click; il tratto viene salvato in coordinate normalizzate, quindi resta nitido a ogni dimensione. I cursori salvati compaiono in un elenco e si selezionano con un tocco. **Crea tema**, nella sezione Temi, serve invece a creare un tema e non un cursore.

Il tema e il cursore si applicano subito e restano salvati tra un avvio e l'altro.

## Come funziona

Android 14 ha introdotto la possibilità per i servizi di accessibilità di ricevere eventi generici del mouse tramite `AccessibilityServiceInfo.setMotionEventSources`. Quando il Bridge è attivo, MouseX chiede le sorgenti mouse, touchpad e trackball e riceve gli eventi in `onMotionEvent`.

Poiché il sistema non consegna più quegli eventi alle app mentre il servizio li intercetta, MouseX reinvia tap e pressioni lunghe tramite `dispatchGesture` alla posizione del cursore. La rotella viene accumulata e inviata come swipe uno alla volta: una nuova gesture annullerebbe quella precedente, quindi ogni swipe attende il completamento del precedente prima di partire. La posizione usata è l'ultima posizione nota del cursore; il centro dello schermo viene usato solo se non ne esiste ancora una. Se il puntatore è vicino al bordo, lo swipe viene spostato verso l'interno mantenendo la stessa distanza, così il notch non diventa un gesto nullo.

Lo scroll è stato verificato su Android 14 con un mouse virtuale che invia eventi reali `SOURCE_MOUSE`: rotella su, rotella giù e rotella con il puntatore sul bordo inferiore. Il contenuto scorre in entrambe le direzioni e il notch al bordo non viene più perso. Il Bridge va messo in pausa quando usi app che gestiscono il mouse in modo nativo (browser desktop, modalità desktop, emulatori).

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
- I temi e i cursori disegnati sono salvati solo sul dispositivo: non c'è ancora import/export.

## English

MouseX Android is an open-source pointer toolkit for Android: remap mouse buttons, tune pointer speed, turn the wheel into gestures, and customize the UI with four built-in themes or your own. It ships six original cursor styles plus a drawing studio for creating a cursor from scratch. The button bridge relies on Android 14's accessibility motion-event API and needs no root. Shizuku is optional and enables shell commands and system-setting writes. Grab the APK from the releases page.

## Licenza

MIT — vedi [LICENSE](LICENSE).
