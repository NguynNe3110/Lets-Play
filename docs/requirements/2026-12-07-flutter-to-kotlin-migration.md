# Chuyển đổi ứng dụng Kèo từ Flutter sang Android Kotlin/Compose

- Ngày ghi nhận: 2026-12-07
- Trạng thái: Đang triển khai; còn câu hỏi hợp đồng cần backend xác nhận
- Phạm vi: Android Kotlin multi-module (`:domain`, `:data`, `:composition`, `:resources`, `:app`) và đối chiếu tích hợp backend Kèo
- Nguồn yêu cầu: Yêu cầu người dùng chuyển toàn bộ app/tính năng Kèo từ project Flutter tham chiếu (`D:\AppData\Code\Flutter_second\lets_play`) sang base Android Kotlin/Jetpack Compose, kèm các quyết định nghiệp vụ/sản phẩm người dùng đã xác nhận ngày 2026-12-07.
- Tài liệu liên quan: [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md), [API docs](../API_DOCS.md), [kế hoạch](../plans/PLANS.md), [kết bạn và lời mời](more-required.md), [quy trình requirements](README.md), [settings.gradle.kts](../../settings.gradle.kts).

## 1. Yêu cầu của người dùng

Người dùng yêu cầu chuyển toàn bộ tính năng và hợp đồng Kèo đã có ở project Flutter tham chiếu sang base Android native Kotlin/Jetpack Compose của repo này, đồng bộ với OpenAPI live của backend tại `https://letsplay-be.onrender.com/v3/api-docs`.

Các quyết định người dùng đã xác nhận cho phạm vi migration hiện tại:

1. **Quyết toán chi tiêu (Settlement):** Giữ hành vi như Flutter và [API docs](../API_DOCS.md) — cho phép receiver hoặc host cập nhật/xác nhận trạng thái `PAID` / `PENDING`.
2. **Đa ngôn ngữ:** Hỗ trợ đầy đủ 2 ngôn ngữ Tiếng Anh (`EN`) và Tiếng Việt (`VI`).

Các hướng triển khai suy ra từ yêu cầu “y như Flutter”, chưa được người dùng trả lời riêng từng điểm:

- **Danh tính & phiên đăng nhập:** Giữ song song Guest (theo phòng, `guestId` + token từng phòng) và Account (email/mật khẩu, Google Sign-In, `claim` phòng khách lên tài khoản) theo source Flutter. Đây là giả định migration; cần ghi riêng khoảng lệch với REQ-01 trong `UNIFIED-SPEC.md`.
- **Trạng thái phòng (`RoomStatus`):** Ánh xạ `OPEN`, `CANCELLED`, `ENDED` theo DTO/enum Flutter. Swagger công bố kiểu string, chưa đủ để tự xác nhận toàn bộ giá trị enum từ backend.

## 2. Hành vi mong muốn

- Toàn bộ các luồng Kèo của Flutter được triển khai trên kiến trúc multi-module Kotlin/Compose hiện có mà không làm vỡ các sample/test nền của base (`Todo`, `User`, `Product`, `Auth` Practice API, `PlanningRules`, `BalanceCalculator`):
  - Onboarding, Login / Register / Google Sign-In và Entry bằng Guest.
  - Main shell 4 tab (`Camera`, `Rooms`, `Memories`/`Timeline`, `Messages`) và Settings (chuyển ngôn ngữ `EN`/`VI`, dark mode, quản lý mã kết bạn 6 số, lời mời kết bạn, danh sách chặn, đăng xuất).
  - Camera & Moments: chụp/import ảnh, chọn audience (`ALL_FRIENDS_SNAPSHOT`, `SELECTED_FRIENDS`, `OWNER`) và/hoặc album phòng, upload media, đăng moment, bảng tin ảnh bạn bè, reaction, comment và photo reply sang DM.
  - Rooms & Planning: danh sách phòng (`GET /api/rooms/mine`, `GET /api/auth/rooms`), tạo/preview/join phòng, đề xuất, bình chọn 3 mức Borda (`0`, `1`, `2`), lịch trình nhiều chặng, poll khung giờ rảnh, kế hoạch, điểm danh, đi chung xe, ngân sách/sở thích, liên kết Google Calendar và realtime SSE (`GET /api/rooms/{roomId}/events` với `Last-Event-ID`).
  - Expenses & Settlements: sổ chi tiêu nhiều người trả/chia, số dư, gợi ý chuyển tiền, tạo settlement và đổi trạng thái `PAID` / `PENDING` (receiver hoặc host), `my-expenses`.
  - Album phòng: xem ảnh theo grid/deck, comment ảnh/album, reaction, chính sách sau kết thúc (`OPEN`, `WINDOWED`, `VIEW_ONLY`).
  - Friends & Direct Messaging: mã kết bạn 6 số (`userCode`), tra cứu/gửi/hủy/chấp nhận/từ chối lời mời kết bạn, chặn/bỏ chặn, hội thoại 1-1, tin nhắn theo `sequence`, đính kèm `referencePlacementId`, `read-watermark`, `recall`, `unread-summary`.

