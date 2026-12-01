# Aurora Inspect (Fabric, Minecraft 26.3)
## Build lewat GitHub (tanpa install apa-apa)
1. Buat repository baru di github.com.
2. Upload SEMUA isi folder ini, termasuk folder `.github` dan `gradle`.
3. Buka tab Actions, tunggu job "build", lalu download "Artifacts".
4. Ambil aurora-inspect-1.0.0.jar (bukan yang -sources).
## Build di PC
Install JDK 25, lalu di folder ini jalankan `gradlew.bat build`. Hasil ada di build/libs.
## Pasang
Taruh jar + Fabric API di folder mods. Pegang netherite sword, tekan V.
