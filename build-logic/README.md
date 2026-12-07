# Quality tooling của Let's Play

Nguồn: `kotlin_mvvm_base` commit `597e88c`; chuyển sang package `com.uzuu.letplay.buildlogic` và điều chỉnh theo graph năm module của Let's Play. Đây là included Gradle build, không phải module runtime.

## Thành phần

- `base.quality`: áp Spotless/ktlint, Detekt và chính sách Android lint; tạo bảy entry point và `qualityCheck`.
- `base.module-boundaries`: snapshot dependency của mọi configuration sau project configuration, gồm lazy/test/compile-only buckets; nối kiểm tra vào `check` của module.
- [VerifyModuleBoundaries](src/main/kotlin/com/uzuu/letplay/buildlogic/VerifyModuleBoundaries.kt): graph runtime được cho phép.
- [ArchitectureTest](src/test/kotlin/com/uzuu/letplay/buildlogic/architecture/ArchitectureTest.kt): 15 source contracts bằng Konsist.
- [ModuleBoundariesPluginTest](src/test/kotlin/com/uzuu/letplay/buildlogic/ModuleBoundariesPluginTest.kt): TestKit chạy Gradle fixture để kiểm legal/illegal graph, lazy buckets, module mới và đường vào module `check`.
- [detekt.yml](config/detekt.yml), [editorconfig](../.editorconfig), [version catalog](../gradle/libs.versions.toml): cấu hình và phiên bản tập trung.

## Điều chỉnh so với base sáu module

Graph hiện tại: `app → domain/data/shared/resources`, `data → domain/shared`, `domain → shared`; shared/resources không phụ thuộc module khác. Hilt/network wiring và DI graph tests vẫn thuộc package `com.uzuu.letplay.di` trong app. Chỉ vùng wiring này được dùng data/network SDK trong app; presentation không được import data/network hoặc app/di. Không thêm composition vào graph, aggregate tasks hay fixture khi project chưa có module đó.

Khi thêm module hoặc đổi kiến trúc, cập nhật cả graph plugin, source contracts, source input list và fixture TestKit. Không nới rule để che một dependency vô tình.

`architectureTest` khai báo Kotlin source của các source set hiện có trong năm module làm Gradle inputs. Sửa source phải làm task chạy lại. Rule package/import/test-reference là kiểm tra tĩnh, không thay Kotlin type checking, coverage hành vi hoặc device tests.

Với app Android, lint analysis được sắp sau các task Kapt đang có trong task graph để tránh đọc stub đang được tạo lại. `gradle.properties` còn cấu hình lint process riêng cho lỗi giữ JAR trên Windows; không tắt detector hoặc test/dependency analysis. Chi tiết và nguồn tham chiếu nằm trong tài liệu testing.

## Lệnh từ gốc repo

```powershell
.\gradlew.bat spotlessApply
.\gradlew.bat qualityCheck
```

Chạy riêng `architectureCheck` cho source + graph, `buildLogicCheck` cho TestKit + strict plugin validation. Chạy `check` bên trong included build sẽ chạy cả hai suite test của build-logic. Reports nằm trong `build-logic/build/reports/` và bị Git ignore.

Các gate và kết quả thực tế được ghi tại [docs/testing.md](../docs/testing.md). Không tắt rule, thêm baseline hoặc đánh dấu runtime/cloud đã kiểm chứng chỉ vì quality gate pass.