## 3. Hiện trạng và bằng chứng

| Nội dung | Bằng chứng | Mức xác minh |
| --- | --- | --- |
| Cấu trúc 6 module Gradle của base Kotlin | [settings.gradle.kts](../../settings.gradle.kts) khai báo `:shared`, `:resources`, `:domain`, `:data`, `:composition`, `:app` | Đã kiểm tra |
| Shell Kèo trên Kotlin vẫn là placeholder | [MainScreen.kt](../../app/src/main/java/com/uzuu/letplay/ui/main/MainScreen.kt), [AppNavHost.kt](../../app/src/main/java/com/uzuu/letplay/navigation/AppNavHost.kt) | Đã kiểm tra theo [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md) |
| Domain rules nền trước migration | [RoomModels.kt](../../domain/src/main/java/com/uzuu/letplay/domain/model/RoomModels.kt) (`RoomLifecycle { ACTIVE, ENDED }`), [MoneyModels.kt](../../domain/src/main/java/com/uzuu/letplay/domain/model/MoneyModels.kt) (`SettlementStatus { PENDING, CONFIRMED, REJECTED }`) | Đã kiểm tra |
| Hợp đồng Flutter tham chiếu | `D:\AppData\Code\Flutter_second\lets_play\domain\lib\src\entity\enum\lets_play_enum.dart`, `room_api_service.dart`, `photo_api_service.dart`, `social_media_api_service.dart`, `account_auth_service.dart`, `room_sse_client.dart` | Đã kiểm tra |
| Live Swagger OpenAPI trên Render | `https://letsplay-be.onrender.com/v3/api-docs` (HTTP 200, OpenAPI 3.1.0, 81 paths, 92 operations, 71 schemas; kiểm tra ngày 2026-12-07) | Đã kiểm tra |
| Live `/api/system/public-config` | `GET https://letsplay-be.onrender.com/api/system/public-config` trả về `googleClientId` và `vapidPublicKey: ""` | Đã kiểm tra |

### Khoảng lệch ghi nhận giữa Live Swagger, `docs/API_DOCS.md`, Flutter và `UNIFIED-SPEC.md`

1. **4 endpoint và field `userCode` mới trên Live Swagger (chưa có trong `docs/API_DOCS.md` và Flutter):**
   - `docs/API_DOCS.md` ghi 88 endpoints; live Swagger có **92 operations**, bổ sung `GET /api/friends/my-code`, `GET /api/friends/lookup?userCode=...`, `POST /api/friends/requests/by-code`, `DELETE /api/friends/requests/{requestId}` và field `userCode` trên `Profile`, `FriendView`, `FriendRequestView`, `FriendRequestCreate`.
