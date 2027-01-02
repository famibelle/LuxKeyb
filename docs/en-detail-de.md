---
title: "Die Tastatur im Detail"
description: "Alles über de Lëtzebuerger Clavier: Vorschläge, Diktat, Rechtschreibprüfung, Spiele und Karten, Vergleich mit anderen Tastaturen, Herkunft der Wörter und Installation ohne Google Play."
image: /assets/og/partage-de.png
lang: de
---

<!-- Deutsche Fassung von en-detail.md (früher index.md). Gleiche Reihenfolge, gleiche Zahlen,
     gleiche Bilder: Ändert sich die französische Startseite, ziehen diese
     Seite und en.md nach. Verlinkte Seiten, die es nur auf Französisch gibt,
     sind als solche gekennzeichnet. -->

<nav class="site">
  <a href="de.html">🏠 Start</a> ·
  <strong>🔎 Im Detail</strong> ·
  <a href="#installieren">📲 Installieren</a> ·
  <a href="simulateur.html">⌨️ Online ausprobieren</a> ·
  <a href="en-detail.html" hreflang="fr" lang="fr">FR</a> ·
  <a href="en-detail-en.html" hreflang="en" lang="en">EN</a> ·
  <strong>DE</strong> ·
  <a href="en-detail-pt.html" hreflang="pt" lang="pt">PT</a> ·
  <button type="button" class="theme-toggle" aria-label="Zum dunklen Modus wechseln">🌙</button>
</nav>

<!-- Frühere deutsche Startseite, bis 2026-11-25. Die Startseite für alle ist
     jetzt de.html (aus index.html erzeugt); diese Seite behält alle Details. -->

# Die Tastatur im Detail

<p class="chapo"><strong>Nicht Sie schreiben schlecht Luxemburgisch: Ihre
Tastatur kennt es nur nicht.</strong> De Lëtzebuerger Clavier schlägt Ihnen beim
Tippen die Wörter vor, setzt Akzente und Großbuchstaben für Sie und schreibt
auf, was Sie ihr sagen. Ihre luxemburgischen Wörter werden in Ihren Nachrichten
endlich nicht mehr rot unterstrichen.</p>

<p class="chapo-note">Kostenlos · ohne Werbung · nichts von dem, was Sie tippen,
verlässt Ihr Handy</p>

<p class="chapo-note"><a href="simulateur.html">Probieren Sie sie zuerst im
Browser aus</a>, ohne etwas zu installieren. Um sie in Ihren Nachrichten zu
nutzen, installieren Sie danach die Android-App.</p>

<p style="text-align:center;margin:20px 0 8px;"><a href="#installieren"
   class="btn-installer">📲 Auf meinem Handy installieren</a></p>

## Die Tastatur in Aktion

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_clavier_demo.gif" style="width:100%;border-radius:8px;"
         alt="Animation: Der Satz „Ech hunn op der Schueberfouer Gromperekichelcher giess“ wird auf der QWERTZ-Tastatur getippt. Ein blauer Kreis folgt dem Finger. Nach „op der“ schlägt die Leiste Wörter für die Fortsetzung vor, und „Schueberfouer“, „Gromperekichelcher“ und „giess“ werden mit einem Tippen aus der Vorschlagsleiste ergänzt.">
    <figcaption>
      „Ech hunn op der Schueberfouer Gromperekichelcher giess“
      (Ich habe auf der Schueberfouer Kartoffelpuffer gegessen): Die Leiste
      schlägt nach „op der“ die Fortsetzung vor und ergänzt dann die langen
      Wörter mit einem Tippen.
    </figcaption>
  </figure>
</div>

<div style="display:flex;justify-content:center;gap:16px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_suggestions.png" style="width:100%;border-radius:6px;"
         alt="Vorschlagsleiste beim Tippen von „Moi“: Moien, Moie und Moies, in Rot">
    <figcaption>Vorschläge auf Luxemburgisch</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_accents.png" style="width:100%;border-radius:6px;"
         alt="Langes Drücken auf die Taste e zeigt é, ë, è und ê">
    <figcaption>Akzente durch langes Drücken</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 220px;max-width:300px;text-align:center;">
    <img src="Screenshots/lux_numerique.png" style="width:100%;border-radius:6px;"
         alt="Zahlen- und Symbolmodus der Tastatur">
    <figcaption>Zahlen und Symbole</figcaption>
  </figure>
</div>

