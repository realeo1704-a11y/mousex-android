# Changelog

## 1.2.0 — 2026-12-04

- **Sei cursori originali e diversi**: Anello, Freccia, Mirino, Punto, Rombo e Lampo. Rimossi i falsi cursori Realme/Honor/Samsung; ogni stile ha una forma propria e un'anteprima visibile nel selettore.
- **Crea un cursore disegnandolo**: il pulsante **Crea** apre un foglio da disegno con griglia e punto di click. Il tratto viene normalizzato, salvato sul dispositivo, selezionato subito e può essere eliminato. La voce per i temi ora si chiama **Crea tema**.
- **Scroll della rotella corretto e verificato**: la posizione del cursore non viene più azzerata quando l'evento rotella arriva con coordinate 0,0; viene usata l'ultima posizione nota (o il centro solo se manca). Aggiunto il fallback all'asse `AXIS_WHEEL`, ripristinata la direzione naturale e mantenuta la coda di gesture una alla volta. Se il puntatore è al bordo, lo swipe viene spostato verso l'interno mantenendo la stessa distanza: il notch non si perde. Verificato su Android 14 con un mouse virtuale `uinput` e eventi reali `SOURCE_MOUSE`: rotella su, rotella giù e rotella con il puntatore sul bordo inferiore.
- **Cursore disegnato ancorato al click**: l'overlay usa l'angolo in alto a sinistra del disegno come punto di puntamento, coerente con l'editor.
- **Aspetto più chiaro**: anteprime dei sei stili nei chip, sezione **Cursori disegnati** e testi aggiornati.
- Versione `1.2.0` (versionCode 3).

SHA-256 dell'APK `MouseX-1.2.0.apk`: `4CDA33C2C6E54A09B6DDF37500B928CDF649D045FB97B6866C02A5F7C284ED93`

## 1.1.0 — 2026-12-04

- **Quattro temi inclusi**: Ink, Neon, Paper e Ocean, con palette derivate automaticamente e contrasto corretto.
- **Temi personalizzati**: crea un tema con nome, sfondo, accento e secondario; viene salvato sul dispositivo e può essere eliminato in qualsiasi momento.
- **Cursore personalizzabile**: interruttore *Mostra cursore MouseX*, colore, dimensione 20–96 dp e anteprima dal vivo spostati nella scheda **Aspetto**.
- **Quattro stili di cursore**: MouseX, Realme C71, Honor e Samsung. Sono ridisegni vettoriali originali ispirati alle rispettive interfacce, senza asset proprietari.
- **Scroll della rotella corretto**: i notch vengono accumulati e inviati con una gesture alla volta, con callback di completamento; la direzione è stata invertita dove necessario e non si perdono più rotelline.
- **Layout migliorato**: selettori di preset, stili cursore e colori vanno a capo su schermi stretti invece di essere tagliati.
- Versione `1.1.0` (versionCode 2).

SHA-256 dell'APK `MouseX-1.1.0.apk`: `E45BD5F3B5FCD37B0F871C6DD7533C4091E9013CA22B1B164054F4EBEB2BB2BA`

## 1.0.0 — 2026-12-04

- Prima release pubblica.
- Rimappatura dei cinque tasti del mouse con azioni di sistema, volume, media, apertura app e comandi shell.
- Bridge basato su `AccessibilityService.onMotionEvent` (Android 14+) con reiniezione di tap e pressioni lunghe.
- Rotella trasformata in gesti verticali/orizzontali con intensità regolabile.
- Velocità del puntatore tramite `Settings.System` o, in fallback, Shizuku.
- Diagnostica live, preset, tile Quick Settings e overlay cursore opzionale.
- Interfaccia italiana, tema scuro con accento lime.

SHA-256 dell'APK `MouseX-1.0.0.apk`: `6237A7D0CCBB078E08F971C26D8B47BE6199BD2678A7CF1B5F509B9BA76C90F1`