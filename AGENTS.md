# AGENTS.md — Let's Play

Hướng dẫn cho AI làm việc trong repository này. Áp dụng cho toàn repo, trừ phần có hướng dẫn riêng cụ thể hơn. Tuân thủ chỉ dẫn của môi trường và yêu cầu hiện tại của người dùng; không dùng mẫu skill để mở rộng phạm vi công việc.

## 1. Nguồn sự thật và cách đọc context

- Đọc yêu cầu hiện tại, tài liệu liên quan trong `docs/`, rồi đối chiếu source, test và cấu hình trước khi kết luận hoặc sửa.
- Phân biệt **yêu cầu của người dùng**, **hành vi đã triển khai**, **hợp đồng API được tài liệu hóa**, **đề xuất** và **giả thuyết**. Chúng không tự động tương đương nhau.
- Không bịa tính năng, endpoint, field, mã lỗi, quy tắc nghiệp vụ, dữ liệu tài khoản, kết quả test hoặc khả năng của tool. Phần chưa đủ bằng chứng phải ghi `[cần xác nhận]` hoặc `[chưa kiểm chứng]`.
- `docs/plans/PLANS.md` là kế hoạch; `docs/todo/log-issue.txt` và `docs/todo/desc.txt` ghi yêu cầu/triệu chứng. Không xem mọi mục trong đó là tính năng đã có hoặc nguyên nhân đã xác minh.
- Nếu docs và code mâu thuẫn, chỉ rõ hai nguồn và phần lệch. Không âm thầm chọn một bên rồi viết lại yêu cầu của người dùng.
- Không tìm thấy trong repo chỉ có nghĩa là chưa tìm thấy bằng chứng tại đây, không chứng minh backend hoặc hệ thống khác chưa có tính năng.
- Đọc có mục tiêu; không nạp toàn bộ docs, skill hay generated code vào mỗi task.

| Nguồn | Dùng để xác định |
| --- | --- |
| [README.md](README.md), [README.vi.md](README.vi.md), [CONTRIBUTING.md](CONTRIBUTING.md) | Setup và quy trình; đối chiếu đường dẫn/lệnh với checkout thực tế |
| [settings.gradle.kts](settings.gradle.kts), [build.gradle.kts](build.gradle.kts), các `build.gradle.kts` của module | Module, plugin, dependency và task thực tế |
| [build-logic/](build-logic/), [.editorconfig](.editorconfig) | Convention plugins, TestKit/Konsist, config Detekt và format Kotlin/Gradle |
| [gradle/libs.versions.toml](gradle/libs.versions.toml), [Gradle wrapper](gradle/wrapper/gradle-wrapper.properties) | Phiên bản toolchain/dependency được khai báo |
| [docs/LetsPlay-Spec/UNIFIED-SPEC.md](docs/LetsPlay-Spec/UNIFIED-SPEC.md) | Điểm đọc chính về nghiệp vụ mục tiêu, nguồn xác nhận và khoảng trống tích hợp |
| [docs/API_DOCS.md](docs/API_DOCS.md) | Contract Kèo được mang sang; chưa chứng minh backend runtime hoặc client Kotlin đã tích hợp |
| [docs/architecture.md](docs/architecture.md) | Sáu module, dependency graph, ranh giới DI giữa composition và app |
| [docs/SUPABASE.md](docs/SUPABASE.md) | Adapter/fake Supabase hiện có và giới hạn tích hợp |
| `docs/prototype-recovered/`, `docs/plans/`, `docs/todo/` | Snapshot giao diện và yêu cầu mang từ Flutter; không dùng làm bằng chứng hiện trạng Kotlin |
| [.github/workflows/ci.yml](.github/workflows/ci.yml) | Các lệnh kiểm tra được CI khai báo; không chứng minh lần chạy gần nhất đã pass |
| [docs/testing.md](docs/testing.md) | Cách chạy test, phạm vi đã nhập từ base, báo cáo và giới hạn kiểm chứng |
| [docs/requirements/README.md](docs/requirements/README.md) | Quy trình ghi yêu cầu mới để trao đổi với backend |