2. **Enum và schema không định kiểu trong Live Swagger:**
   - SpringDoc OpenAPI hiện xuất toàn bộ các trường enum dưới dạng `type: string` không có mảng `enum: [...]`. Chỉ 3 nhóm giá trị xuất hiện trong mô tả endpoint (`RoomPhase`: `COLLECTING`/`VOTING`/`FINALIZED`; `AlbumPolicyMode`: `OPEN`/`WINDOWED`/`VIEW_ONLY`; `PhotoReaction`: `HEART`/`LAUGH`/`WOW`/`FIRE`/`SAD`).
   - Các endpoint `/collaboration`, `/expenses`, `/my-expenses`, `/settlements`, `GET /calendar-link`, `PUT /meetup-point` (body) và `GET /api/friends/requests` trả về `object` / map tổng quát (`additionalProperties`) trong OpenAPI; cấu trúc field cụ thể đang đối chiếu theo `docs/API_DOCS.md` và DTO Flutter.
3. **Settlement và vòng đời phòng giữa `UNIFIED-SPEC.md` với Live Swagger / Flutter:**
   - [UNIFIED-SPEC.md](../LetsPlay-Spec/UNIFIED-SPEC.md) (REQ-17 và mục 3) nêu settlement `PENDING` chỉ receiver xác nhận (`CONFIRMED`/`REJECTED`) và vòng đời mục tiêu `ACTIVE -> ENDED -> CLOSED`.
   - `docs/API_DOCS.md` và Flutter dùng `SettlementStatus` (`PAID`, `PENDING`, receiver hoặc host xác nhận) và `RoomStatus` (`OPEN`, `CANCELLED`, `ENDED`). Người dùng đã chốt settlement theo Flutter (`PAID`/`PENDING` + host/receiver). `RoomStatus` `OPEN`/`CANCELLED`/`ENDED` đang được giữ theo source Flutter để đáp ứng parity, chưa có trả lời riêng từ người dùng về enum.
   - Trên Kotlin, `MoneyModels.kt` đã dùng `SettlementStatus { PENDING, CONFIRMED, REJECTED }` cho `BalanceCalculator`; cần tách hoặc ánh xạ rành mạch để không làm hỏng rule/test nền.
4. **Auth trên `GET /api/rooms/{roomId}/album`:**
   - `docs/API_DOCS.md` ghi `Auth: Không`, trong khi live Swagger gắn `security: [{"GuestSession": []}]` kèm header `Authorization` tùy chọn (Flutter truyền `accessToken` dạng nullable).

## 4. Phần frontend có thể xử lý

- **`:domain`:** Giữ nguyên sample + `PlanningRules`/`BalanceCalculator` và unit tests hiện có; bổ sung đầy đủ enums, entities (gồm `userCode`, `UserLookupResult`, `FriendCodeInfo`), repository contracts và use cases Kèo thuần JVM theo đúng Konsist rules.
- **`:data`:** Giữ wiring Practice/Supabase tách biệt; bổ sung Retrofit/OkHttp API services (khớp 92 operations live Swagger + JSON DTO từ `API_DOCS.md`/Flutter), SSE client (hỗ trợ `Authorization` và `Last-Event-ID`), DTO mappers, repository implementations và lưu trữ token bền vững/an toàn cho Account session + Guest room tokens (`X-Guest-Token`, `X-Guest-Tokens`).
- **`:composition`:** Cung cấp DI/binding giữa `:domain` và `:data` cho Kèo mà không phá vỡ `VerifyModuleBoundaries.kt`.
- **`:resources`:** Bổ sung đầy đủ chuỗi `values/strings.xml` (EN) và `values-vi/strings.xml` (VI), icon vector và theme tokens cho toàn bộ các màn Kèo.
- **`:app`:** Triển khai Compose UI, ViewModel, Navigation (`AppRoute`/`AppNavHost`), chuyển đổi ngôn ngữ EN/VI, camera/media picker và xử lý lifecycle/cancellation/retry đúng quy chuẩn repo.

## 5. Đối chiếu backend/API

