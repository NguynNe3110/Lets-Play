# Tích hợp test từ kotlin_mvvm_base vào Let's Play

- Ngày ghi nhận: 2026-12-07.
- Nguồn: người dùng cho biết project fork từ `D:/AppData/Code/base/kotlin_mvvm_base` và muốn lấy logic test mới vào Let's Play.
- Source tham chiếu: checkout base tại commit `597e88c`; working tree sạch khi bắt đầu đối chiếu.
- Phạm vi giai đoạn nhập test được ghi bên dưới: unit test và toàn bộ hạ tầng `build-logic`/quality gates từ base, khi đó điều chỉnh theo graph năm module; không bao gồm tách composition trong chính lượt nhập test.
- Trạng thái: Đã tích hợp unit test và quality tooling; qualityCheck từ app output sạch đã pass.

## Đính chính kiến trúc hiện tại — 2026-12-07

Repo hiện có **sáu module**, gồm composition chuyên trách Hilt wiring network/repository/usecase; app/di giữ config runtime và bindings cấp app. [settings.gradle.kts](../../settings.gradle.kts), VerifyModuleBoundaries, Konsist, TestKit và aggregate tasks hiện đều có composition. Xem [kiến trúc và DI](../architecture.md) và [testing](../testing.md).

Các mô tả graph năm module và số test bên dưới là bản ghi của giai đoạn nhập quality tooling trước đó, không phải cấu trúc hiện tại hoặc kết quả chạy lại sau thay đổi DI. Lượt đính chính tài liệu không chạy Gradle/test và không sửa số liệu lịch sử.

## 1. Hiện trạng trước tích hợp có bằng chứng

Tại thời điểm nhập test được ghi nhận, base có sáu module, included build `build-logic` và bảy nhóm quality gates; Let's Play khi đó được đối chiếu theo graph năm module, Hilt wiring ở app. Không áp nguyên policy composition của base: bản chuyển đã điều chỉnh graph, source rules, fixture và aggregate tasks theo kiến trúc project đích.

Bộ test nền trước chỉnh sửa đã chạy thành công với:

```powershell
.\gradlew.bat --offline verifyModuleBoundaries :domain:test :data:test :shared:test :app:testDevDebugUnitTest :app:testProdDebugUnitTest
```

Gradle dùng JDK 21. Một số task JVM tái sử dụng kết quả `UP-TO-DATE`; kết quả này chỉ là baseline trước tích hợp, không thay kết quả code mới.

## 2. Phần tích hợp trong giai đoạn nhập test

- UsersViewModel: initial load/error/recovery, phân trang, chặn tải trùng/cuối trang, retry và hủy trang đang tải khi refresh.
- AuthInterceptor: refresh cancellation được ném tiếp, giữ session và không replay request; transport failure giữ hợp đồng unauthorized hiện tại.
- Repository và ConsoleLogger: không ghi dữ liệu cá nhân/credential/token hoặc exception payload chưa tin cậy vào log.
- Helper test cleanup ViewModel qua public ViewModelProvider API cho Base/Product/User/Todo; cập nhật test khôi phục nháp Todo qua vòng đời Activity bằng Robolectric.
- Giữ test riêng của Let's Play, gồm navigation room/tab và domain rules.

Nếu test mới phát hiện lỗi, ghi kết quả fail trước khi sửa, rồi chạy lại test đích và bộ test các module bị ảnh hưởng. Không làm yếu assertion để khớp hành vi sai.

## 3. Phạm vi quality tooling được làm rõ

- Chuyển included build `build-logic`, convention plugins, TestKit và Konsist architecture checks.
- Chuyển Spotless/ktlint, Detekt, lint/build/unit-test aggregate, `qualityCheck`, `.editorconfig` và CI bảy gate độc lập.
- Dùng cặp Gradle 8.14.3 / AGP 8.8.2 của base để chạy hạ tầng quality/lint tương ứng; giữ Kotlin/dependency runtime khác theo project. Đây là đồng bộ toolchain của quality tooling được giao, không đổi để che lỗi môi trường.
- Chuẩn hóa format Kotlin/Gradle trong phạm vi source của project; giữ nội dung thay đổi người dùng và nghiệp vụ Let's Play.
- Trong giai đoạn nhập quality tooling, điều chỉnh allowed graph/TestKit/Konsist theo năm module: Hilt/network/repository wiring vẫn ở app/di; UI không phụ thuộc wiring/data/network. Không đưa policy sáu module của base vào như thể đã migrate composition.
- Chính sách logging theo environment và các test composition của base là tính năng/kiến trúc riêng, chưa được chuyển trong việc nhập quality tooling này.

