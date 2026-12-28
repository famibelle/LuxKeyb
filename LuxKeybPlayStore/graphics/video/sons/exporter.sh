#!/bin/bash
# Régénère les WAV à partir de carnet/Carillon.kt, sans SDK Android : les
# classes d'Android qu'il cite sont remplacées par des coquilles vides, seuls
# les calculs de son servent. Demande kotlinc (KOTLINC=chemin au besoin).
set -e
ici="$(cd "$(dirname "$0")" && pwd)"
racine="$(cd "$ici/../../../.." && pwd)"
t="$(mktemp -d)"; trap 'rm -rf "$t"' EXIT
cat > "$t/Media.kt" <<'K'
package android.media
class AudioManager { val ringerMode = 0; fun getStreamVolume(i: Int) = 0
  companion object { const val RINGER_MODE_NORMAL = 2; const val STREAM_MUSIC = 3; const val AUDIO_SESSION_ID_GENERATE = 0 } }
class AudioAttributes { class Builder { fun setUsage(i: Int) = this; fun setContentType(i: Int) = this; fun build() = AudioAttributes() }
  companion object { const val USAGE_GAME = 0; const val CONTENT_TYPE_SONIFICATION = 0 } }
class AudioFormat { class Builder { fun setSampleRate(i: Int) = this; fun setEncoding(i: Int) = this; fun setChannelMask(i: Int) = this; fun build() = AudioFormat() }
  companion object { const val ENCODING_PCM_16BIT = 0; const val CHANNEL_OUT_MONO = 0 } }
class AudioTrack(a: AudioAttributes, f: AudioFormat, n: Int, m: Int, s: Int) { fun write(p: ShortArray, a: Int, b: Int) = 0; fun play() {}; fun release() {}
  companion object { const val MODE_STATIC = 0 } }
K
cat > "$t/Os.kt" <<'K'
package android.os
class Looper { companion object { fun getMainLooper() = Looper() } }
class Handler(l: Looper) { fun postDelayed(r: () -> Unit, ms: Long) = true }
K
cat > "$t/Ctx.kt" <<'K'
package android.content
open class Context { fun getSystemService(s: String): Any? = null
  companion object { const val AUDIO_SERVICE = "audio" } }
K
printf 'package android.util\nobject Log { fun w(a: String, b: String, e: Throwable) = 0 }\n' > "$t/Log.kt"
printf 'package com.example.kreyolkeyboard.carnet\nenum class Rarete { COMMUN, PEU_COMMUN, RARE, TRES_RARE }\n' > "$t/Rarete.kt"
cp "$racine/android_keyboard/app/src/main/java/com/example/kreyolkeyboard/carnet/Carillon.kt" "$ici/ExporterSons.kt" "$t/"
"${KOTLINC:-kotlinc}" -nowarn "$t"/*.kt -include-runtime -d "$t/s.jar"
java -cp "$t/s.jar" com.example.kreyolkeyboard.carnet.ExporterSonsKt "$ici"