| Nhu cầu | API/field đang được tài liệu hóa hoặc có trên Live Swagger | Nguồn | Khoảng trống hoặc câu hỏi |
| --- | --- | --- | --- |
| Kết bạn bằng mã 6 chữ số | Có 4 endpoint mới (`my-code`, `lookup`, `by-code`, `DELETE requests/{id}`) và field `userCode` trên `Profile`, `FriendView`, `FriendRequestView` | Live Swagger `/v3/api-docs` | Chưa có danh sách giá trị enum của `UserLookupView.relationshipStatus` trong Swagger |
| Chia sẻ link / QR kết bạn & mời trực tiếp vào kèo | Chưa thấy endpoint riêng; mới có mã mời phòng `inviteCode` (`preview`/`join`) | Live Swagger `/v3/api-docs`, [more-required.md](more-required.md) | Xem [more-required.md](more-required.md) mục 5 |
| Sổ chi tiêu, quyết toán & phối hợp | Có endpoint trên live Swagger nhưng schema OpenAPI là `object` (`additionalProperties`) | Live Swagger `/v3/api-docs`, [API docs](../API_DOCS.md) | Xác nhận các field JSON khớp `docs/API_DOCS.md` & Flutter và chính sách dài hạn với `UNIFIED-SPEC.md` |
| Album phòng `GET /api/rooms/{roomId}/album` | `API_DOCS.md` ghi `Auth: Không`; Swagger gắn `security: GuestSession` với header `Authorization` không bắt buộc | Live Swagger `/v3/api-docs`, [API docs](../API_DOCS.md) | Xác nhận quyền truy cập thực tế khi có/không có token |
| Web Push / `public-config` | `GET /api/system/public-config` trả `vapidPublicKey: ""` | Live endpoint `/api/system/public-config` | Xác nhận Android chỉ dùng SSE + in-app notification hay sẽ có kênh push riêng |

Không sửa `docs/API_DOCS.md` cho các điểm chưa xác nhận và không thêm endpoint giả định. Các yêu cầu link/QR và mời trực tiếp vào kèo tiếp tục theo dõi tại [more-required.md](more-required.md).

## 6. Câu hỏi cần backend xác nhận

1. `UserLookupView.relationshipStatus` từ `GET /api/friends/lookup` trả về chính xác những giá trị chuỗi nào (ví dụ: chưa kết bạn, đã là bạn, đang chờ đến/đi, tự tra cứu, bị chặn)?
2. Các endpoint trả về schema `object` không định kiểu trong OpenAPI (`/expenses`, `/my-expenses`, `/settlements`, `/collaboration`, `GET /calendar-link`, `GET /friends/requests`) có giữ đúng cấu trúc JSON như `docs/API_DOCS.md` và DTO Flutter không, hay có field bổ sung (như `userCode`)?
3. `GET /api/rooms/{roomId}/album` trên server thực tế có yêu cầu token thành viên phòng hoặc Unified Auth không, khi `docs/API_DOCS.md` ghi không cần auth còn Swagger gắn `GuestSession`?
4. `GET /api/system/public-config` trên `letsplay-be.onrender.com` hiện trả `vapidPublicKey: ""`; với mobile Android, client chỉ cần SSE + `/collaboration` để nhận thông báo trong app hay có kế hoạch FCM/push riêng?
5. Câu hỏi về định dạng link/QR kết bạn, quy tắc `userCode` và endpoint mời trực tiếp vào kèo (liệt kê tại [more-required.md](more-required.md)).
6. Chốt hướng xử lý dài hạn với phần còn mở trong [UNIFIED-SPEC.md](../LetsPlay-Spec/UNIFIED-SPEC.md) (trạng thái `CLOSED` sau tất toán, settlement `PENDING` -> receiver-only vs `PAID`/`PENDING` + host confirm hiện hành).

## 7. Tiêu chí chấp nhận và kiểm tra

