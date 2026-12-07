# Kiểm thử và quality gates của Let's Play

Ngày cập nhật: 2026-12-07. Hạ tầng được chuyển từ `kotlin_mvvm_base` commit `597e88c`, chỉnh package và rule theo source Let's Play. Kết quả dưới đây thuộc project này, không lấy số pass của base làm kết quả tích hợp.

## Chạy kiểm tra như CI

Dùng JDK 21, Android SDK 34 và Build Tools 35.0.0. Wrapper hiện là Gradle 8.14.3, AGP 8.8.2, Kotlin 2.0.21; giữ bytecode target 17 và app minSdk 24.

```powershell
.\gradlew.bat qualityCheck
```

Thêm `--offline` khi dependency đã có trong cache. macOS/Linux dùng `./gradlew`. Áp format trước khi kiểm tra nếu cần:

```powershell
.\gradlew.bat spotlessApply
.\gradlew.bat qualityCheck
```

| Entry point | Nội dung |
| --- | --- |
| `spotlessCheck` | ktlint, imports, whitespace của Kotlin và Gradle scripts, gồm test/build logic |
| `detektCheck` | Phân tích source production/test/build logic, không có baseline che findings |
| `architectureCheck` | Konsist source contracts và dependency graph của mọi configuration |
| `unitTest` | JVM shared/domain/data, composition debug và app hai flavor debug |
| `lintCheck` | Android lint app devDebug/prodDebug, composition debug và resources, kiểm cả test sources/dependencies Android |
| `assembleCheck` | Hai APK devDebug/prodDebug và Hilt wiring sinh tự động |
| `buildLogicCheck` | Gradle TestKit và strict plugin validation |

`qualityCheck` phụ thuộc cả bảy gate; root `check` cũng gọi `qualityCheck`. [CI](../.github/workflows/ci.yml) chạy chúng thành bảy job độc lập, `fail-fast: false`, tải reports dù job fail. Cấu hình CI không chứng minh đã có remote run ở commit hiện tại.

Chạy hẹp theo module/class khi sửa hành vi, ví dụ:

```powershell
.\gradlew.bat :data:test --tests "com.uzuu.letplay.data.integration.rest.AuthInterceptorCancellationTest"
.\gradlew.bat :app:testDevDebugUnitTest --tests "com.uzuu.letplay.ui.users.UsersViewModelTest"
.\gradlew.bat :composition:testDebugUnitTest
```

## Điều chỉnh hạ tầng so với base

[build-logic](../build-logic/README.md) là included build chứa convention plugins, TestKit và Konsist; không phải module runtime. Version tập trung trong [catalog](../gradle/libs.versions.toml), format trong [editorconfig](../.editorconfig), Detekt trong [config](../build-logic/config/detekt.yml).

Let's Play hiện có **sáu module**: app/composition/domain/data/shared/resources. Graph: app → composition/domain/shared/resources, composition → data/domain/shared, data → domain/shared, domain → shared. Composition sở hữu Hilt wiring network/repository/usecase; app/di giữ config runtime và bindings cấp app. App production và test không import data/network SDK; production UI không import app/di hoặc composition. Xem [kiến trúc và DI](architecture.md).

Source hiện tại của [quality plugin](../build-logic/src/main/kotlin/com/uzuu/letplay/buildlogic/QualityConventionPlugin.kt), Konsist và fixture TestKit đã có composition. `unitTest` gọi `:composition:testDebugUnitTest`; `lintCheck` gọi `:composition:lintDebug`. Đây là đối chiếu cấu hình, không phải kết quả chạy lại. Policy logging theo variant vẫn chưa được áp dụng tại AppModule.

Konsist kiểm package/namespace/imports, JVM independence, presentation/ViewModel boundaries, structured concurrency/logging, wildcard imports, production/test isolation và sự hiện diện test cho ViewModel/use case. TestKit kiểm graph hợp lệ, cạnh test/compile-only/lazy bị cấm, module mới và enforcement qua module `check`.