Một số liên kết trong tài liệu gốc có thể thiếu trong checkout. Nếu tài liệu hoặc nội dung submodule không có, báo thiếu và đối chiếu source; không suy diễn nội dung hoặc tự cập nhật con trỏ submodule. Tài liệu trong submodule có hướng dẫn riêng theo phạm vi thư mục; hướng dẫn backend hoặc snapshot của app khác không thay stack/build của repo gốc.

Về nghiệp vụ, đọc thứ tự ưu tiên và nguồn xác nhận trong `UNIFIED-SPEC.md`; yêu cầu mới nhất của người dùng chi phối phạm vi hiện tại. Về implementation, dùng source/test/cấu hình đúng repo làm bằng chứng. Khi contract mô tả hành vi khác yêu cầu đã chốt, ghi riêng hai phía và câu hỏi xác nhận; không tự sửa yêu cầu theo backend. Ví dụ hiện cần đối chiếu: API docs mô tả settlement tạo `PAID` và host có quyền xác nhận, còn đặc tả yêu cầu sender báo `PENDING`, receiver xác nhận. Ngày của tài liệu mới hơn không tự chứng minh nghiệp vụ đã được đổi.

## 2. Cấu trúc base đã xác minh

Đây là **ứng dụng Android native Kotlin/Jetpack Compose, multi-module Gradle**, namespace `com.uzuu.letplay`. Repo này là đích migration; tài liệu Flutter/React Native chỉ cung cấp yêu cầu hoặc tham chiếu. Không chạy lệnh Dart/Melos hoặc tạo cấu trúc Flutter để làm theo tài liệu mang sang.

| Package/thư mục | Vai trò trong base |
| --- | --- |
| `app/src/main/java/com/uzuu/letplay/` | Compose UI, ViewModel, navigation, config runtime, Android session adapter và bindings cấp app |
| `composition/src/main/java/com/uzuu/letplay/composition/` | Android library chuyên Hilt wiring network/repository/usecase, qualifiers và config contract |
| `app/src/main/java/com/uzuu/letplay/ui/base/` | `BaseViewModel`, `BaseScreen`, `ScreenUiController`, loading và UI effects |
| `app/src/main/java/com/uzuu/letplay/navigation/` | `AppRoute`, `AppNavigator`, `AppNavHost` trên Navigation Compose |
| `domain/src/main/java/com/uzuu/letplay/domain/` | Module Kotlin/JVM: model, rules, repository/session contracts, use case |
| `data/src/main/java/com/uzuu/letplay/data/` | Module Kotlin/JVM: API/DTO/mapper, repository implementation, adapter/fake |
| `shared/src/main/java/com/uzuu/letplay/shared/` | Module Kotlin/JVM: `Result`, exception, dispatcher, action/loading, retry, Flow và logging |
| `resources/src/main/` | Module Android library: theme Compose, màu, drawable, chuỗi mặc định và tiếng Việt |
| `app/src/main/AndroidManifest.xml`, `app/src/main/res/` | Cấu hình Android, permission và tài nguyên riêng của app |
| `*/src/test/` | Unit test hiện có của từng module |
| `build-logic/` | Included Gradle build chứa quality tooling và architecture/plugin tests; không phải module runtime |

Repo có **sáu module app/composition/domain/data/shared/resources**. Bằng chứng: [settings.gradle.kts](settings.gradle.kts), Gradle từng module, [NetworkModule](composition/src/main/java/com/uzuu/letplay/composition/network/NetworkModule.kt), [AppModule](app/src/main/java/com/uzuu/letplay/di/AppModule.kt), [BaseViewModel](app/src/main/java/com/uzuu/letplay/ui/base/BaseViewModel.kt), [BaseScreen](app/src/main/java/com/uzuu/letplay/ui/base/BaseScreen.kt) và [BaseUseCase](domain/src/main/java/com/uzuu/letplay/domain/usecase/base/BaseUseCase.kt).

