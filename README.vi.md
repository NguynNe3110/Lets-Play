# Let’s Play

Ứng dụng Android Kotlin để lên kế hoạch đi chơi, chia chi phí và lưu khoảnh khắc. Đây là project đích chuyển từ Flutter sang Kotlin/Compose, được fork từ [Kotlin-multi-module](https://github.com/NguynNe3110/Kotlin-multi-module).

[English](README.md) · [Yêu cầu chuyển đổi](docs/requirements/2026-12-07-flutter-to-kotlin-migration.md) · [Tài liệu sản phẩm](docs/README.md) · [Đóng góp](CONTRIBUTING.md)

## Hiện trạng

LetsPlay đã có màn hình chính với các tab và quy tắc nghiệp vụ cho kế hoạch đi chơi và chia chi phí. Code kế thừa gồm ví dụ Todo/Users và [luồng REST mẫu cho đăng nhập và sản phẩm](docs/architecture.md#composition-chuyên-trách-di-app-vẫn-có-bindings-cấp-ứng-dụng). Tích hợp backend LetsPlay được theo dõi trong [yêu cầu chuyển đổi](docs/requirements/2026-12-07-flutter-to-kotlin-migration.md).

## Cấu hình project

- Tên Gradle project: `LetsPlay`; tên app: **Let’s Play** ở cả tiếng Anh và tiếng Việt.
- Namespace app và tiền tố package Kotlin: `com.uzuu.letplay`.
- Namespace resources: `com.uzuu.letplay.resources`.
- Source và test dùng thư mục `com/uzuu/letplay`; giữ hạ tầng chung như `BaseViewModel` để tái sử dụng.

| Variant | Application ID |
| --- | --- |
| `devDebug` | `com.uzuu.letplay.dev.debug` |
| `devRelease` | `com.uzuu.letplay.dev` |
| `prodDebug` | `com.uzuu.letplay.debug` |
| `prodRelease` | `com.uzuu.letplay` |

Dùng `devDebug` khi phát triển. Trước khi phát hành bản cập nhật đè app đã có, cần đối chiếu application ID, signing, version và chuyển dữ liệu với bản nguồn thực tế.

## Bắt đầu

Dùng **JDK 21** chạy Gradle; bytecode Java/Kotlin target 17. Cài Android SDK **34**, Build Tools **35.0.0**; thiết bị cần API **24** trở lên. Project dùng Gradle **8.14.3**, AGP **8.8.2**, Kotlin **2.0.21**. Xem [version catalog](gradle/libs.versions.toml).

```bash
git clone https://github.com/NguynNe3110/Lets-Play.git
cd Lets-Play
```

Mở thư mục gốc trong Android Studio, chọn Gradle JDK 21 rồi sync. Đường dẫn SDK/JDK theo máy chỉ lưu trong cấu hình local. Chọn cấu hình chạy `app` và build variant `devDebug`.

```powershell
.\gradlew.bat verifyModuleBoundaries :app:assembleDevDebug
```

Trên macOS/Linux dùng `./gradlew`. APK: `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.

## Kiến trúc

Dự án có sáu module gồm `app` (Compose, điều hướng, session và cấu hình runtime), `composition` (Hilt wiring cho network, repository và use case), `domain` (contract và use case nghiệp vụ), `data` (API, DTO và repository), `shared` (lỗi, kết quả và tiện ích coroutine), `resources` (theme, màu và chuỗi).

`app → composition/domain/shared/resources`; `composition → data/domain/shared`; `data → domain/shared`; `domain → shared`. Xem [kiến trúc và DI](docs/architecture.md) để biết ownership và ranh giới source.

## API và phát hành

Truyền `DEV_API_BASE_URL` / `PROD_API_BASE_URL` qua Gradle property hoặc biến môi trường. Giá trị mặc định hiện vẫn là JSONPlaceholder cho màn Users mẫu. Chỉ đổi URL chưa tạo ra tích hợp API LetsPlay.

Kiểm tra prodRelease hiện chặn endpoint demo nếu chưa cho phép rõ ràng bản demo. Bản phát hành thật cần tích hợp backend sản phẩm và cấu hình release/signing. Việc đổi package không đăng ký project Firebase hoặc tạo credential production.

## Kiểm tra

```powershell
.\gradlew.bat qualityCheck
```

Xem [testing](docs/testing.md) để biết từng gate, report và giới hạn kiểm chứng. CI chạy bảy job độc lập: format, Detekt, kiến trúc source/ranh giới module, unit test, Android lint, build hai APK debug và kiểm tra convention plugin. Dùng `.\gradlew.bat spotlessApply` để áp format Kotlin/Gradle trước khi kiểm tra.

## License và nguồn gốc

Giữ [MIT license notice](LICENSE) cùng mã tái sử dụng. Các sơ đồ/tài liệu kiến trúc kế thừa từ Kotlin-multi-module mô tả hạ tầng base. Yêu cầu Flutter, snapshot bằng chứng React Native và prototype HTML là tham chiếu cho chuyển đổi; bắt đầu tại [docs/README.md](docs/README.md).
