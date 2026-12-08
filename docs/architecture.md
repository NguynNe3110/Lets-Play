# Kiến trúc Kotlin và DI của Let's Play

Ngày đối chiếu source: **2026-12-08**. Repo có **sáu module**: `app`, `composition`, `domain`, `data`, `shared`, `resources`. [settings.gradle.kts](../settings.gradle.kts) và Gradle từng module xác định cấu trúc thực tế; `build-logic` là included build phục vụ kiểm tra, không phải module runtime thứ bảy.

## Vai trò và dependency

| Module | Loại | Trách nhiệm | Phụ thuộc module được phép |
| --- | --- | --- | --- |
| `app` | Android application | Compose, ViewModel, navigation, BuildConfig/runtime config, session Android và bindings cấp app | `composition`, `domain`, `shared`, `resources` |
| `composition` | Android library | Hilt providers/qualifiers cho network, storage và repository implementation; lắp dependency graph | `data`, `domain`, `shared` |
| `domain` | Kotlin/JVM | Entity, business rules, repository/session contracts và use case (`@Inject`) | `shared` |
| `data` | Kotlin/JVM | API, DTO, mapper, repository implementation và adapter/fake | `domain`, `shared` |
| `shared` | Kotlin/JVM | Result, lỗi, dispatcher, logging, action/loading, retry và Flow utilities | Không phụ thuộc module khác |
| `resources` | Android library | Theme Compose, màu, drawable, chuỗi EN/VI | Không phụ thuộc module khác |

```mermaid
flowchart LR
    app --> composition
    app --> domain
    app --> shared
    app --> resources
    composition --> data
    composition --> domain
    composition --> shared
    data --> domain
    data --> shared
    domain --> shared
```

Đây là các cạnh dependency giữa module, không phải thứ tự gọi API hay startup. `app` không khai báo dependency trực tiếp tới `data`. [composition/build.gradle.kts](../composition/build.gradle.kts) dùng `implementation` cho `data`; việc giữ ranh giới source còn được kiểm tra bằng Konsist, không chỉ dựa vào khả năng nhìn thấy class trên classpath.

## Composition chuyên trách DI, app vẫn có bindings cấp ứng dụng

`composition` tách kiến thức tạo API client, storage và repository implementation khỏi UI. Module này đăng ký cách tạo dependency qua Hilt; không phải initializer gọi tuần tự `init()` của mọi tầng như một số base Flutter. Các use case trong `domain` dùng trực tiếp `@Inject constructor(...)` (`javax.inject:javax.inject`) thay cho provider module lặp lại trong `composition`.

| Vị trí | Nội dung hiện có |
| --- | --- |
| [composition/network](../composition/src/main/java/com/uzuu/letplay/composition/network/) | Gson, OkHttp, Retrofit, service Users mẫu; nhận NetworkConfig |
| [composition/auth](../composition/src/main/java/com/uzuu/letplay/composition/practice/auth/) | Practice Auth public/protected clients, TokenStorage, interceptor và qualifiers |
| [composition/product](../composition/src/main/java/com/uzuu/letplay/composition/practice/product/) | Practice Products client và qualifier |
| [composition/repository](../composition/src/main/java/com/uzuu/letplay/composition/repository/) | Bind repository implementation trong data về contract domain |
| [composition/keo](../composition/src/main/java/com/uzuu/letplay/composition/keo/) | Kèo network, encrypted storage và repository bindings |
| [app/di/AppModule.kt](../app/src/main/java/com/uzuu/letplay/di/AppModule.kt) | AppConfig từ BuildConfig, NetworkConfig, dispatcher, logger, application scope và DataStoreSessionManager |
| [app/di](../app/src/main/java/com/uzuu/letplay/di/) | AuthEntryPoint/ProductEntryPoint/KeoEntryPoint/KeoUseCaseEntryPoint chỉ expose repository/use case contracts của domain |

