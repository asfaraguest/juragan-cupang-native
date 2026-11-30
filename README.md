# Juragan Cupang 3D (Native Android)

Rewrite full-native **Juragan Cupang 3D (v1.0.8)** menggunakan **Kotlin + Jetpack Compose + OpenGL ES 3.0 + AudioTrack PCM Synth** (tanpa WebView).

## Fitur Utama
- **Renderer 2.5D OpenGL ES 3.0**: Mesh depth-mapped cel-shaded (`88x66` relief dari peta kedalaman), shader GLSL air ketapang, caustics dasar pasir, driftwood Catmull-Rom, tanaman aquascape, gelembung, sirip dada/insang flare, & raycast picking.
- **50 Spesies Betta Dunia & Lab Mutasi Genetika**: Pewarisan lokus Mendel (`Bl`, `Ct`, `dt`, `kcnj15`, `ca`, `nr`, `pe`, `Mb`), SpriteMutator native (`Bitmap`), serta 7 varian Fiksi Ilmiah ultra-langka.
- **Simulasi & Biosekuriti Lengkap**: Rak Soliter (6–12 slot), Aquascape, Tank Pemijahan (kaca pengenalan, bubble nest, pelukan pijah, pengeraman telur, burayak), Kios Etalase VN NPC, 4 patogen & obat karantina.
- **Grade IBC S/S+ & Arena Kontes IBCA**: Evaluasi 4 pilar IBC, 5 divisi lomba, kelas Lokal/Nasional/Dunia.
- **Ekspedisi Habitat 2-Tahap**: Perjalanan perahu & kolam potong interaktif 60fps.
- **Audio Prosedural Offline**: 9 tema BGM polifonik + 4 SFX disintesis langsung via `AudioTrack` (`44.1kHz`).

## Build & Test
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```