Die Tastatur trägt die drei Farben der Flagge: Weiß für die Buchstaben, Rot für
das, was etwas auslöst (Eingabe, Moduswechsel), und Himmelblau für die
Leertaste und die Satzzeichen.

## Das Sprachdiktat 🎙️

Tippen Sie auf das Mikrofon rechts neben der Vorschlagsleiste und sprechen Sie:
Der Text erscheint, während Sie sprechen, mit Satzzeichen und Großschreibung.
Das Mikrofon schließt sich von selbst, wenn Sie aufhören.

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:540px;text-align:center;">
    <img src="newsletter/2026-10/mail/micro-mots.gif" style="width:100%;height:auto;border-radius:8px;"
         width="540" height="228" loading="lazy"
         alt="Ein rotes Mikrofon pulsiert beim Diktieren, und die Wörter des Satzes „Op der Kiermes iessen ech ëmmer Gromperekichelcher mat Äppelkompott.“ erscheinen einzeln in der Sprechblase">
    <figcaption>
      „Op der Kiermes iessen ech ëmmer Gromperekichelcher mat Äppelkompott“
      (Auf der Kirmes esse ich immer Kartoffelpuffer mit Apfelmus): Der Text
      entsteht, während man spricht.
    </figcaption>
  </figure>
</div>