- [ ] Toàn bộ 6 module `:shared`, `:resources`, `:domain`, `:data`, `:composition`, `:app` biên dịch sạch và pass `qualityCheck` (Spotless, Detekt, Konsist/architecture checks, lint, unit tests, assemble debug).
- [ ] Các unit test và quy tắc nền hiện có (`PlanningRules`, `BalanceCalculator`, `AuthInterceptor`, `Navigation`, v.v.) vẫn pass, không làm yếu assertion.
- [ ] Hợp đồng REST/SSE trên `:data` khớp live Swagger 92 operations (bao gồm 4 endpoint `userCode` mới) và được kiểm chứng bằng unit test / MockWebServer.
- [ ] UI Kèo hỗ trợ đầy đủ 2 ngôn ngữ EN/VI, chế độ Guest + Account và settlement toggle `PAID`/`PENDING` theo quyết định người dùng.
- [ ] Các câu hỏi mở ở mục 6 (đặc biệt `relationshipStatus`, QR/link và mời trực tiếp vào kèo) được backend xác nhận trước khi chốt nghiệm thu tích hợp end-to-end trên server thật.

*Ghi chú nguồn kiểm tra:* Lượt lập tài liệu ban đầu ghi nhận đối chiếu Flutter/Kotlin và fetch Swagger + public-config. Lượt tiếp quản đã fetch lại Swagger và chạy Gradle; xem nhật ký ở mục 9. Chưa chạy kiểm thử end-to-end với tài khoản/phòng thật trên server.

## 8. Xác nhận và thay đổi sau trao đổi

- **2026-12-07 (Người dùng, hội thoại được cung cấp khi tiếp quản):** Chốt giữ hành vi Flutter cho Settlement (host hoặc receiver được đổi trạng thái `PAID`/`PENDING`) và hỗ trợ 2 ngôn ngữ EN/VI. Không có câu trả lời riêng về Guest + Account hoặc `RoomStatus` trong đoạn hội thoại; hai điểm này tiếp tục theo source Flutter dưới dạng giả định migration.
- **2026-12-07 (Live Swagger `/v3/api-docs`):** Xác minh server đang chạy công bố 92 operations, đã bổ sung bộ API mã kết bạn 6 số (`GET /api/friends/my-code`, `GET /api/friends/lookup`, `POST /api/friends/requests/by-code`, `DELETE /api/friends/requests/{requestId}` và field `userCode` trên `Profile`, `FriendView`, `FriendRequestView`).
- **Phản hồi từ đội backend:** Chưa có xác nhận backend cho các câu hỏi ở mục 6.

## 9. Điểm tiếp tục migration — 2026-12-07

### Phần đã có trên checkout khi tiếp quản

- `:domain`: models/enums Kèo, repository contracts, use cases account/settings/room/expense/album/moment/social/notification và một số behavioral tests đã được lưu từ phiên trước. Các rules nền vẫn tồn tại riêng.
- `:data`: `data/keo/api`, `dto`, `mapper`, `repository`, `storage`, `sse/RoomSseClient.kt`; đã có MockWebServer, test chọn account/guest token, xử lý lỗi và reconnect SSE. Chưa xem đây là bằng chứng đủ cho toàn bộ contract/runtime.
- `:composition`: các `Keo*Module.kt`, adapters SharedPreferences mã hóa cho account/guest tokens và DataStore cho preferences; `app/di/AppModule.kt` cung cấp runtime config.
- `:resources`: chuỗi EN/VI, icons và theme tokens đã có. Chưa nghiệm thu cách hiển thị đầy đủ hai ngôn ngữ khi UI Kèo chưa nối.
- `:app`: navigation/main shell còn là base/placeholder; auth hiện gọi Practice API. Có thêm config Kèo và Hilt entry points, chưa có toàn bộ màn hình Flutter được chuyển sang Compose.

### Sửa và kiểm chứng trong lượt tiếp quản