Source của các source set trong sáu module là inputs của `architectureTest`. Kiểm tra tĩnh này không tương đương coverage hành vi, reflection/type analysis hoặc nghiệm thu sản phẩm. Khi đổi graph/module, cập nhật cả plugin, source contracts và fixture.

Trong lượt chuyển, đã sửa wildcard imports, backing property naming, bỏ thành phần không dùng và tách reducer kế hoạch thành handler nhỏ. Thân xử lý 12 action đã đối chiếu với snapshot trước refactor, giữ nguyên ngoài return cuối/format. Hai ca regression mới kiểm việc gỡ đề xuất chỉ dọn đúng vote/draft liên quan và chặn cả 12 action sau khi kết thúc phòng.

Các error-mapping boundaries có suppression cục bộ kèm lý do cho catch tổng quát; cancellation được tách và ném tiếp. Không tắt rule hoặc thêm baseline để bỏ qua lỗi. Format Kotlin/Gradle áp trên source hiện có nên diff gồm nhiều thay đổi thuần format.

## Lint và Kapt trên Windows

Đã gặp lỗi đọc generated stub khi chạy lint cùng Kapt, rồi lỗi detector JAR bị Gradle daemon giữ khóa khi clean. Convention plugin cho lint analysis chạy sau các task Kapt đã được lên lịch; `gradle.properties` đặt `android.experimental.runLintInProcess=false` để lint chạy process riêng. Cờ này là lựa chọn của AGP, xem [nguồn BooleanOption của Android](https://android.googlesource.com/platform/tools/base/+/mirror-goog-studio-main/build-system/gradle-core/src/main/java/com/android/build/gradle/options/BooleanOption.kt).

Không tắt detector, `checkTestSources`, `checkDependencies` hoặc `abortOnError`; `LintError` và `ObsoleteLintCustomCheck` vẫn là error. Với daemon cũ đang giữ JAR, cần giải phóng daemon đang idle trước clean; không xóa cache đang bị một build khác dùng. Lượt kiểm tra lại từ app output sạch dùng `--no-daemon` để process của lượt kiểm tra kết thúc sau build.

## Test hành vi lấy từ base

| Test mới | Số ca | Nội dung |
| --- | ---: | --- |
| [UsersViewModelTest](../app/src/test/java/com/uzuu/letplay/ui/users/UsersViewModelTest.kt) | 5 | Load, pagination guards, retry, refresh cancellation, error recovery |
| [AuthInterceptorCancellationTest](../data/src/test/java/com/uzuu/letplay/data/integration/rest/AuthInterceptorCancellationTest.kt) | 2 | Cancellation không xóa session/replay; giữ hợp đồng transport failure |
| [RepositoryLoggingPrivacyTest](../data/src/test/java/com/uzuu/letplay/data/integration/rest/RepositoryLoggingPrivacyTest.kt) | 3 | Không chuyển profile/credential/token/exception payload/query cá nhân vào log |
| [ConsoleLoggerTest](../shared/src/test/java/com/uzuu/letplay/shared/ConsoleLoggerTest.kt) | 2 | Giữ diagnostic và metadata được truyền vào; không in exception message/cause/stack trace |

[ViewModelCleanup](../app/src/test/java/com/uzuu/letplay/testing/ViewModelCleanup.kt) dùng public ViewModelProvider API cho test cleanup. Test nháp Todo save/restore qua Activity bằng Robolectric. Test navigation room/tab và domain rules riêng của Let's Play được giữ.

Ở giai đoạn nhập unit test, 5 ca mới đã fail trước sửa (1 cancellation, 3 repository privacy, 1 console privacy), rồi nhóm đích/suite đầy đủ pass sau sửa. Không thay endpoint/payload hoặc policy backend để làm test pass.

## Kết quả lịch sử sau chuyển quality tooling

Các số liệu bên dưới được giữ từ bản ghi nhập quality tooling theo graph năm module khi đó; chưa có suite composition trong bảng. Chúng không xác nhận trạng thái sáu module hoặc các thay đổi source mới trong workspace. Lượt sửa tài liệu kiến trúc này không chạy Gradle/test.

Bản ghi lịch sử báo **pass** từ app output sạch với:

```powershell
.\gradlew.bat --offline --no-daemon :app:clean qualityCheck --continue --console=plain
```

Kết quả: `BUILD SUCCESSFUL`, 197 task actionable (135 thực thi, 62 up-to-date), đủ bảy gate. Hai APK debug đã được tạo. Số ca đọc từ XML reports:

| Suite | Số ca | Fail / error / skipped |
| --- | ---: | --- |
| Domain | 80 | 0 / 0 / 0 |
| Data | 59 | 0 / 0 / 0 |
| Shared | 39 | 0 / 0 / 0 |
| App devDebug | 110 | 0 / 0 / 0 |
| App prodDebug | 110 | 0 / 0 / 0 |
| Architecture | 15 | 0 / 0 / 0 |
| Convention plugins/TestKit | 6 | 0 / 0 / 0 |

Tổng 419 lượt test, tương ứng 309 ca khi chỉ tính suite app một lần: 288 unit test và 21 test hạ tầng. Các task up-to-date tái sử dụng output hợp lệ theo Gradle; không coi đó là lần thực thi lại mọi assertion.

Detekt: 0 findings. Android lint: 0 error/fatal, 120 warnings cho mỗi app flavor; resources không có findings. Giữ warnings về dependency/SDK, resource/UI convention và các cảnh báo còn có trong report; không baseline chúng đi. Output còn warning kapt/Kotlin, Gradle deprecation, vị trí SDK Build Tools trên máy và tùy chọn lint process experimental.

Đã kiểm tra âm tính: thêm file UI tạm import data implementation làm `architectureCheck` chạy lại và fail đúng rule app/DI isolation. Xóa probe rồi chạy lại gate đạt; file probe không nằm trong bản bàn giao. TestKit cũng thực thi các fixture graph bị cấm, không chỉ kiểm tra task có tồn tại.

## Reports và giới hạn

| Output | Đường dẫn |
| --- | --- |
| Detekt | `build/reports/detekt/` |
| Architecture | `build-logic/build/reports/tests/architectureTest/` |
| TestKit | `build-logic/build/reports/tests/test/` |
| JVM tests | `<shared,domain,data>/build/reports/tests/test/` |
| App tests | `app/build/reports/tests/test<Dev,Prod>DebugUnitTest/` |
| Composition tests | `composition/build/reports/tests/testDebugUnitTest/` |
| Test counts | `<module>/build/test-results/<test-task>/TEST-*.xml` |
| Android lint | `<app,composition,resources>/build/reports/lint-results-*.{html,xml,sarif}` |
| APKs | `app/build/outputs/apk/<dev,prod>/debug/` |

Build outputs bị Git ignore. Khi báo số ca, chỉ tính suite app một lần nếu hai flavor cùng bộ test. Report/TestKit/source checks không chứng minh backend/cloud hoặc remote CI đã chạy.

Robolectric/MockWebServer dùng JVM và fixture giả; chưa xác nhận rendering/performance/camera trên thiết bị, live backend hoặc release/signing. Android lint không phân tích source JVM domain/data/shared như Android; các module này được Detekt, compiler, Konsist và unit test kiểm tra.

Chi tiết yêu cầu và nguồn: [bản ghi tích hợp](requirements/2026-12-07-tich-hop-test-tu-kotlin-base.md). Bản ghi tích hợp ban đầu dựa trên file đã lưu; lượt chỉnh tài liệu kiến trúc hiện tại dùng Android Studio MCP để đọc buffer và sửa file.