Die Erkennung übernimmt **[LuxASR](https://luxasr.uni.lu)**, der
Spracherkennungsdienst der **Universität Luxemburg**. Dafür ist eine
Internetverbindung nötig:

- Ihre Stimme wird **nur während des Diktats** gesendet, nachdem Sie auf das
  Mikrofon getippt haben, und nie aus einem Passwortfeld;
- sie geht direkt an die Universität in Luxemburg, die sie in Text umwandelt,
  ohne sie zu speichern oder zum Trainieren ihrer Modelle zu verwenden;
- ohne Netz erscheint das Mikrofon durchgestrichen; bei zu langsamem Netz sagt
  Ihnen die Tastatur Bescheid, statt Sie ins Leere sprechen zu lassen.

Es ist nicht unfehlbar: Lesen Sie vor dem Senden noch einmal nach. Die Details
stehen in der [Datenschutzerklärung](privacy/privacy-policy.html#dictee-vocale)
(auf Französisch).

## Was Sie zurückgehalten hat, und was sich geändert hat

<table class="objections">
  <tr>
    <td>🤔 <strong>„Mein Handy korrigiert mein Luxemburgisch ins Deutsche“</strong></td>
    <td>Das ist vorbei. Diese Tastatur ersetzt nie ein Wort durch ein anderes:
    Ihre Buchstaben bleiben Ihre. Und ihre Rechtschreibprüfung hört, einmal
    aktiviert, auf, Ihre Wörter in Nachrichten, Notizen und Messengern rot zu
    unterstreichen.</td>
  </tr>
  <tr>
    <td>😬 <strong>„Ich bin mir bei der Rechtschreibung nie sicher“</strong></td>
    <td>Die Tastatur schlägt Ihnen die Formen des <em>Lëtzebuerger Online
    Dictionnaire</em> vor, des offiziellen Wörterbuchs der Sprache: 123.297
    erkannte Wörter. Sie erfinden nichts, Sie wählen aus.</td>
  </tr>
  <tr>
    <td>😤 <strong>„Das ë ist in einem Menü versteckt“</strong></td>
    <td>Hier nicht. Die drei Zeichen, die die Sprache tragen, <strong>é</strong>,
    <strong>ä</strong> und <strong>ë</strong>, haben jeweils eine eigene Taste,
    ebenso der Apostroph der Elision (<em>d'Land</em>, <em>s'Kanner</em>).
    Tippen Sie einfach „letzebuergesch“: Die Tastatur schlägt
    „Lëtzebuergesch“ vor.</td>
  </tr>
  <tr>
    <td>🤷 <strong>„Das schreibt man doch sowieso nicht“</strong></td>
    <td>Doch: Nationalsprache seit 1984, Rechtschreibung festgelegt vom Zenter
    fir d'Lëtzebuerger Sprooch, staatliches Wörterbuch online. Diese Tastatur
    beruht auf 186.204 Sätzen, die tatsächlich auf Luxemburgisch geschrieben
    wurden, und <a href="corpus.html">sagt, welche</a> (auf Französisch).</td>
  </tr>
</table>

Die Buchstaben folgen dem **QWERTZ**-Layout, dem der physischen Tastaturen in
Luxemburg. Die Tastatur ist **kostenlos, Open Source und werbefrei**, und das
Tippen funktioniert vollständig offline: Zum Ausprobieren läuft sie im Browser,
für den Alltag wird sie auf Android installiert.

## Was sie kann

### Sie sagt Ihnen die Wörter vor

Die Tastatur erkennt **123.297 Formen** und **27.746 Vorhersagekontexte**. Nach
einem Leerzeichen schlägt sie die wahrscheinliche Fortsetzung Ihres Satzes vor,
anhand der beiden Wörter, die Sie gerade geschrieben haben, nicht nur des
letzten.

Luxemburgische Vorschläge kommen zuerst. Um französische Wörter in Ihre Sätze
einzubauen, schalten Sie in den Tastatureinstellungen „Französische Vorschläge“
ein: Eine zweite, blaue Zeile schlägt sie ab dem dritten Buchstaben vor, und
„ech hunn eng réunion muer“ schreibt sich ohne Tastaturwechsel. Die Option ist
standardmäßig aus, und die französische Seite beschränkt sich bewusst auf die
häufigsten Wörter: Sie ist für Lehnwörter da, nicht zum Schreiben auf
Französisch.

### Sie verzeiht Tippfehler

Ein vergessener Buchstabe, ein Buchstabe zu viel, eine Nachbartaste: Die
Vorschläge kommen trotzdem. Und Sie können ohne diakritische Zeichen schreiben:
Tippen Sie „letzebuergesch“, die Tastatur schlägt „Lëtzebuergesch“ vor.

Groß- und Kleinschreibung werden beachtet, und Wörter, die Sie oft benutzen,
rücken von selbst nach vorne.

### Sie korrigiert überall, nicht nur in der Tastatur

Eine System-Rechtschreibprüfung ist dabei: Einmal aktiviert, werden Ihre
luxemburgischen Wörter in Nachrichten, Notizen oder Ihrem Messenger nicht mehr
rot unterstrichen.

### Sie bringt Sie weiter

**Die Spiele sind kein Gimmick neben der Tastatur: Sie geben Ihnen einen Grund,
weiter Luxemburgisch zu schreiben.** Jede Runde bringt Ihnen ein Wort, nach dem
Sie nicht gesucht hätten, und jedes gewonnene Wort kommt in eine Sammlung, die
sich von selbst wiederholt.

Jedes Wort, das Sie verwenden, bringt Sie eine Stufe weiter, vom **Ufänger**
bis zum **Sproochemeeschter**, je nachdem, wie viel vom Wörterbuch Sie schon
benutzt haben. Neun Spiele ergänzen den Weg: **Wuertsich** (Buchstabensalat),
**Wuertmix** (Wörter entwirren), **Wuertriet**, bei dem Sie ein Wort mit fünf
Buchstaben in sechs Versuchen erraten, **Wuertlück**, ein echter luxemburgischer
Satz, in dem ein Wort fehlt, **Zuelwuert**, bei dem Sie die Zahlen von 0 bis 100
oder ein Rechenergebnis ausschreiben, **Kräizwuert**, ein Kreuzworträtsel mit Hinweisen
auf Deutsch, **Wuertplaz**, ein leeres Raster und eine Liste von Wörtern,
die hineingehören, **Fuedem**, bei dem Sie im Kreis liegende Buchstaben zu
Wörtern verbinden, und **Ouerwuert**, ein Satz, den Sie anhören und dann in die
richtige Reihenfolge bringen.

<div style="display:flex;justify-content:center;gap:14px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_niveaux.png" style="width:100%;border-radius:6px;"
         alt="Fortschrittsanzeige: Stufe Klengen, 1 % des Wörterbuchs entdeckt, Wort des Tages und Wörter zum Entdecken">
    <figcaption>Fortschritt und Wort des Tages</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertsich.gif" style="width:100%;border-radius:6px;"
         alt="Animation Wuertsich: Der Finger zieht MANN senkrecht und ËMFELD diagonal durch das Buchstabenraster; die Felder werden grün und die Wörter in der Liste abgehakt">
    <figcaption>Wuertsich · Buchstabensalat</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertmix.gif" style="width:100%;border-radius:6px;"
         alt="Animation Wuertmix: Die Buchstaben werden einzeln zurückgesetzt, um „Ofgesat“ (abgesetzt) zu bilden, dessen erster und letzter Buchstabe vorgegeben sind, dann wird die Antwort bestätigt">
    <figcaption>Wuertmix · Wörter entwirren</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 160px;max-width:220px;text-align:center;">
    <img src="Screenshots/lux_wuertriet.gif" style="width:100%;border-radius:6px;"
         alt="Animation Wuertriet: Zwei Wörter werden auf der luxemburgischen Tastatur getippt und bestätigt; die Buchstaben färben sich je nach Position grün, orange oder grau">
    <figcaption>Wuertriet · ein Wort in sechs Versuchen</figcaption>
  </figure>
</div>

### Die gewonnenen Wörter bleiben Ihnen

Ein Wort, das Sie in einem der neun Spiele finden, verschwindet nicht mit der
Runde: Es wird zu einer **Karte** in **Mäi Carnet**, die Ihnen am Ende der
Partie in einem Päckchen überreicht wird, umso spektakulärer, je seltener die
Karte ist. Jede Karte trägt die Bedeutung des Wortes in Ihrer Sprache, einen
Beispielsatz aus dem offiziellen Wörterbuch, mit Übersetzung, wenn der Staat
eine veröffentlicht hat, die anderen Formen derselben Wortfamilie und seine
Seltenheit, also seinen tatsächlichen Rang im Korpus.

Und jede Karte öffnet ein **Fenster auf das Land**: die Rout Bréck, Veianen, die
Musel, die Schueberfouer… Die Tageszeit der Landschaft verrät die Seltenheit,
Morgen für eine gewöhnliche Karte, Sternennacht für eine sehr seltene, und das
Metall des Rahmens sagt es noch einmal, von Zinn bis Gold. Die Jahreszeit ist
die des Tages, an dem Sie die Karte gewonnen haben: Öffnen Sie eine Winterkarte,
fällt ihr Schnee, schütteln Sie das Handy, wirbelt er auf. Ein **Siegel
„GELÉIERT“** zeichnet gelernte Wörter aus, eine **Feder** die, die Sie selbst in
einer Nachricht geschrieben haben.

Die Sammlung ordnet sich in **Serien**, die man wie ein Album vervollständigt:
die Landschaften, die 101 Zahlen, die Illustrationen, die neun Spiele. Eine
Karte lässt sich als Bild **teilen** oder von Hand zu Hand **abgeben**: zwei
Handys nebeneinander, ein einziger QR-Code, und die Karte verlässt Ihre Sammlung
für die andere, ohne Internet.

<div style="display:flex;justify-content:center;gap:18px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_carnet_paysages.png" style="width:100%;border-radius:8px;"
         alt="Links die Sammlung: Jede Vorschau zeigt eine Landschaft Luxemburgs, das Riesenrad der Schueberfouer, die Stadt mit ihren Türmen, die Stadt am Abend, die Sonne im Schnee. Rechts die geöffnete Karte „Brëll“: eine Brille vor der Stadt in der Abenddämmerung, im Schnee, in einem Silberrahmen">
    <figcaption>Jede Karte öffnet sich auf einen Ort des Landes, zur Stunde ihrer Seltenheit (App auf Französisch)</figcaption>
  </figure>
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_echange_vol.gif" style="width:100%;border-radius:8px;"
         alt="Ein Kartentausch, die beiden Handys nebeneinander: Wer gibt, tippt auf „Abgeben“ und bestätigt, ein Code erscheint; wer empfängt, tippt auf „Empfangen“, richtet die Kamera auf den Code, und die Karte „Mantel“ kommt in der Sammlung an (der Flug der Karte ist eine Illustration)">
    <figcaption>Eine Karte abgeben: ein einziger QR-Code, und sie wechselt die Sammlung (App auf Französisch)</figcaption>
  </figure>
</div>

Diese Karten kommen dann von selbst wieder, über die **Lernkartei**: sechs Fächer,
ein Tag, drei Tage, eine Woche, zwei Wochen, ein Monat, drei Monate, dann sitzt
das Wort und verlässt die Reihe. Sie drehen die Karte um, bewerten sich selbst,
und sie rückt ein Fach vor oder, wenn Sie es nicht wussten, zurück ins erste.

<div style="display:flex;justify-content:center;gap:18px;flex-wrap:wrap;margin:24px 0;">
  <figure style="margin:0;flex:1 1 300px;max-width:420px;text-align:center;">
    <img src="Screenshots/lux_eventail.png" style="width:100%;border-radius:8px;"
         alt="Zwei Bildschirme der Wiederholung: links die Lernkartei mit sieben Fächern, von „1 Tag“ bis „gelernt“, mit der Schaltfläche 12 Karten wiederholen; rechts die Karten eines Fachs als Fächer ausgebreitet">
    <figcaption>Die Lernkartei, Fach für Fach</figcaption>
  </figure>
  <figure style="margin:0;flex:0 0 auto;max-width:190px;text-align:center;">
    <img src="Screenshots/lux_revision.gif" style="width:100%;border-radius:8px;"
         alt="Animation: Eine Karte der Sammlung wird umgedreht, bewertet und wandert vom Fach „1 Tag“ ins Fach „3 Tage“">
    <figcaption>Eine Karte, die man wusste</figcaption>
  </figure>
</div>

**Und die Tastatur ist die Prüfung.** Wenn Sie das Wort seit der letzten
Wiederholung wieder in Ihren Nachrichten geschrieben haben, rückt die Karte ein
Fach vor, ohne dass Sie etwas gefragt werden: Wirklich geschriebene Sprache
zählt mehr als aufgesagte. Diese Zählung bleibt auf dem Handy, in einer Datei,
die nicht einmal die Android-Sicherung mitnimmt.

### Sie weiß nichts über Sie

<div class="promesse" markdown="1">

🔒 **Was Sie tippen, verlässt Ihr Handy nicht.** Kein Konto, kein eigener
Server: Tippen, Vorschläge, Rechtschreibprüfung und Spiele funktionieren ohne
Netz. Es gibt eine einzige Ausnahme, und man sieht sie: das **Sprachdiktat**.
Wenn Sie auf das Mikrofon tippen, geht Ihre Stimme an die Universität Luxemburg,
die sie in Text umwandelt, ohne sie zu speichern; ohne dieses Tippen wird nichts
gesendet. Die Android-Sicherung selbst lädt nur Ihre Einstellungen hoch,
Vibration, Ton und Design, weder Ihre Wörter noch Ihren Fortschritt. Der Code
ist öffentlich und überprüfbar, und die
[Datenschutzerklärung](privacy/privacy-policy.html) (auf Französisch) sagt es
klar und deutlich.

</div>

Nur Wörter, die schon im Wörterbuch stehen, zählen für den Fortschritt: Ein
Passwort, ein Name oder eine Nummer steht nicht darin und wird daher nie
gespeichert. In Passwortfeldern schaltet sich die Tastatur von selbst ab.

## Prüfen Sie es sofort, ohne etwas zu installieren

Tippen Sie ein Wort in diese Testtastatur: Es sind das echte Wörterbuch und die
echten Vorschläge der App, in Ihrem Browser geladen. Beginnen Sie mit „lëtz“
oder mit „op der“ und einem Leerzeichen, um die Fortsetzung des Satzes kommen
zu sehen.

<div class="essai">
  <iframe src="simulateur.html?embed=1" width="380" height="620" loading="lazy"
          title="Testtastatur von de Lëtzebuerger Clavier"
          style="border:0;max-width:100%;"></iframe>
</div>

<p class="note" style="text-align:center;">Die Testtastatur hat eine eigene
<a href="simulateur.html">vollständige Seite</a> (auf Französisch), mit
automatischer Vorführung und dem Zähler der eingesparten Anschläge.</p>

## Installieren

<div style="display:flex;justify-content:center;align-items:center;gap:36px;
            flex-wrap:wrap;margin:28px 0 12px;">
  <div style="text-align:center;flex:1 1 340px;max-width:430px;">
    <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&hl=de&referrer=utm_source%3Dsite%26utm_medium%3Daccueil-de%26utm_campaign%3Dinstaller"
       class="btn-installer">📲 Auf meinem Handy installieren</a>
    <p style="margin:16px 0 0;">
      Die App wird über Google&nbsp;Play installiert, wie jede andere: mit einem
      Tippen, mit automatischen Updates.
    </p>
    <p class="rassurance">
      Android zeigt beim Aktivieren der Tastatur eine Warnung an. Sie erscheint
      bei <strong>allen</strong> Tastaturen, ohne Ausnahme, und diese hier sendet
      nichts von dem, was Sie tippen.
    </p>
  </div>
  <figure style="margin:0;text-align:center;">
    <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&hl=de&referrer=utm_source%3Dsite%26utm_medium%3Daccueil-de%26utm_campaign%3Dinstaller">
      <img src="assets/qr-luxkeyb-store.png"
           alt="QR-Code, der die Seite von de Lëtzebuerger Clavier bei Google Play öffnet"
           width="176" height="176"
           style="display:block;width:176px;height:176px;background:#fff;
                  border-radius:8px;padding:6px;box-sizing:border-box;">
    </a>
    <figcaption>
      Oder scannen Sie diesen Code mit Ihrem Handy
    </figcaption>
  </figure>
</div>

<div class="sortie" data-etat="sortie">
  <link rel="stylesheet" href="assets/fredoka-embed.css">
  <link rel="stylesheet" href="assets/countdown.css">

  <p class="sortie__eyebrow">Google Play · öffentliche Veröffentlichung</p>
  <p class="sortie__titre">🎉 Seit dem 28. September 2026 für alle verfügbar</p>
  <p class="sortie__date">
    Die Tastatur wird wie jede andere App über Google Play installiert, ohne
    Umweg über einen Test.
  </p>

  <ol class="sortie__etapes" aria-label="Veröffentlichung bei Google Play, abgeschlossen">
    <li class="fait">Auswahl der Länder und Regionen</li>
    <li class="fait">Erstellung der Version</li>
    <li class="fait">Vorschau und Bestätigung der Version</li>
    <li class="fait">Übermittlung der Version an Google zur Prüfung</li>
    <li class="fait">
      <span class="sortie__etape-titre">Veröffentlichung bei Google Play</span>
      <p class="sortie__pied">
        Erledigt:
        <a href="https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&amp;hl=de&amp;referrer=utm_source%3Dsite%26utm_medium%3Daccueil-de%26utm_campaign%3Dsortie">Seite bei Google Play öffnen</a>.
      </p>
    </li>
  </ol>
</div>

<details>
  <summary>Ohne Google Play installieren</summary>
  <p>Das geht, indem Sie die Datei von Hand installieren:
  <a href="#ohne-google-play-installieren">so geht's</a>.
  Android 7.0 oder neuer · etwa 7 MB · das Getippte verlässt das Handy nicht.</p>
</details>

### Nach der Installation: Was passiert?

1. **Die App öffnet sich** und begrüßt Sie.
2. **Sie führt Sie Schritt für Schritt**, um die Tastatur zu aktivieren und sie
   dann als Tastatur Ihres Handys auszuwählen. Jeder Schritt wird abgehakt,
   sobald er erledigt ist.
3. **Sie probieren sie gleich aus**, in einem Feld, das dafür vorgesehen ist,
   bevor Sie sie in Ihren Nachrichten benutzen.

Die App spricht Deutsch, Französisch, Englisch, Portugiesisch oder
Luxemburgisch: Wählen Sie Ihre Sprache ganz unten in den
Tastatureinstellungen, auch wenn Ihr Handy auf eine andere eingestellt ist.

<div style="display:flex;justify-content:center;margin:24px 0;">
  <figure style="margin:0;max-width:260px;text-align:center;">
    <img src="Screenshots/lux_onboarding.png" style="width:100%;border-radius:6px;"
         alt="Einrichtung der App: abgehakte Schritte und ein Feld zum Ausprobieren der Tastatur">
    <figcaption>Die drei geführten Schritte in der App (auf Französisch)</figcaption>
  </figure>
</div>

## Im Vergleich mit anderen Tastaturen

Luxemburgisch fehlt bei keiner der großen Tastaturen: Gboard, SwiftKey und die
Samsung-Tastatur bieten es alle drei an, in den Apps selbst überprüft. Aber
keine ist dafür **gebaut**: Bei Samsung ist `lb` eine von 691 Sprachen im
Katalog, bedient mit dem generischen QWERTZ und ohne veröffentlichtes
Wörterbuch. Und die freien Tastaturen, die ein luxemburgisches Wörterbuch
annehmen, stützen sich auf eine seit 2013 eingefrorene Wortliste, ohne
Vorhersage des nächsten Wortes.

<div class="table-scroll" markdown="1">

| | **De Lëtzebuerger Clavier** | Gboard | Samsung-Tastatur | SwiftKey | HeliBoard | AnySoftKeyboard |
|---|---|---|---|---|---|---|
| Luxemburgisch verfügbar | **Ja** | Ja, in der App überprüft | Ja, auf dem S24 Ultra überprüft | Ja, offizielle Microsoft-Liste | Ja, Wörterbuch nachzuladen | Ja, separates Paket |
| Für Luxemburgisch entwickelt | **Ja**, das ist ihr einziger Zweck | Eine Sprache unter 100+ | Eine Sprache unter 691 | Eine Sprache unter 700+ | Wörterbuch nachzuladen | Separates Paket zu installieren |
| Eigenes Layout für die Sprache | **Ja**, QWERTZ mit `é` `ä` `ë` als volle Tasten | Ja, `é` `ä` `ë` als volle Tasten | Nein, generisches QWERTZ | — | — | — |
| Luxemburgisches Wörterbuch | **123.297 Formen**, Korpus 2026 + LOD | Nicht angegeben | Nicht angegeben | Nicht angegeben | 71.255 Wörter, seit 2013 eingefroren | Nicht angegeben |
| Vorhersage des nächsten Wortes | **Ja**, 27.746 Kontexte | Ja | Ja | Ja | Nein, auf Luxemburgisch | Einfach |
| Vorhersage, gemessen auf einem Galaxy A21s | 20,2 % richtige Wörter unter den 3 | 13,4 % | 17,7 % | — | — | — |
| Zwei Sprachen ohne Einstellung | **Ja**, zwei Zeilen `LB` und `FR` gleichzeitig | Bis zu 3 Sprachen, zu aktivieren | Mehrere Sprachen, zu aktivieren | Bis zu 5 Sprachen, zu aktivieren | 1 Zweitsprache, zu aktivieren | — |
| Verzeiht Tippfehler | **Ja** | Ja | Ja | Ja | Ja | Ja |
| Schreiben ohne diakritische Zeichen | **Ja** | — | — | — | — | — |
| System-Rechtschreibprüfung (lb) | **Ja** | Ja | In der Tastatur | — | Nein | Nein |
| Internetzugriff | **Nur für das Diktat**, das Tippen bleibt auf dem Handy | Ja | Ja | Ja | Nein | Nein |
| Offener Quellcode | **Ja**, MIT | Nein | Nein | Nein | Ja | Ja |
| Spiele und Fortschritt | **Ja**, 9 Spiele, 8 Stufen | Nein | Nein | Nein | Nein | Nein |
| Wischen zum Schreiben | Nein | Ja | Ja | Ja | Bibliothek nachzuladen | Gesten |
| Sprachdiktat auf Luxemburgisch | **Ja**, über LuxASR (Universität Luxemburg), mit Verbindung | Nein | Nein | Nein | Nein | Nein |
| Dunkles Design | **Ja** | Ja | Ja | Ja | Ja | Ja |

</div>

<p class="note">„—“: nicht überprüft. Zahlen erhoben im August 2026; Spalte
Samsung im September 2026 im Sprachkatalog der Samsung-Tastatur erhoben, wie sie
auf dem Galaxy S24 Ultra ausgeliefert wird (One UI 7, Build
<code>S928BXXS4BYEC</code>); das luxemburgische Wörterbuch der freien
Tastaturen stammt aus dem
<a href="https://codeberg.org/Helium314/aosp-dictionaries">AOSP-Wörterbuch-Repository</a>.
Die Zeile „Vorhersage, gemessen“ stammt aus Tipptests auf einem Galaxy A21s
(unsere Tastatur und Samsung am 8. September 2026, Gboard 18.2.4 am 20.): 322
Wortgrenzen in Sätzen aus dem ZLS-Korpus, wobei das nächste Wort unter den drei
angezeigten Vorschlägen stehen muss, bevor auch nur einer seiner Buchstaben
getippt wurde. Der Abstand zur Samsung-Tastatur ist statistisch nicht
signifikant: Bei der reinen Vorhersage liegen beide gleichauf, und Gboard
schneidet schlechter ab als beide. Methode, Rohdaten und Grenzen im
<a href="comparatif.html#les-trois-claviers-mesurés-sur-le-même-galaxy">Vergleich</a> (auf Französisch).</p>

Die Tastatur von Apple steht nicht in dieser Tabelle, weil sie Luxemburgisch
noch nicht anbietet: siehe den
[ausführlichen Vergleich mit Gboard und Apple](comparatif.html) (auf
Französisch).

**Was sie noch nicht kann.** Kein Wischen zum Schreiben, kein Diktat ohne
Verbindung und kein deutsches Wörterbuch neben dem französischen. Diese Lücken
sind real und bekannt; sie stehen ganz oben auf der Liste.

## Woher die Vorschläge kommen

Wörterbuch und N-Gramme werden aus zwei offenen Datensätzen erzeugt:
[LuxAlign](https://huggingface.co/datasets/fredxlpy/LuxAlign), 180.342
Pressesätze, die den Wortschatz liefern, und
[LETZ](https://huggingface.co/datasets/fredxlpy/LETZ), die Beispielsätze des
*Lëtzebuerger Online Dictionnaire*, die einzige Quelle der Alltagssprache.

Die Verarbeitung läuft bei jeder Veröffentlichung neu, sodass die Vorschläge dem
tatsächlichen Sprachgebrauch folgen statt einer eingefrorenen Liste. Einzelheiten
zu Korpora, Messungen und Quellenangaben auf der
[Korpus-Seite](corpus.html) (auf Französisch).

## Ohne Google Play installieren

Wenn Sie Google Play lieber nicht nutzen möchten, lässt sich die
Installationsdatei (die „APK“) von Hand installieren.

<div style="display:flex;justify-content:center;align-items:center;gap:28px;
            flex-wrap:wrap;margin:24px 0;">
  <a href="https://github.com/famibelle/LuxKeyb/releases/latest/download/LetzebuergeschClavier-latest.apk"
     class="btn">📲 Neueste APK herunterladen</a>
  <figure style="margin:0;text-align:center;">
    <a href="https://github.com/famibelle/LuxKeyb/releases/latest/download/LetzebuergeschClavier-latest.apk">
      <img src="assets/qr-luxkeyb-apk.png"
           alt="QR-Code, der die APK der neuesten Version von de Lëtzebuerger Clavier direkt herunterlädt"
           width="150" height="150"
           style="display:block;width:150px;height:150px;background:#fff;
                  border-radius:8px;padding:6px;box-sizing:border-box;">
    </a>
    <figcaption>
      Scannen: Der Download startet
    </figcaption>
  </figure>
</div>

1. Laden Sie die Datei über die Schaltfläche oder den QR-Code oben herunter: In
   beiden Fällen startet der Download sofort. Alle Versionen bleiben auf der
   [Release-Seite](https://github.com/famibelle/LuxKeyb/releases) aufgelistet.
2. Erlauben Sie die Installation aus dieser Quelle, falls Android danach fragt.
3. Öffnen Sie die App: Sie führt Sie wie oben beschrieben.

Auch hier zeigt Android eine allgemeine Warnung an, die bei **jeder** Tastatur
erscheint, über das mögliche Erfassen dessen, was Sie tippen. Das ist normal,
und die Anleitung in der App, unten im Tab Haut, erklärt, warum diese Tastatur
nichts irgendwohin senden kann.

## Mitmachen

Der Code liegt auf [GitHub](https://github.com/famibelle/LuxKeyb) unter der
MIT-Lizenz.

Ein Wort fehlt, ein Vorschlag liegt daneben, eine Taste stört? Eröffnen Sie ein
[Issue](https://github.com/famibelle/LuxKeyb/issues) oder nutzen Sie das
[Rückmeldeformular](feedbacks_form.html). Das Wörterbuch wird vor allem durch
diese Hinweise besser.

<div class="inscription-lettre" lang="de"><noscript><p><a href="https://59665626.sibforms.com/v2/serve/MUIFALrEewAgsgtfo-dwb_9JQPAch_GA_70rnty6I5FXP1G8XZkCKnFCXg2jgbkS3kMxU71nj9W0CD8pnV7LMwFctUPH42j0f48L7aRdz58oUqOC19FIoqG05SL6y2RPcSddU_pNkSYPkjZOEjbUowpBz8TWutOi3x84W_0KjrMg3YZPWlc-_HEFW8y9bUJagnxca5aTIfl63dqXAw==">Newsletter abonnieren</a></p></noscript></div>
<script defer src="assets/inscription-lettre.js"></script>

---

## Mehr erfahren

<p class="liens-secondaires">
  <a href="nouveautes-de.html">🎁 Neuigkeiten</a> ·
  <a href="labs.html">🔬 Labs</a> (FR) ·
  <a href="ambassadeurs.html">📣 Botschafter</a> (FR) ·
  <a href="supports-communication.html">🖨️ Plakate und Flyer</a> (FR) ·
  <a href="privacy/privacy-policy.html">🔒 Datenschutz</a> (FR) ·
  <a href="feedbacks_form.html">💬 Schreiben Sie uns</a> ·
  <a href="https://github.com/famibelle/LuxKeyb">💻 GitHub</a>
</p>

---

<p align="center" class="note">Android und Google Play sind Marken von Google
LLC; diese App wird von Google weder herausgegeben noch unterstützt.</p>

<p class="devise">Mir wëlle bleiwe wat mir sinn.</p>

<p class="devise-note">„Wir wollen bleiben, was wir sind.“<br>
Dem schließen Sie sich an, wenn Sie sie installieren.</p>

<p align="center"><em>Mit ❤️ in Luxemburg gemacht</em></p>