Nguồn làm rõ: sau lượt tích hợp unit test, người dùng hỏi “ủa mấy cái build-logic các thứ có bên base đó rồi mà”. Phạm vi được tiếp tục để đưa cả bộ kiểm tra có sẵn từ base vào Let's Play. Kết quả unit test bên dưới thuộc giai đoạn trước đổi toolchain; phải chạy lại quality gates sau thay đổi mới được nghiệm thu.

## 4. Backend

Không cần đổi API/payload/schema backend cho việc nhập test này. Test HTTP dùng MockWebServer và fixture giả; không gọi tài khoản hoặc backend thật. Chưa có câu hỏi backend theo phạm vi hiện tại.

## 5. Tiêu chí chấp nhận và kiểm tra của giai đoạn nhập test

- [x] Unit test được chuyển đúng package `com.uzuu.letplay`, giữ test riêng của project.
- [x] 12 ca test mới pass; 5 ca đã fail trước sửa, chứng minh lỗi cancellation/logging, rồi pass sau sửa tối thiểu.
- [x] Bộ test domain/data/shared và app hai flavor debug pass sau tích hợp.
- [x] Giữ các test methods hiện có; không đổi route hoặc nghiệp vụ riêng của Let's Play.
- [x] Ghi rõ phần chưa chuyển, số test thực tế và giới hạn kiểm chứng trong [docs/testing.md](../testing.md).
- [x] Bảy quality gates và `qualityCheck` chạy đạt trên cấu hình mới.
- [x] 6 test TestKit theo graph năm module và strict plugin validation đạt.
- [x] Probe UI import data bị architecture gate chặn đúng rule; xóa probe rồi gate chạy đạt.
- [x] Đồng bộ AGENTS/README hai ngôn ngữ/CONTRIBUTING/testing với toolchain và task thực tế sau chuyển.

## 6. Kết quả và giới hạn

Kết quả giai đoạn unit test trước đổi quality tooling: `verifyModuleBoundaries`, domain 78 ca, data 59 ca, shared 39 ca và app 110 ca mỗi flavor debug đều pass, không fail/error/skipped. Tổng 396 lượt, 286 ca nếu tính app một lần (baseline 274 ca). Nhóm test đích cũng đã pass trước khi chạy suite đầy đủ. Đã kiểm tra diff, package, nguồn test nhập và giữ nguyên test methods cũ.

Giai đoạn quality tooling: `--offline --no-daemon :app:clean qualityCheck --continue --console=plain` đã pass từ output app sạch; đủ bảy gate, build hai APK debug và validate plugins. Domain 80, data 59, shared 39, app 110 mỗi flavor, architecture 15, TestKit 6; tổng 419 lượt hoặc 309 ca khi tính app một lần. Không fail/error/skipped; Detekt 0 findings; lint 0 error/fatal và 120 warnings mỗi app flavor, resources không findings.

Các chỉnh lý ngoài format: explicit cancellation catch ở error-mapping boundaries, URI exception catch cụ thể, giữ HTTP error mapping khi gộp phần lặp, rename private backing property và bỏ thành phần không dùng. Reducer PlanningRules tách handler; thân xử lý 12 action được đối chiếu giữ nguyên ngoài return cuối/format và thêm hai regression tests cho remove/ended guard. Không đổi yêu cầu nghiệp vụ để vượt quality gate.

Đã xử lý lỗi lint đọc stub khi Kapt chạy cùng pipeline bằng task ordering; lỗi khóa detector JAR Windows bằng lint process riêng và giải phóng Gradle daemon IDLE của phiên kiểm tra. `LintError`, `ObsoleteLintCustomCheck`, test/dependency analysis và fail-on-error vẫn bật. Xem [testing](../testing.md) cho nguồn cấu hình và giới hạn.

Repo base, API/payload và con trỏ submodule được giữ nguyên trong lượt chuyển quality tooling. Device/emulator/backend thật, release checks và remote CI chưa chạy trong lượt này. Không coi quality debug pass là nghiệm thu sản phẩm hoặc production signing.