1. Chọn `credentials 1.3.0` và `googleid 1.1.1` tương thích `compileSdk 34`. Lần chạy ban đầu fail vì `credentials 1.6.0` yêu cầu SDK 35; metadata AAR của 1.3.0 công bố `minCompileSdk=34`.
2. Bật core library desugaring tại `:app` và `:composition`, dùng `desugar_jdk_libs 2.0.3` để hỗ trợ `Clock/Instant` trên minSdk 24. Lint trước sửa báo 5 lỗi NewApi. Tham khảo [Android Java API desugaring](https://developer.android.com/studio/write/java8-support).
3. Tách repository/config entry point và [use case entry point](../../app/src/main/java/com/uzuu/letplay/di/KeoUseCaseEntryPoint.kt) để đáp ứng Detekt; không thay threshold hoặc thêm suppression.
4. Thêm [KeoStorageTest](../../composition/src/test/java/com/uzuu/letplay/composition/KeoStorageTest.kt): restore session, logout xóa token lưu bền vững, expiry đúng biên, JSON hỏng và token guest theo phòng.
5. Test token JSON chứa null đã tái hiện NullPointerException trong `EncryptedRoomTokenStorage`; sửa decoder bỏ entry null, vẫn giữ token hợp lệ của phòng khác.
6. Thêm [KeoDiGraphTest](../../app/src/test/java/com/uzuu/letplay/di/KeoDiGraphTest.kt): resolve repository/use case qua Hilt, scope singleton, runtime config và đọc local settings qua use case.
7. Chỉnh nguồn xác nhận ở mục 1/8: Guest + Account và RoomStatus đang theo source Flutter, không gán thành câu trả lời riêng của người dùng.

### Kiểm tra

- Đã chạy `.\gradlew.bat :domain:test :data:test :shared:test --console=plain`: **PASS**; một số task dùng output UP-TO-DATE.
- Đã fetch lại `/v3/api-docs`: OpenAPI 3.1.0, 81 paths, 92 operations. Đây là kiểm tra contract được công bố, không phải test 92 luồng thật.
- Lần `qualityCheck` ban đầu: **FAIL** AAR metadata; sau sửa dependency: build hai APK và unitTest qua, còn FAIL lint/desugaring, Detekt entry point và format.
- Test storage mới trước sửa null: **FAIL**, 5 tests với 1 NullPointerException. Sau sửa: **PASS**, 5 tests, 0 failures/errors. Test Hilt graph mới: **PASS** ở cả devDebug và prodDebug.
- `spotlessApply`: **PASS**; áp format của repo.
- Gate cuối `.\gradlew.bat qualityCheck --continue --console=plain`: **PASS**, BUILD SUCCESSFUL trong 41 giây; 263 tasks (19 executed, 244 UP-TO-DATE). Bao gồm Spotless, Detekt, architecture/module boundaries, TestKit/plugin validation, unitTest, lint và assemble hai debug flavor. Đây là kết quả của snapshot hiện tại, chưa phải nghiệm thu đầy đủ migration.
- Lint lỗi implicit cast ZoneOffset trong test đã được xử lý bằng ZoneId trực tiếp; không thêm suppression/baseline. Lint còn warnings; xem reports trong app/build/reports và composition/build/reports. Kết quả pass không có nghĩa đã sạch mọi warning.
- Android Studio Gradle Sync: **PASS** (`Sync finished successfully`).
- `git diff --check`: **PASS**. File requirements không bị ignore. Chưa stage/commit/push các thay đổi trong lượt tiếp quản.
- Chưa kiểm chứng end-to-end với server, Google Sign-In trên thiết bị, Android Keystore thật, camera/permission/lifecycle hoặc hình ảnh UI. Test storage tiêm SharedPreferences thường để kiểm tra persistence; không chứng minh lớp mã hóa trên thiết bị đã hoạt động.

### Công việc tiếp theo

1. Đối chiếu chi tiết payload/enum/validation/idempotency của các repository/use cases với Flutter và Swagger; test hiện có không chứng minh mọi operation đã khớp. Đặc biệt kiểm tra auth response thiếu/sai field và session hết hạn khi cold start.
2. Chuyển onboarding, account login/register/Google/guest entry và main shell sang Compose; giữ Practice samples tách biệt. Nối preference EN/VI, dark mode và session gating với nguồn token thật.
3. Chuyển Rooms/preview/join/detail (planning, schedule, finance, album, members, SSE), rồi Camera/Moments/Timeline, Friends/DM, Notifications/Settings. Đọc màn Flutter tương ứng trước mỗi phần.
4. Kiểm tra trên emulator/thiết bị và chạy gate sau mỗi nhóm hoàn chỉnh. Các câu hỏi backend mục 6 vẫn mở; không cần coi toàn bộ frontend bị chặn bởi các phần chưa ảnh hưởng.

## 10. Đợt tiếp tục — entry, auth và main shell

Yêu cầu: người dùng nói “tiếp tục đi”, tiếp nối kế hoạch chuyển từ Flutter. Đợt này nối onboarding 3 trang, login/register/Google/guest entry, lưu theme/ngôn ngữ và main shell. Nguồn trực tiếp: Flutter `ui/onboarding/onboarding_content.dart`, `onboarding_page.dart`, `ui/login/login_content.dart`, `bloc/login_bloc.dart`, `ui/main/main_page.dart`, `bloc/main_bloc.dart`.

- Hoàn tất/bỏ qua onboarding chỉ chuyển login sau khi lưu first-launch thành công; Back từ trang sau quay về trang trước.
- Email và Google đăng nhập Kèo, không dùng token/session Practice. Chặn submit lặp, giữ lỗi inline, không tự retry mutation, không lưu password vào SavedState/Bundle/log. Google bị hủy không gửi request đăng nhập backend.
- Google client ID ưu tiên build config, fallback `GET /api/system/public-config` như Flutter. Token credential chỉ chuyển tới `POST /api/auth/google`; backend chịu trách nhiệm xác minh.
- Guest từ root login vào main; từ login được mở trong app thì quay lại màn trước. Guest không giả lập account session.
- Startup đối chiếu session local còn hiệu lực; không chỉ tin cờ isLoggedIn. Ngôn ngữ EN/VI và dark mode áp dụng toàn app, lưu qua repository/use case hiện có.
- Main shell dùng thứ tự hiển thị Home → Kèo → Tin nhắn → Thời gian, lưu tab khi rotation, ẩn bottom bar khi bàn phím mở và nhận unread count từ API. Các tab chức năng chưa chuyển trong đợt này phải ghi đúng là chưa triển khai; bỏ dữ liệu phòng demo khỏi luồng chính.
- Phần appearance/account trong Settings phục vụ đổi ngôn ngữ/theme và đăng nhập/đăng xuất; phần Friends/blocked/requests tiếp tục ở đợt social.
- Hợp đồng backend hiện có đủ cho phạm vi này. Không đề xuất API mới; các câu hỏi backend tại mục 6 vẫn giữ nguyên. Cần cấu hình OAuth Android package/SHA phù hợp để kiểm chứng Google trên thiết bị.

### Direction contract

- Mode: Operate. THESIS: giữ đúng trải nghiệm Flutter khi bước vào Kèo, ưu tiên thao tác và trạng thái rõ ràng.
- OWN-WORLD: giữ theme xanh/nền kem, vector brand và tokens hiện có; dark theme dùng màu theo role, không sinh design system khác.
- STORY: giới thiệu tạo kèo/lịch/kỷ niệm → xác thực hoặc khám phá dạng khách → main shell; theme/ngôn ngữ đổi trực tiếp.
- FIRST VIEWPORT: brand ở trên; onboarding có minh họa UI mẫu và nút Next/Skip; login có Google trước email, lỗi inline và guest ở cuối. Nội dung cuộn và giới hạn chiều rộng tương ứng Flutter.
- FORM: seed: none (pinned), yêu cầu “y như bên Flutter”; giữ cấu trúc tham chiếu, dùng Compose/Material 3 và insets Android.
- FINISH: kiểm tra trạng thái, bản dịch, navigation, qualityCheck và render/thiết bị; ghi rõ phần chưa kiểm chứng. Native không chạy detector HTML/CSS. Không đổi các tài liệu design toàn cục ngoài phạm vi migration.