- UI dùng Compose/Material 3, ViewModel và StateFlow; navigation dùng Navigation Compose; Hilt/kapt được cấu hình ở `app` và `composition`; REST dùng Retrofit/OkHttp và Gson.
- Giữ ranh giới của `build-logic/.../VerifyModuleBoundaries.kt`: `app → composition/domain/shared/resources`; `composition → data/domain/shared`; `data → domain/shared`; `domain → shared`; `shared` và `resources` không phụ thuộc module khác. `domain/data/shared` là JVM, không import Android/Hilt theo source rules hiện có. Composition sở hữu wiring network/repository/usecase; app/di giữ config runtime, dispatcher/logger/scope, session Android và entry points. App không import data/network SDK, kể cả DI tests; production presentation không import app/di hoặc composition. Xem [kiến trúc và DI](docs/architecture.md).
- Main shell có các tab Camera/Rooms/Memories/Messages nhưng vẫn là placeholder. Todo/Users/Products/Auth mẫu và domain rules không chứng minh đã tích hợp room/friend/album/chat Kèo. Đọc nơi gọi thật trước khi kết luận.
- Không xem mọi công nghệ được liệt kê trong README là tính năng đang hoạt động. Xác minh nơi gọi và cấu hình runtime khi task chạm đến chúng.

## 3. Skill và quy trình làm việc

Checkout hiện không có thư mục `skills/` hoặc bộ agent-bootstrap trong repo. Chỉ dùng skill được môi trường cung cấp hoặc đã xác nhận tồn tại; không yêu cầu đọc đường dẫn của repo Flutter cũ.

| Công việc | Quy trình áp dụng |
| --- | --- |
| Thiết kế, triển khai hoặc tinh chỉnh UI | Dùng skill UI phù hợp nếu được cài; giữ Compose, theme/component hiện có và thiết kế người dùng chỉ định |
| Debug lỗi | Tái hiện → khoanh vùng → chẩn đoán bằng chứng → sửa → kiểm tra hồi quy phù hợp |
| Tạo helper/component/mapper/utility dùng chung | Tìm bằng `rg` hoặc IDE, đọc usages; cân nhắc tái sử dụng/mở rộng trước khi viết mới |
| Review thay đổi | Đối chiếu correctness, security, performance, lifecycle/concurrency, convention và reuse trong phạm vi diff |

- Đọc skill trước khi áp dụng, giải quyết đường dẫn script/reference từ thư mục chứa chính skill đó.
- Nếu dùng tài liệu mẫu bên ngoài, thay placeholder và đối chiếu app/composition/domain/data/shared/resources thực tế; không chép tên tầng, lệnh hoặc ngưỡng chưa tồn tại.
- Không tự tạo state directory, agent profile, hook, CI hay cài tool chỉ vì mẫu có nhắc tới. Dùng quy trình trực tiếp trong phiên nếu chưa có hạ tầng tương ứng.
- Với UI, giữ Kotlin/Compose, component, token và thiết kế được người dùng chỉ định. Không tự thay design system hoặc stack.

<!-- shared-personal-skills -->
For tasks matching an installed personal skill, read `C:/Users/ASUS/.agents/SKILLS.md` for the shared selection rules, then load the relevant skill. Resolve script paths from that skill's own directory. The user's request and applicable project instructions govern the task.
<!-- /shared-personal-skills -->

Quy tắc personal skill trên áp dụng khi skill đó được cài trong môi trường làm việc. Nếu đường dẫn cá nhân không có ở máy khác, báo rõ và dùng tài liệu repo phù hợp; không giả vờ đã đọc.

## 4. Quy tắc sửa code theo base

