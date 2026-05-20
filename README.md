# 📱 Antigravity Remote Control Suite

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue.svg?style=flat&logo=android)](https://developer.android.com/jetpack/compose)
[![Node.js](https://img.shields.io/badge/Node.js-18%2B-green.svg?style=flat&logo=node.js)](https://nodejs.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Antigravity Remote Control, macOS/Linux host sisteminizi uzaktan izlemenizi, yönetmenizi ve aktif **Google Antigravity AI** asistan oturumlarını mobil cihazınız üzerinden kontrol etmenizi sağlayan yüksek performanslı ve modern bir uzaktan kontrol aracıdır.

Bu paket, **Kotlin & Jetpack Compose** ile yazılmış modern bir Android uygulamasını ve host sistemde çalışan hafif bir **Node.js (Express & WebSocket)** köprü sunucusunu içerir.

---

## 🏗️ Sistem Mimarisi

Sistem, mobil istemcinin (Android) yerel ağ üzerindeki köprü sunucusu (Bridge Server) aracılığıyla host işletim sistemine ve Antigravity "Brain" oturum verilerine erişmesi prensibiyle çalışır.

```mermaid
graph TD
    subgraph Mobile Device (Android)
        App[Antigravity Mobile App]
    end
    subgraph Remote Host (macOS/Linux)
        Server[Bridge Server: Port 3000]
        Workspace[Workspace Folder]
        OS[Terminal & System CPU/RAM]
        BrainDir["~/.gemini/antigravity/brain/<session_id>/"]
    end
    App -- HTTP REST --> Server
    App -- WebSockets (Interactive Shell) --> Server
    Server -- File Operations --> Workspace
    Server -- OS execution & Metrics --> OS
    Server -- Auto-Discovers & Parses --> BrainDir
    BrainDir -- logs/transcript.jsonl --> ChatLog[Live Chat Telemetry]
    BrainDir -- task.md --> TaskList[Agent Tasks Checklist]
```

---

## 🌟 Öne Çıkan Özellikler

### 1. 🧠 Google Antigravity Canlı Telemetri ve Mesajlaşma (AI Agent)
* **Canlı Sohbet Günlüğü**: Google Antigravity asistanı ile gerçekleştirdiğiniz tüm konuşmaları kullanıcı (Electric Cyan) ve asistan (Cosmic Purple) renk vurgulu modern sohbet balonları ile canlı olarak izleyin.
* **Canlı Mesaj Gönderme (Live Message Injection)**: Mobil uygulama üzerinden asistan oturumuna doğrudan talimat gönderin. Köprü sunucusu, asistanın `transcript.jsonl` dosyasını otomatik olarak parse ederek mesajınızı güvenli bir şekilde oturum geçmişine ekler ve asistan tarafından anında işlenmesini sağlar.
* **Dinamik Görev Listesi**: Asistanın `task.md` kontrol listesini gerçek zamanlı olarak takip edin. Tamamlanan görevler yeşil onay işaretleriyle, aktif çalışan görevler ise dönen neon halkalar eşliğinde gösterilir.

### 📊 2. Sistem İzleme & Kontrol Paneli (Dashboard)
* **Gerçek Zamanlı Metrikler**: İşlemci (CPU), Bellek (RAM) ve Depolama (Disk) kullanım oranlarını neon renkli halka grafiklerle anlık izleyin.
* **Ajan Durum Yönetimi**: Asistan durumunu (`Idle`, `Thinking`, `Coding`, `Running Tests`, `Error`) mobil cihazdan manuel olarak güncelleyin veya sunucuyu uzaktan güvenli bir şekilde kapatın.

### 🐚 3. WebSocket Etkileşimli Terminal (Remote Shell)
* WebSocket protokolü üzerinden host makinenin varsayılan kabuğuna (`zsh` veya `sh`) doğrudan bağlanın.
* Mobil klavye üzerinden girilen komutları standart girdi/çıktı (stdin/stdout) akışlarıyla tam etkileşimli olarak çalıştırın.

### 📂 4. Dosya Gezgini & Kod Editörü (Workspace Explorer)
* Proje dizinini hiyerarşik bir ağaç yapısında tarayın.
* Dilediğiniz metin veya kod dosyasını mobil cihazınızda açarak tam ekran kod editörüyle düzenleyin ve değişiklikleri host makineye anında kaydedin.

---

## 🚀 Hızlı Başlangıç

### 1. Köprü Sunucusunu (Bridge Server) Çalıştırın

Host makinenizde `server` klasörüne gidin, bağımlılıkları yükleyin ve sunucuyu başlatın:

```bash
cd server
npm install
npm start
```
*Sunucu varsayılan olarak `3000` portundan yayına başlayacak ve konsola ağ adreslerini yazdıracaktır.*

### 2. Android Uygulamasını Açın ve Derleyin

1. **Android Studio**'yu açın.
2. **Open Project** seçeneği ile `android` klasörünü projeye dahil edin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Cihazınızı bağlayın veya emülatörü başlatarak uygulamayı çalıştırın.
5. Bağlantı ekranında bilgisayarınızın yerel IP adresini (örn: `192.168.1.2`) ve `3000` portunu yazarak **Connect** butonuna basın.

---

## 📂 Proje Yapısı

```text
AG-Mobile/
├── android/               # Jetpack Compose kullanan yerel Android Projesi
│   ├── app/
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/antigravity/control/
│   │       ├── data/      # Veri modelleri ve REST yanıt yapıları
│   │       ├── network/   # OkHttp İstemcisi ve WebSocket bağlantısı
│   │       └── ui/        # Material 3 Ekranları (Dashboard, Chat, Terminal vb.)
│   └── build.gradle.kts
├── server/                # Node.js Express ve WebSocket Köprü Sunucusu
│   ├── index.js           # Sistem metrikleri, terminal yönetimi ve dosya API'leri
│   └── package.json
└── .gitignore             # Git dışı bırakılacak dosyalar listesi
```

---

## 🛠️ Teknolojiler & Bağımlılıklar

- **Android / Kotlin**: 
  - Jetpack Compose (Modern Bildirimsel Arayüz Tasarımı)
  - Navigation Compose (Sekmeli Sayfalar Arası Geçiş)
  - OkHttp3 (Asenkron HTTP ve WebSocket İletişimi)
  - Gson (JSON Serileştirme/Serileştirmeden Çıkarma)
- **Node.js (Backend)**:
  - Express.js (REST API Katmanı)
  - ws (WebSocket Sunucusu)
  - systeminformation (CPU, RAM ve Disk Metrikleri)

---

## 🔒 Güvenlik Notu

Köprü sunucusu dosya yazma/okuma ve terminal kabuğu çalıştırma yetkilerine sahip olduğundan, yalnızca güvenli ve yerel ağlarda (Wi-Fi/VPN) çalıştırılması önerilir. Sunucu, dizin dışına çıkmayı (Directory Traversal) engelleyecek güvenlik kontrollerine sahiptir.

---

## 📄 Lisans

Bu proje **MIT Lisansı** altında lisanslanmıştır. Detaylar için [LICENSE](LICENSE) dosyasını inceleyebilirsiniz.
