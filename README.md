# LaporKita

Aplikasi Integrasi Pengaduan Masyarakat dan Layanan Publik Berbasis Android (wilayah DKJ).
Dibuat oleh Ridho Adi Putra, Java native, dibangun di Termux tanpa Android Studio.

## Fitur
Laporan foto/video bercap waktu + GPS, pengarah instansi (kata kunci), kirim via telepon/WhatsApp/email/Instagram,
direktori darurat, provider internet (data APJATEL), cuaca BMKG + notifikasi, kabar kejadian Jakarta (Google News),
bencana nasional, lalu lintas, dan dashboard developer (tekan lama banner, PIN contoh 1234, wajib diganti).

## Build (Termux)
    termux-setup-storage
    bash build.sh

## Catatan
- Data laporan tersimpan di perangkat; belum ada server pusat.
- Kontak instansi perlu diverifikasi berkala. Dokumentasi lengkap: docs/.
- Foto beranda tidak disertakan; tambahkan sendiri ke res/drawable-nodpi/foto1.jpg.