- Đọc screen/ViewModel gần nhất trước khi sửa. Tái sử dụng `BaseViewModel`/`BaseScreen` hoặc hợp đồng `ScreenUiController` khi phù hợp; giữ cách xử lý `LoadingManager`, `ActionRunner` và `UiEffect`. BaseScreen hỗ trợ controller hoặc state/callback, không bắt mọi screen phải kế thừa base class.
- Giữ business logic và gọi repository theo use case hiện có. Không gọi Retrofit/OkHttp hoặc ánh xạ DTO REST trong Composable.
- API/model/mapper ở data; entity/hợp đồng/use case ở domain; tương tác và state giao diện ở app. Đối chiếu cấu trúc feature tương tự trước khi thêm file.
- Tìm component trong `app/.../ui/`, theme trong `resources/.../resources/theme/`, drawable và chuỗi trong `resources/src/main/res/` hoặc `app/src/main/res/`. Kiểm tra usages trước khi đổi thành phần chung; dùng string resource cho nội dung UI và cập nhật bản dịch liên quan.
- Đặt Hilt providers/qualifiers cho network/repository/usecase ở `composition/.../composition/`; `app/.../di/` chỉ giữ bindings cấp ứng dụng, config runtime và Android adapter thuộc app. Không import app từ composition; core JVM domain/data/shared giữ độc lập Hilt theo source rules hiện có. Sửa nguồn rồi dùng Gradle để sinh/kiểm tra output kapt, BuildConfig và R; không sửa file trong `build/`.
- Giữ navigation qua `AppRoute`/`AppNavigator`/`AppNavHost`; đối chiếu các route hiện có và kiểm tra back stack, session gating khi thay luồng.
- Theo lint của repo; giữ quy ước import, tên file và tổ chức test của phần code đang sửa. Không thêm một bộ convention khác từ dự án mẫu.
- Compose phải giữ side effect trong cơ chế lifecycle phù hợp, collect Flow theo lifecycle và giải phóng subscription/camera/tài nguyên khi owner kết thúc. Kiểm tra đổi tab, rotation và nền/foreground theo yêu cầu; không mặc định giữ nháp chỉ vì có ViewModel.
- Bảo toàn `CancellationException`; không biến cancellation thành lỗi nghiệp vụ hoặc retry. Giữ dispatcher có thể inject cho logic cần test. Không tạo scope sống ngoài owner khi chưa có nhu cầu rõ ràng.
- Retry thao tác ghi tiền/ảnh/vote phải dựa trên contract idempotency/revision hoặc xác nhận rõ; không bật replay mutation chỉ vì lỗi mạng. Tái sử dụng `shared` retry/Flow utilities khi đúng ngữ nghĩa.
- Tách ba cơ chế: auth Practice API được wiring qua `composition/auth/AuthNetworkModule` và `composition/repository/AuthRepositoryModule`; session abstraction/adapter `SessionManager` và `DataStoreSessionManager`; contract account/guest Kèo trong API docs. Không coi chúng là cùng hệ thống hoặc dùng Practice token cho Kèo. Kiểm tra nơi gọi, token storage, logout/refresh race và credential theo từng backend trước khi sửa.
- Supabase hiện có adapter/fake trong data; không tự thay auth Kèo bằng Supabase JWT, hoặc coi fake/test là tích hợp cloud đã xong.
- Không ghi token, mật khẩu, credential hoặc dữ liệu cá nhân thật vào log, fixture và tài liệu. Kiểm tra logger của base khi thêm Input/Output chứa dữ liệu nhạy cảm.
- Mock/fake để ở test hoặc luồng demo được xác định rõ. Không thêm dữ liệu giả vào production để che lỗi API hoặc làm như tính năng đã hoàn tất.

## 5. Yêu cầu mới phải có tài liệu để trao đổi backend

**Đây là yêu cầu bắt buộc của chủ repo.** Yêu cầu sản phẩm mới hoặc thay đổi hành vi ứng dụng chưa có trong docs phải được ghi Markdown để trao đổi backend, kể cả chỉ thuộc frontend. Hỏi đáp học tập, review thuần túy và bảo trì tài liệu không tự trở thành yêu cầu tính năng; chỉ ghi tài liệu riêng khi người dùng yêu cầu hoặc cần lưu quyết định trong phạm vi công việc.

1. Trước khi triển khai, tìm trong `docs/` theo chức năng, thuật ngữ và API liên quan; đọc code client nếu cần.
2. Nếu yêu cầu chưa được tài liệu hóa, tạo `docs/requirements/YYYY-MM-DD-mo-ta-ngan.md`, dùng ngày thực tế và slug theo nội dung. Làm theo [hướng dẫn và mẫu](docs/requirements/README.md).
3. Nếu đã có tài liệu đúng yêu cầu đó, cập nhật phần thay đổi vào tài liệu phù hợp, dẫn nguồn cũ; không tạo nhiều bản mô tả mâu thuẫn. Nếu file chỉ là ghi chú sơ bộ, bổ sung bản yêu cầu Markdown có liên kết tới ghi chú.
4. Ghi đúng lời người dùng, hành vi mong muốn, hiện trạng có bằng chứng, tiêu chí chấp nhận, phần frontend và những gì cần backend hỗ trợ/xác nhận.
5. Yêu cầu chỉ liên quan frontend vẫn phải được ghi nếu chưa có trong docs; ghi rõ chưa xác định nhu cầu đổi backend hoặc không cần đổi theo bằng chứng hiện có.
6. API/payload/schema/mã lỗi do AI đề xuất phải gắn nhãn **Đề xuất — chờ backend xác nhận**. Không ghi thành hợp đồng đã có; không tự sửa `docs/API_DOCS.md` để biến đề xuất thành API được hỗ trợ.
7. Thiếu tài liệu không đồng nghĩa thiếu tính năng backend. Nêu đã kiểm tra nguồn nào và câu hỏi cụ thể cần đội backend trả lời.
8. Chỉ đổi trạng thái “backend đã xác nhận” khi có phản hồi/hợp đồng hoặc nguồn xác minh được dẫn lại. Không dùng dữ liệu giả để báo tích hợp xong.
9. Trong báo cáo cuối, đưa đường dẫn file yêu cầu, câu hỏi còn mở và phần cần backend xử lý. Tạo tài liệu không có nghĩa đã gửi cho đội backend; chỉ gửi ra ngoài khi người dùng yêu cầu.

