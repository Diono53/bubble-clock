# Bubble Clock

Renderer jam lockscreen bergaya bubble (font Inflate), digambar dari screenshot:
jam 24 jam dengan angka bertumpuk dua baris, outline dua lapis, dan bintang kilau.
Tanggal ditampilkan di kiri atas dengan format locale perangkat.

## Struktur

- `app/`: aplikasi Compose yang menampilkan `BubbleClockFace`. Bisa dibuild di GitHub Actions.
- `app/src/main/java/com/example/bubbleclock/BubbleClockFace.kt`: seluruh tampilan jam. Warna dan ukuran ada di konstanta atas file.
- `app/src/main/res/font/inflate.ttf`: font Inflate VF, diambil dari APK inflate (lisensi SIL OFL, cek di Google Fonts).
- `Android.bp`: definisi modul untuk build AOSP. Belum diuji.

## Build di GitHub

1. Buat repo baru, lalu push isi folder ini.
2. Buka tab **Actions**, pilih workflow **Build APK**.
3. Setelah selesai, unduh artifact `bubble-clock-debug` dari halaman run tersebut.

Atau jalankan lokal: `gradle assembleDebug` (butuh JDK 17 dan Android SDK).

## Yang belum ada: jam lockscreen sungguhan

APK ini hanya aplikasi biasa yang menampilkan jam. Agar muncul sebagai pilihan jam di lockscreen SystemUI,
perlu plugin/clock provider yang mengikuti API internal SystemUI, yaitu `BaseClockProvider`, `ClockDesign`,
dan `plugins.keyguard.*`. API itu hanya ada di source AOSP, dan berubah antarversi.

## Integrasi AOSP (langkah berikutnya)

1. Pastikan source AOSP yang dipakai sama versinya dengan build Android 17 kamu.
2. Cari definisi clock yang ada, misalnya: `grep -rl "BaseClockProvider" packages/`.
3. Tulis adapter yang mengubah `BubbleClockFace` menjadi `ClockDesign` (atau gunakan `ClockFace` Compose yang disediakan SystemUI).
4. Pasang modul sebagai privileged/system app dan daftarkan di `PRODUCT_PACKAGES`.

Catatan: kode di repo ini tidak dikompilasi terhadap source AOSP. Modul `Android.bp` dan adapter perlu diuji di tree kamu.