Vì vậy, có `app/di` không mâu thuẫn với việc `composition` chuyên trách wiring dùng chung. Bindings phụ thuộc runtime/Android adapter của app ở `app/di`; bindings tạo network/storage/repository ở `composition`. `composition` không import app hoặc đọc app.BuildConfig. `app` chuyển cấu hình sang [NetworkConfig](../composition/src/main/java/com/uzuu/letplay/composition/config/NetworkConfig.kt) rồi cung cấp qua Hilt.

Hilt/kapt được cấu hình ở cả [app](../app/build.gradle.kts) và [composition](../composition/build.gradle.kts). App bật `enableAggregatingTask` để tổng hợp bindings qua dependency `implementation`. Các module JVM `domain`/`data`/`shared` không import Android hoặc Dagger theo source rules của repo; `shared` và `data` không import `javax.inject`, còn `domain` chỉ dùng `javax.inject.Inject` cho constructor của use case.

Ví dụ Auth mẫu: [AuthNetworkModule](../composition/src/main/java/com/uzuu/letplay/composition/practice/AuthNetworkModule.kt) cung cấp PracticeAuthApi → [AuthRepositoryModule](../composition/src/main/java/com/uzuu/letplay/composition/practice/AuthRepositoryModule.kt) cung cấp AuthRepositoryImpl/contract → use case trong `domain/usecase/auth/` nhận `AuthRepository` qua `@Inject constructor(...)`. Đây là wiring Practice API, chưa chứng minh auth Kèo đã tích hợp.

## Khi thêm tính năng hoặc sửa wiring

1. Model, repository contract và use case (`@Inject constructor`) thuộc `domain`; API/DTO/mapper và implementation thuộc `data`.
2. Thêm provider/qualifier cho network, storage và repository trong package phù hợp của `composition`; tái sử dụng wiring có sẵn trước khi tạo client mới. Use case trong `domain` dùng `@Inject` trực tiếp, không cần viết `@Provides` lặp lại ở `composition` trừ khi có nhu cầu qualifier/binding đặc thù.
3. Chỉ thêm binding ở `app/di` khi cần config runtime, scope hoặc implementation Android thuộc app. Không đưa repository implementation/network SDK vào app, kể cả DI tests.
4. UI/ViewModel dùng contract/use case domain qua injection. Presentation không import `composition`, `app/di`, data hoặc network SDK.
5. Test provider/client configuration tại [composition/src/test](../composition/src/test/); test graph cấp app qua domain contracts. Sửa source rồi dùng Gradle sinh Hilt/kapt output, không sửa `build/`.

## Kiểm tra và giới hạn

[VerifyModuleBoundaries](../build-logic/src/main/kotlin/com/uzuu/letplay/buildlogic/VerifyModuleBoundaries.kt) kiểm dependency graph; [ArchitectureTest](../build-logic/src/test/kotlin/com/uzuu/letplay/buildlogic/architecture/ArchitectureTest.kt) kiểm imports/package cho cả sáu module. App production và test đều không được import data/Retrofit/OkHttp/Gson; production UI còn bị chặn import app/di và composition. TestKit có fixture hợp lệ qua composition và ca từ chối app → data trực tiếp.

```powershell
.\gradlew.bat architectureCheck
.\gradlew.bat :composition:testDebugUnitTest :app:testDevDebugUnitTest :app:assembleDevDebug
```

Đây là các lệnh kiểm tra phù hợp khi sửa wiring, không phải kết quả chạy trong lượt chỉnh tài liệu. Xem [testing.md](testing.md) cho toàn bộ quality gates và reports.

`AppModule.logger()` hiện vẫn cấp ConsoleLogger không điều kiện theo variant. Policy chỉ bật developer logs ở devDebug trong kế hoạch logging cũ còn là việc chưa triển khai; không coi việc chuyển DI sang composition là đã giải quyết policy này. Tách biệt auth Practice, session abstraction của base và identity/token Kèo khi migration. Các adapter/fake không chứng minh tích hợp cloud; xem [SUPABASE.md](SUPABASE.md).
