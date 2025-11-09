# LanServe Mobile

Ứng dụng Android cho nền tảng LanServe - kết nối Freelancer và Khách hàng.

## Mô tả

LanServe Mobile là ứng dụng Android giúp kết nối freelancer với khách hàng, cho phép:
- Tìm kiếm và duyệt freelancer
- Đăng và quản lý dự án
- Giao tiếp qua tin nhắn
- Quản lý ví và thanh toán
- Quản lý hồ sơ cá nhân

## Công nghệ sử dụng

- **Language**: Java
- **Build Tool**: Gradle (Kotlin DSL)
- **UI Framework**: Material Components
- **Architecture**: MVVM
- **Networking**: Retrofit
- **Image Loading**: Glide

## Yêu cầu hệ thống

- Android Studio Hedgehog | 2023.1.1 hoặc mới hơn
- JDK 17 hoặc mới hơn
- Android SDK API 24+ (Android 7.0+)
- Gradle 8.9+

## Cài đặt

1. Clone repository:
```bash
git clone https://github.com/binz0209/LanServe-Mobile.git
cd LanServe-Mobile
```

2. Mở project trong Android Studio

3. Đồng bộ Gradle dependencies

4. Build và chạy ứng dụng

## Cấu trúc project

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/lanserve/
│   │   │   ├── activities/      # Activities
│   │   │   ├── adapters/         # RecyclerView Adapters
│   │   │   ├── api/              # API interfaces và Retrofit client
│   │   │   ├── models/           # Data models
│   │   │   └── utils/            # Utilities
│   │   ├── res/                  # Resources (layouts, drawables, values)
│   │   └── AndroidManifest.xml
│   └── test/                     # Unit tests
└── build.gradle.kts
```

## Tính năng

- ✅ Đăng nhập / Đăng ký
- ✅ Trang chủ với danh mục, freelancer nổi bật, dự án mới
- ✅ Duyệt và tìm kiếm dự án
- ✅ Quản lý dự án của tôi
- ✅ Tin nhắn và cuộc trò chuyện
- ✅ Quản lý ví và giao dịch
- ✅ Hồ sơ người dùng

## Build và Deploy

### Build Debug APK
```bash
./gradlew assembleDebug
```

### Build Release APK
```bash
./gradlew assembleRelease
```

APK sẽ được tạo tại: `app/build/outputs/apk/`

## License

Copyright © 2024 LanServe. All rights reserved.