Các file `docs/requirements/*.md` được cho phép theo dõi trong Git. Kiểm tra file mới không bị ignore và không chứa secret trước khi bàn giao.

## 6. Quy trình theo loại yêu cầu

- **Hỏi đáp/lập kế hoạch:** đọc nguồn, nêu bằng chứng và phần chưa rõ; không tự triển khai production code khi chỉ được hỏi kế hoạch.
- **Sửa/triển khai:** xác định phạm vi và tiêu chí chấp nhận, kiểm tra khoảng trống docs theo mục 5, đọc source/test liên quan, tìm chỗ tái sử dụng, sửa tối thiểu rồi xác minh.
- **Debug:** ghi bước tái hiện và log cần thiết đã che dữ liệu nhạy cảm; phân biệt nguyên nhân xác minh với giả thuyết. Nếu không tái hiện được, báo giới hạn và tìm thêm bằng chứng.
- **Review:** chỉ ra vấn đề có vị trí, tình huống gây lỗi và mức ảnh hưởng; không tự sửa/commit nếu chỉ được yêu cầu review.
- Trước khi ghi, xem Git status và thay đổi/unsaved buffer hiện có. Bảo toàn phần của người dùng; không reset, stage, commit hoặc push nếu chưa được yêu cầu.
- Khi Android Studio MCP có tool tương ứng trong phiên, ưu tiên read/write/search/shell của IDE để thấy buffer và giữ kiểm tra xung đột; xác minh tên tool thực tế trước khi gọi. Nếu không có MCP, dùng filesystem/terminal và báo giới hạn không nhìn thấy unsaved buffer; không giả vờ đã kiểm tra buffer của IDE.
- Khi tài liệu mẫu đòi hỏi bước ngoài phạm vi nhưng người dùng đã ủy quyền rõ công việc hiện tại, thực hiện đúng phạm vi đã được giao; không bắt người dùng duyệt lại những bước đã được cho phép.

## 7. Lệnh đã được repo khai báo

Lệnh bên dưới đối chiếu `README.md`, Gradle và CI; chạy từ gốc repo. PowerShell dùng `.\gradlew.bat`; macOS/Linux dùng `./gradlew`. Việc liệt kê lệnh không có nghĩa đã chạy trong task hiện tại.

| Mục đích | Thư mục chạy | Lệnh |
| --- | --- | --- |
| Toàn bộ quality gates như CI | Gốc repo | `.\gradlew.bat qualityCheck` |
| Kiểm tra / áp format Kotlin và Gradle | Gốc repo | `.\gradlew.bat spotlessCheck` / `.\gradlew.bat spotlessApply` |
| Phân tích tĩnh Kotlin | Gốc repo | `.\gradlew.bat detektCheck` |
| Kiến trúc source và dependency graph | Gốc repo | `.\gradlew.bat architectureCheck` |
| Toàn bộ unit test JVM, composition và app debug | Gốc repo | `.\gradlew.bat unitTest` |
| Android lint hai app debug flavor, composition và resources | Gốc repo | `.\gradlew.bat lintCheck` |
| Build hai APK debug | Gốc repo | `.\gradlew.bat assembleCheck` |
| TestKit và strict plugin validation | Gốc repo | `.\gradlew.bat buildLogicCheck` |
| Kiểm tra dependency module | Gốc repo | `.\gradlew.bat verifyModuleBoundaries` |
| Unit test các module JVM | Gốc repo | `.\gradlew.bat :domain:test :data:test :shared:test` |
| Unit test composition debug | Gốc repo | `.\gradlew.bat :composition:testDebugUnitTest` |
| Unit test app theo flavor | Gốc repo | `.\gradlew.bat :app:testDevDebugUnitTest :app:testProdDebugUnitTest` |
| Build devDebug | Gốc repo | `.\gradlew.bat :app:assembleDevDebug` |
| Build hai debug variant | Gốc repo | `.\gradlew.bat :app:assembleDevDebug :app:assembleProdDebug` |
| Android lint debug | Gốc repo | `.\gradlew.bat :app:lintDebug` |
| Test JVM hẹp, ví dụ test có thật | Gốc repo | `.\gradlew.bat :domain:test --tests "com.uzuu.letplay.domain.PlanningRulesTest"` |

