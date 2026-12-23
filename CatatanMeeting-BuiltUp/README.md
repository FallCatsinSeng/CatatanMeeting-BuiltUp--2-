# Catatan Meeting

Aplikasi Android native untuk mencatat hasil rapat (meeting notes).

## Stack
- Java
- XML Layout + Material Design 3
- Room Database
- ViewModel + LiveData + MediatorLiveData
- AlarmManager (reminder)
- PdfDocument (export PDF)
- Gson (TypeConverter ActionItem)

## Fitur
- Tambah / Edit / Hapus meeting
- Judul, tanggal & jam, peserta, poin pembahasan, status
- Action item yang bisa dicentang (persist langsung)
- Cari berdasarkan judul, peserta, atau catatan
- Filter status (Semua / Akan Datang / Selesai / Ditunda)
- Warna status berbeda di list
- **Pengingat / Notifikasi** sebelum meeting (5 / 15 / 30 / 60 / 120 menit)
- **Export PDF** catatan meeting
- Share teks meeting
- Data tersimpan lokal (Room)

## APK demo untuk dosen

1. Buat kunci khusus demo di https://openrouter.ai/keys. Siapa pun yang punya APK ini dapat mengambil kunci dan menggunakan kuota akun. Cabut kunci sesudah demo.
2. Di folder yang berisi settings.gradle, salin .env.example menjadi .env jika belum ada. Isi baris `OPENROUTER_API_KEY=` dengan kunci setelah tanda sama dengan. Simpan lalu jalankan `.\buat-apk-dosen.bat` di Windows. Jangan unggah .env ke GitHub.
3. Setelah build berhasil, gunakan `CatatanMeeting-Dosen.apk` di folder utama proyek. APK debug ini menyertakan kunci. Jangan unggah APK ke GitHub. File hasil build sementara di app/build/dosen juga dapat berisi kunci.
4. Di HP dosen, simpan rapat yang memiliki Poin Pembahasan. Buka Detail Meeting lalu ketuk **Ringkas dengan AI**. Internet diperlukan. Menu Kunci AI tidak ditampilkan pada versi ini.
5. Jika kunci dicabut, buat ulang APK dengan kunci baru. Skrip menjalankan tes unit dan tidak menguji validitas kunci ke OpenRouter.

Semua build debug, termasuk pc.bat dan jalankan.bat, menyertakan kunci jika .env diisi. Jika kosong, versi biasa meminta kunci di perangkat dan build dosen dihentikan. Build release tidak menyertakan kunci. Setelah mengubah .env, build ulang dan pasang APK baru.

## Jalankan dari PowerShell di Windows

Buka folder yang berisi gradlew.bat. Gunakan JDK 17 (JAVA_HOME), Android SDK (ANDROID_HOME), platform 34, Build Tools 34.0.0 dan Platform Tools. Gradle Wrapper tersedia di proyek.

- `.\pc.bat` membuat emulator CatatanPC saat pertama dipakai, lalu membuka emulator, membangun, memasang dan menjalankan aplikasi. Perlu Android Emulator, Command-line Tools latest, virtualisasi serta system image android-36 Google Play x86_64. Data emulator ada di .avd, gunakan folder proyek yang sama untuk menjalankan kembali.
- `.\jalankan.bat` memakai HP dengan USB debugging atau emulator yang sudah aktif.
- `.\jalankan.bat build` hanya menguji dan menghasilkan APK debug.

## Cara membuka di Android Studio

1. Ekstrak file ZIP
2. Buka Android Studio → **File → Open** → pilih folder yang berisi `settings.gradle`. Pilih JDK 17 untuk Gradle
3. Tunggu Gradle Sync selesai
4. Jalankan di emulator atau device (tombol Run ▶)
5. Saat pertama buka Form, izinkan permission notifikasi jika diminta

## Catatan teknis
- minSdk 24, targetSdk 34, Java 17
- Database version 2 (fallbackToDestructiveMigration) — data lama akan terhapus saat upgrade
- Reminder memakai `AlarmManager.setExactAndAllowWhileIdle`
- PDF dibuat dengan `android.graphics.pdf.PdfDocument` (tanpa library eksternal)
- File PDF di-share via FileProvider

## Ringkasan AI dengan OpenRouter

1. Buat API key pribadi di https://openrouter.ai/keys. Jangan unggah kunci ke GitHub.
2. Buat meeting, isi Poin Pembahasan dan simpan. Contoh untuk demo — Tim menyepakati peluncuran hari Jumat. Rina menguji aplikasi sebelum Kamis. Dodi menyiapkan video demo.
3. Buka detail meeting, pilih **Ringkas dengan AI**, masukkan kunci sekali dan tekan **Simpan & kirim**. Selanjutnya cukup tekan **Ringkas dengan AI**.
4. Periksa ringkasan, keputusan dan tindak lanjut. Pilih **Salin ringkasan** sebelum meninggalkan halaman jika ingin menyimpan hasilnya.

Fitur ini membutuhkan internet dan memakai model gratis melalui `openrouter/free`. Ketersediaan dan batas permintaan mengikuti OpenRouter. Hanya isi Poin Pembahasan yang dikirim sebagai data rapat. Gunakan catatan contoh tanpa data rahasia. Kunci disimpan terenkripsi dengan Android Keystore di perangkat tersebut. Ganti atau hapus melalui menu ⋮ → Kunci AI di Detail Meeting. Hasil bersifat sementara dan tidak mengubah catatan, PDF atau daftar tugas.

## Permission yang diminta
- `INTERNET` untuk ringkasan AI
- `POST_NOTIFICATIONS` (Android 13+)
- `SCHEDULE_EXACT_ALARM`
