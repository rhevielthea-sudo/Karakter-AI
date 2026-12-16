# Karakter AI — Android starter

MVP awal aplikasi Android untuk memilih foto, memberi nama/kepribadian karakter, dan melakukan chat melalui backend.

## Status implementasi
- UI Android Jetpack Compose.
- Pemilih foto dari galeri Android.
- Nama dan kepribadian karakter.
- Antarmuka chat dan pemanggilan endpoint backend.
- Backend FastAPI demo dengan endpoint `/health` dan `/chat`.

**Penting:** versi ini belum menghasilkan avatar fotorealistis baru dan balasan chat masih berupa respons demo. Foto saat ini ditampilkan sebagai referensi visual lokal. Untuk produksi, tambahkan layanan image-to-image/avatar generation dan model percakapan pada backend. Jangan menaruh API key di aplikasi Android.

## Menjalankan backend demo
```bash
cd backend
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```
Android Emulator mengakses komputer host melalui `http://10.0.2.2:8000`.
Untuk perangkat fisik, ubah `API_BASE` di `MainActivity.kt` ke alamat IP LAN komputer atau URL HTTPS server.

## Membuka Android
1. Buka folder ini di Android Studio (versi yang mendukung AGP 8.7.3).
2. Tunggu Gradle Sync.
3. Jalankan pada emulator atau perangkat Android.
4. Untuk membuat APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Endpoint chat
`POST /chat`
```json
{
  "character_name": "Alya",
  "personality": "Ramah dan santai",
  "message": "Apa kabar?"
}
```
Respons:
```json
{"reply":"..."}
```

## Tahap berikutnya untuk versi produksi
1. Tambahkan endpoint upload foto dengan validasi format/ukuran dan persetujuan pemilik foto.
2. Integrasikan image-to-image untuk membuat avatar realistis; hasil dan identitas visual perlu diuji.
3. Integrasikan model bahasa pada backend untuk percakapan kontekstual dan penyimpanan riwayat.
4. Tambahkan autentikasi, rate limit, moderasi, penghapusan foto, kebijakan privasi, dan HTTPS.