- Setup: JDK 21 để chạy Gradle 8.14.3/AGP 8.8.2; bytecode Java/Kotlin target 17; compile/target SDK 34, Build Tools 35.0.0, minSdk 24 theo cấu hình hiện tại. Mở project gốc bằng Android Studio, sync và chọn `app`/`devDebug`. Kiểm tra lại manifest, catalog và wrapper khi cấu hình thay đổi.
- Không tự nâng Gradle/AGP/Kotlin/dependency hoặc cài tool để che lỗi môi trường. Nếu thiếu SDK/JDK/dependency hoặc bị giới hạn sandbox/network, báo đúng lỗi và phần chưa xác minh.
- `DEV_API_BASE_URL`/`PROD_API_BASE_URL` cấu hình Users sample; auth/products Practice có wiring riêng. Đổi URL không tự tích hợp Kèo. Giữ `checkProdReleaseConfig`; không thêm cờ demo để vượt kiểm tra release nếu chưa được người dùng yêu cầu rõ.
- `local.properties`, `.idea/`, `.gradle/`, `.kotlin/` và `build/` bị ignore theo [.gitignore](.gitignore). Không đưa đường dẫn máy cá nhân, secret hoặc output sinh tự động vào commit. Khi đổi dependency, cập nhật đúng Gradle/catalog và lockfile nếu thực tế có dùng.

## 8. Kiểm tra và báo cáo hoàn tất

- Chọn kiểm tra theo thay đổi: unit test rules/use case/mapper, MockWebServer cho REST contract, test ViewModel/session/navigation theo bộ test hiện có. UI tương tác/camera/permission/rendering cần thiết bị hoặc emulator và Compose UI/instrumentation test khi có hạ tầng phù hợp; không tự tuyên bố đã có suite này.
- Với tài liệu thuần túy, kiểm tra nội dung, link/path, Git ignore và diff; không cần chạy Gradle build/test nếu không đổi ứng dụng/cấu hình build.
- Khi đổi code/build, chạy các gate liên quan và `qualityCheck` trước bàn giao thay đổi rộng. Rule nguồn và test class presence không đồng nghĩa coverage hành vi; giữ behavioral test. Không dùng baseline, tắt gate hoặc hạ assertion để làm qua lỗi. Với suppression ở error-mapping boundary, ghi lý do và bảo toàn cancellation.
- Sau sửa, review correctness, security, performance, convention và reuse trong phạm vi diff. Không áp ngưỡng coverage hoặc quy định TDD chưa được repo/người dùng yêu cầu.
- Báo lệnh và kết quả thực tế: **đã chạy và pass / fail / chưa chạy / không chạy được**, kèm lý do nếu thiếu kiểm tra. Không lấy kết quả từ phiên trước làm kết quả của code mới.
- Chỉ tick hoàn thành trong checklist khi đã đáp ứng nội dung và kiểm tra liên quan. Nếu chỉ xong tài liệu hoặc còn phụ thuộc backend, ghi đúng trạng thái đó.
- Kết thúc bằng thay đổi chính, file liên quan, kết quả kiểm tra và giới hạn/câu hỏi còn mở. Trả lời và viết yêu cầu bằng tiếng Việt; giữ tên code, đường dẫn, lệnh và thuật ngữ kỹ thuật theo source.
