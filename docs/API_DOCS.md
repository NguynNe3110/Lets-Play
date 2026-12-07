# Let's Play API Documentation (Dành cho đội FE App & Web)

Tài liệu được mang từ project nguồn, mô tả **88 endpoints** của **Let's Play Backend** (Spring Boot, Java 17, PostgreSQL). Bản nguồn ghi rằng nội dung được tổng hợp từ source backend; checkout Kotlin này không chứa source backend để xác minh nhận định đó. Giữ các endpoint/schema bên dưới làm contract tham chiếu, chưa coi là bằng chứng backend runtime hoặc client Kotlin đã tích hợp. Ngày/commit backend tương ứng: **[cần xác nhận]**.

> **Đối chiếu tại base Kotlin — 2026-12-07:** Đọc [đặc tả thống nhất](LetsPlay-Spec/UNIFIED-SPEC.md) cho nghiệp vụ đã chốt và nguồn xác nhận. Auth mẫu là Practice API, được wiring qua `AuthNetworkModule`/`AuthRepositoryModule` trong `composition`, không phải auth Kèo; xem [kiến trúc và DI](architecture.md). Khác biệt contract/nghiệp vụ cần được ghi nhận riêng, không tự sửa endpoint hoặc yêu cầu để làm chúng khớp.

| Điểm cần xác nhận | Mô tả trong tài liệu này | Nghiệp vụ/giới hạn cần đối chiếu |
| --- | --- | --- |
| Settlement (API 47–48) | Tạo `PAID` ngay; receiver hoặc host xác nhận `PAID` | Đặc tả REQ-17 yêu cầu sender báo `PENDING`, receiver xác nhận. Cần backend xác nhận contract/version và hướng xử lý khoảng lệch |
| Guest (mục 1.3) | Mô tả room token và unified guest identity | Đặc tả REQ-01 yêu cầu account cho luồng mới, giữ guest legacy. Backend chấp nhận guest không tự cấp yêu cầu UI guest mặc định |
| Mã kết bạn (API 74) | Nhận `targetAccountId` | [Yêu cầu mã 6 chữ số/link/QR](requirements/more-required.md) còn cần cơ chế mapping được xác nhận |

`docs/openapi.yaml` được nhắc trong bản nguồn nhưng chưa có trong checkout này. Chỉ import Swagger/Postman khi có file contract đúng version do backend cung cấp; không tự tạo OpenAPI rồi coi là backend đã xác nhận. Phần chỉnh lý này không thay đổi endpoint, payload hoặc mã lỗi bên dưới.

---

## Mục lục

- [1. Tổng quan & Hướng dẫn Tích hợp App](#1-tổng-quan--hướng-dẫn-tích-hợp-app)
  - [1.1. Base URL & Headers chung](#11-base-url--headers-chung)
  - [1.2. Quy ước Kiểu dữ liệu & Thời gian](#12-quy-ước-kiểu-dữ-liệu--thời-gian)
  - [1.3. Cơ chế Xác thực & Quản lý Token (3 chế độ)](#13-cơ-chế-xác-thực--quản-lý-token-3-chế-độ)
  - [1.4. Cấu trúc Lỗi chuẩn](#14-cấu-trúc-lỗi-chuẩn)
  - [1.5. Luồng Realtime SSE](#15-luồng-realtime-sse)
- [2. Bảng Tra cứu Nhanh Toàn bộ 88 Endpoints](#2-bảng-tra-cứu-nhanh-toàn-bộ-88-endpoints)
- [3. Đặc tả Chi tiết Từng Nhóm Nghiệp vụ](#3-đặc-tả-chi-tiết-từng-nhóm-nghiệp-vụ)
  - [Nhóm 01 — Hệ thống & Cấu hình công khai (4 API)](#nhóm-01--hệ-thống--cấu-hình-công-khai-4-api)
  - [Nhóm 02 — Tài khoản & Xác thực (6 API)](#nhóm-02--tài-khoản--xác-thực-6-api)
  - [Nhóm 03 — Phòng: Quản lý, Thành viên & SSE (11 API)](#nhóm-03--phòng-quản-lý-thành-viên--sse-11-api)
  - [Nhóm 04 — Phòng: Đề xuất, Bình chọn Borda & Lịch trình (9 API)](#nhóm-04--phòng-đề-xuất-bình-chọn-borda--lịch-trình-9-api)
  - [Nhóm 05 — Phòng: Poll Khung giờ rảnh / Availability (5 API)](#nhóm-05--phòng-poll-khung-giờ-rảnh--availability-5-api)
  - [Nhóm 06 — Phòng: Kế hoạch, Điểm danh, Đi chung xe & Phối hợp (6 API)](#nhóm-06--phòng-kế-hoạch-điểm-danh-đi-chung-xe--phối-hợp-6-api)
  - [Nhóm 07 — Phòng: Sổ chi tiêu, Chia tiền & Quyết toán (7 API)](#nhóm-07--phòng-sổ-chi-tiêu-chia-tiền--quyết-toán-7-api)
  - [Nhóm 08 — Phòng: Thông báo & Liên kết Google Calendar (4 API)](#nhóm-08--phòng-thông-báo--liên-kết-google-calendar-4-api)
  - [Nhóm 09 — Media & Lưu trữ Ảnh (3 API)](#nhóm-09--media--lưu-trữ-ảnh-3-api)
  - [Nhóm 10 — Khoảnh khắc (Moments) & Bảng tin Ảnh bạn bè (6 API)](#nhóm-10--khoảnh-khắc-moments--bảng-tin-ảnh-bạn-bè-6-api)
  - [Nhóm 11 — Album Phòng, Cảm xúc & Bình luận Ảnh (12 API)](#nhóm-11--album-phòng-cảm-xúc--bình-luận-ảnh-12-api)
  - [Nhóm 12 — Bạn bè, Chặn người dùng & Nhắn tin trực tiếp DM (15 API)](#nhóm-12--bạn-bè-chặn-người-dùng--nhắn-tin-trực-tiếp-dm-15-api)

---

## 1. Tổng quan & Hướng dẫn Tích hợp App

### 1.1. Base URL & Headers chung

| Môi trường | Base URL | Ghi chú |
| --- | --- | --- |
| Local (Web / iOS Simulator) | `http://localhost:8082` | Cổng mặc định `8082` (cấu hình qua `SERVER_PORT`) |
| Local (Android Emulator) | `http://10.0.2.2:8082` | Trỏ về loopback máy host |
| Production / Staging | `https://<your-domain>` | Cấu hình theo domain deploy |

Headers chuẩn:
- `Content-Type: application/json` (cho tất cả request có body JSON).
- `Content-Type: multipart/form-data` (chỉ dùng cho `POST /api/media/upload`).
- `Authorization: Bearer <accessToken>` (với các endpoint yêu cầu xác thực).

CORS mặc định cho phép mọi origin (`*`) với các method `GET, POST, PUT, PATCH, DELETE, OPTIONS, HEAD` và expose các header `Authorization, X-Guest-Id, X-Guest-Token, Last-Event-ID, X-Internal-Ping-Key`.

---

### 1.2. Quy ước Kiểu dữ liệu & Thời gian

Đội App FE cần parse/serialize đúng định dạng Jackson mặc định của Spring Boot để tránh lỗi JSON:

| Kiểu Java | Định dạng JSON | Ví dụ |
| --- | --- | --- |
| `Instant` | Chuỗi ISO-8601 UTC (có `Z`) | `"2026-11-26T11:15:30.123Z"` |
| `LocalDate` | `"YYYY-MM-DD"` | `"2026-12-05"` |
| `LocalTime` | `"HH:mm:ss"` (khi gửi có thể là `"HH:mm"` hoặc `"HH:mm:ss"`) | `"19:30:00"` |
| `LocalDateTime` | `"YYYY-MM-DDTHH:mm:ss"` (không có `Z` hay offset) | `"2026-12-05T19:30:00"` |
| `UUID` | Chuỗi UUID v4 | `"550e8400-e29b-41d4-a716-446655440000"` |
| Tiền tệ (`long`) | Số nguyên VNĐ (không dấu chấm/phẩy) | `150000` |

---

### 1.3. Cơ chế Xác thực & Quản lý Token (3 chế độ)

Hệ thống hỗ trợ song song **người dùng đã đăng nhập (Account)** và **người dùng vãng lai (Guest)**. App cần phân biệt rõ 3 chế độ sau:

1. **Account Session Token** (hạn **30 ngày**):
   - Nhận được từ `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/google`.
   - Gửi qua `Authorization: Bearer <accountAccessToken>`.
   - **Bắt buộc** cho `/api/auth/me`, `/api/auth/rooms`, `/api/auth/logout`, `/api/rooms/{roomId}/claim`.

2. **Guest Room Membership Token** (gắn theo từng phòng, không hết hạn theo thời gian):
   - App tự sinh và lưu cố định một `guestId` (UUID v4) trên thiết bị. Mỗi lần bấm tạo phòng mới, sinh một `requestId` (UUID v4) để chống tạo trùng (idempotency).
   - **QUY TẮC SỐNG CÒN KHI LƯU TOKEN:**
     - Khi gọi `POST /api/rooms` hoặc `POST /api/rooms/join` **không kèm** `Authorization`: BE trả về `accessToken` trong `RoomResponse` **chỉ một lần duy nhất** (DB chỉ giữ SHA-256 hash; mọi lần gọi `GET /api/rooms/{roomId}` sau đó trường `accessToken` sẽ là `null`). App **phải lưu ngay** cặp `roomId -> guestAccessToken` vào Secure Storage / Keychain / EncryptedSharedPreferences!
     - Nếu gọi `POST /api/rooms` hoặc `POST /api/rooms/join` **có kèm** `Authorization: Bearer <accountAccessToken>`: trường `accessToken` trả về là `null`, và App dùng chính `accountAccessToken` để thao tác với phòng đó.
   - Mọi API dưới `/api/rooms/{roomId}/**` chấp nhận `Authorization: Bearer <token>` là **Guest Token của phòng đó HOẶC Account Session Token** của tài khoản đã tham gia/claim phòng đó.
   - **Đồng bộ phòng khách lên tài khoản:** Sau khi Guest đăng nhập tài khoản, gọi `POST /api/rooms/{roomId}/claim` với `Authorization: Bearer <accountToken>` và header `X-Guest-Token: <guestToken>` (hỗ trợ cả header cũ `X-Guest-Access-Token`).
   - **Lấy tất cả phòng của tôi (hợp nhất):** Gọi `GET /api/rooms/mine` kèm `Authorization: Bearer <accountToken>` (nếu có) và/hoặc `X-Guest-Token: <token>` / `X-Guest-Tokens: token1,token2`.

3. **Unified Identity (`PhotoAuthService`) cho Media, Moments, Albums, Friends, Chat**:
   - Chấp nhận `Authorization: Bearer <token>` là **Account Session Token** HOẶC **Guest Room Membership Token**.
   - Nếu là Guest Token chưa gắn tài khoản, BE tự động tạo một tài khoản ẩn (`guest-<membershipId>@guest.letsplay`) và gắn vào membership đó để người dùng vẫn đăng ảnh, thả cảm xúc, bình luận, kết bạn và nhắn tin 1-1 bình thường.

---

### 1.4. Cấu trúc Lỗi chuẩn

Mọi lỗi từ BE đều trả về JSON thống nhất từ `ApiExceptionHandler`:

```json
{
  "code": "400 BAD_REQUEST",
  "message": "Thông báo tiếng Việt có thể hiển thị trực tiếp cho người dùng."
}
```

| HTTP Status | `code` trả về | Ý nghĩa thường gặp |
| --- | --- | --- |
| `400` | `VALIDATION_ERROR` | Sai validation DTO (`@NotBlank`, `@Size`, `@Positive`, `@Email`, ...) |
| `400` | `INVALID_REQUEST` | JSON sai cú pháp hoặc không đọc được body |
| `400` | `400 BAD_REQUEST` | Dữ liệu nghiệp vụ sai (ví dụ: tổng shares != totalAmount, tọa độ ngoài phạm vi) |
| `401` | `401 UNAUTHORIZED` | Thiếu token, token hết hạn hoặc không hợp lệ |
| `403` | `403 FORBIDDEN` | Không đủ quyền (ví dụ: chỉ HOST mới được làm, hoặc bị chặn user) |
| `404` | `404 NOT_FOUND` / `NOT_FOUND` | Không tìm thấy phòng, đề xuất, khoản chi, tin nhắn, hoặc sai route |
| `409` | `409 CONFLICT` | Xung đột trạng thái (phòng đã đóng/hủy, album chỉ xem, đã có settlement `PAID`, ...) |
| `413` | `413 PAYLOAD_TOO_LARGE` | File ảnh upload vượt quá `10MB` |
| `415` | `415 UNSUPPORTED_MEDIA_TYPE` | File upload không phải định dạng `image/*` |
| `422` | `422 UNPROCESSABLE_ENTITY` | Không thể xử lý nghiệp vụ (tự chat với chính mình, bình luận ảnh cá nhân) |
| `500` | `INTERNAL_ERROR` | Lỗi hệ thống không mong muốn |
| `503` | `503 SERVICE_UNAVAILABLE` | Không sinh được mã mời phòng lúc này |

---

### 1.5. Luồng Realtime SSE

Endpoint: `GET /api/rooms/{roomId}/events` (`Accept: text/event-stream`).

> **Lưu ý cho Mobile App (iOS/Android/Flutter/React Native):** `EventSource` mặc định trên web không cho truyền custom header `Authorization`. Trên Mobile App, hãy dùng thư viện SSE hỗ trợ custom HTTP headers (ví dụ: `okhttp-sse` trên Android, `LDSwiftEventSource` trên iOS, `react-native-sse` trên RN, `flutter_client_sse` trên Flutter) để truyền:
> - `Authorization: Bearer <token>`
> - `Last-Event-ID: <lastKnownRevision>` (khi reconnect để nhận bù sự kiện nếu revision thay đổi).

Các event nhận được trên stream:

1. **`ready`** (gửi ngay khi kết nối thành công):
   - `id`: `<latestRevision>`
   - `data`: `{"roomId":"...","revision":5}`
2. **`room.updated`** (khi dữ liệu phòng, đề xuất, vote, khung giờ, kế hoạch, điểm danh, chi tiêu... thay đổi):
   - `id`: `<newRevision>`
   - `data`: `{"roomId":"...","revision":6,"changedAt":"2026-11-26T11:20:00Z"}`
   - **Hành động của App:** Gọi lại `GET /api/rooms/{roomId}` (và gọi thêm `/collaboration` hoặc `/expenses` nếu user đang mở màn hình tương ứng).
3. **`room.presence`** (khi thành viên vào/rời stream realtime):
   - `id`: `<revision>`
   - `data`: `{"roomId":"...","membershipId":"...","online":true,"onlineMembershipIds":["m1","m2"],"revision":6,"changedAt":"..."}`
   - **Hành động của App:** Cập nhật trạng thái online của thành viên ngay trên UI mà không cần gọi lại API.
4. **`room.proposal-created`** (khi có đề xuất mới):
   - `data`: `{"roomId":"...","proposalId":"...","title":"Đi ăn lẩu","createdAt":"..."}`
   - **Hành động của App:** Hiển thị banner/toast thông báo nhanh trong phòng.
5. **`:keep-alive`** (SSE comment định kỳ mỗi 15 giây để giữ kết nối không bị timeout).

---

## 2. Bảng Tra cứu Nhanh Toàn bộ 88 Endpoints

| # | Method | Endpoint | Auth | Mô tả ngắn |
| --- | --- | --- | --- | --- |
| 1 | `GET` | `/api/system/public-config` | Không | Lấy `vapidPublicKey` và `googleClientId` |
| 2 | `GET` | `/api/system/health` | Không | Health check API & DB |
| 3 | `GET` | `/api/system/cron-ping` | Không | Ping công khai cho cron giữ server |
| 4 | `GET` | `/api/system/self-ping` | Internal Key | Self-ping nội bộ (App không gọi) |
| 5 | `POST` | `/api/auth/register` | Không | Đăng ký tài khoản email/mật khẩu |
| 6 | `POST` | `/api/auth/login` | Không | Đăng nhập email/mật khẩu |
| 7 | `POST` | `/api/auth/google` | Không | Đăng nhập bằng Google ID token |
| 8 | `GET` | `/api/auth/me` | Account | Lấy hồ sơ tài khoản hiện tại |
| 9 | `GET` | `/api/auth/rooms` | Account | Danh sách phòng đã lưu của tài khoản |
| 10 | `POST` | `/api/auth/logout` | Account | Đăng xuất phiên hiện tại |
| 11 | `POST` | `/api/rooms` | Không / Account | Tạo phòng mới (cấp Guest Token nếu chưa login) |
| 12 | `POST` | `/api/rooms/preview` | Không | Xem trước thông tin phòng qua mã mời |
| 13 | `POST` | `/api/rooms/join` | Không / Account | Tham gia phòng bằng mã mời |
| 14 | `GET` | `/api/rooms/mine` | Account / Guest Header | Hợp nhất danh sách phòng tài khoản & khách |
| 15 | `GET` | `/api/rooms/{roomId}` | Room Member | Lấy toàn bộ thông tin chi tiết phòng |
| 16 | `POST` | `/api/rooms/{roomId}/claim` | Account + `X-Guest-Token` | Lưu phòng khách vào tài khoản |
| 17 | `POST` | `/api/rooms/{roomId}/leave` | Room Member | Rời phòng |
| 18 | `DELETE` | `/api/rooms/{roomId}/members/{membershipId}` | HOST | Mời thành viên ra khỏi phòng |
| 19 | `POST` | `/api/rooms/{roomId}/end` | HOST | Kết thúc chuyến đi (`ENDED`) |
| 20 | `POST` | `/api/rooms/{roomId}/reopen` | HOST | Mở lại phòng đã kết thúc (`OPEN`) |
| 21 | `GET` | `/api/rooms/{roomId}/events` | Room Member | Stream SSE realtime phòng |
| 22 | `POST` | `/api/rooms/{roomId}/proposals` | Room Member | Thêm đề xuất hoạt động |
| 23 | `PUT` | `/api/rooms/{roomId}/proposals/{proposalId}` | Tác giả / HOST | Sửa đề xuất (xóa phiếu cũ của đề xuất) |
| 24 | `DELETE` | `/api/rooms/{roomId}/proposals/{proposalId}` | Tác giả / HOST | Xóa đề xuất |
| 25 | `PUT` | `/api/rooms/{roomId}/proposals/{proposalId}/my-vote` | Room Member | Bình chọn 3 mức (0, 1, 2) tính điểm Borda |
| 26 | `POST` | `/api/rooms/{roomId}/proposals/{proposalId}/vote` | Room Member | Bật/tắt bình chọn (Legacy, chỉ ở `VOTING`) |
| 27 | `POST` | `/api/rooms/{roomId}/proposals/{proposalId}/comments` | Room Member | Bình luận ẩn danh vào đề xuất |
| 28 | `POST` | `/api/rooms/{roomId}/phase` | HOST | Đổi giai đoạn (`COLLECTING`/`VOTING`/`FINALIZED`) |
| 29 | `PUT` | `/api/rooms/{roomId}/itinerary` | HOST | Chốt lịch trình nhiều chặng |
| 30 | `PUT` | `/api/rooms/{roomId}/proposals/{proposalId}/completion` | Member / HOST | Đánh dấu hoàn thành hoặc bỏ qua chặng |
| 31 | `PUT` | `/api/rooms/{roomId}/availability/options` | HOST | Thiết lập tiêu đề & các mốc giờ poll |
| 32 | `POST` | `/api/rooms/{roomId}/availability/slots` | Room Member | Đề xuất thêm khung giờ mới |
| 33 | `PUT` | `/api/rooms/{roomId}/availability` | Room Member | Cập nhật các khung giờ rảnh của tôi |
| 34 | `POST` | `/api/rooms/{roomId}/availability/{slotId}/comments` | Room Member | Bình luận ẩn danh vào khung giờ |
| 35 | `POST` | `/api/rooms/{roomId}/availability/{slotId}/select` | HOST | Chốt ngày giờ chính thức theo khung giờ |
| 36 | `PUT` | `/api/rooms/{roomId}/plan` | HOST | Sửa kế hoạch, tọa độ, thời tiết hoặc hủy/mở lại |
| 37 | `PUT` | `/api/rooms/{roomId}/attendance` | Room Member | Cập nhật trạng thái tham gia |
| 38 | `PUT` | `/api/rooms/{roomId}/meetup-point` | Room Member | Đặt tọa độ điểm hẹn xuất phát chung |
| 39 | `PUT` | `/api/rooms/{roomId}/preferences` | Room Member | Lưu sở thích & khoảng ngân sách |
| 40 | `PUT` | `/api/rooms/{roomId}/ride` | Room Member | Khai báo xe, số chỗ trống & điểm đón |
| 41 | `GET` | `/api/rooms/{roomId}/collaboration` | Room Member | Lấy điểm danh, sở thích, xe, thông báo, lịch sử |
| 42 | `GET` | `/api/rooms/{roomId}/expenses` | Room Member | Xem toàn bộ sổ chi tiêu, số dư & audit log |
| 43 | `GET` | `/api/rooms/{roomId}/my-expenses` | Room Member | Xem sổ chi tiêu & số dư cá nhân |
| 44 | `POST` | `/api/rooms/{roomId}/expenses` | Room Member | Thêm khoản chi (nhiều người trả/chia) |
| 45 | `PUT` | `/api/rooms/{roomId}/expenses/{expenseId}` | Room Member | Sửa khoản chi |
| 46 | `DELETE` | `/api/rooms/{roomId}/expenses/{expenseId}` | Room Member | Xóa khoản chi (vẫn ghi audit log) |
| 47 | `POST` | `/api/rooms/{roomId}/settlements` | Room Member | Ghi nhận chuyển tiền thanh toán giữa 2 người |
| 48 | `PUT` | `/api/rooms/{roomId}/settlements/{settlementId}` | Người nhận / HOST | Đổi trạng thái settlement (`PAID`/`PENDING`) |
| 49 | `POST` | `/api/rooms/{roomId}/push-subscriptions` | Room Member | Đăng ký Web Push VAPID |
| 50 | `POST` | `/api/rooms/{roomId}/notifications/read` | Room Member | Đánh dấu tất cả thông báo phòng đã đọc |
| 51 | `GET` | `/api/rooms/{roomId}/calendar-link` | Room Member | Lấy Google Calendar `eventId` đã lưu |
| 52 | `PUT` | `/api/rooms/{roomId}/calendar-link` | Room Member | Lưu Google Calendar `eventId` |
| 53 | `POST` | `/api/media/upload` | Unified Auth | Upload ảnh (`multipart/form-data`, max 10MB) |
| 54 | `GET` | `/api/media-assets/{mediaAssetId}` | Unified Auth | Lấy thông tin chi tiết media asset |
| 55 | `GET` | `/api/media/files/{filename}` | Không | Tải/hiển thị file ảnh lưu local |
| 56 | `POST` | `/api/moments` | Unified Auth | Đăng khoảnh khắc lên phòng và/hoặc cá nhân |
| 57 | `POST` | `/api/moments/{id}/placements` | Unified Auth | Chia sẻ thêm nơi đăng cho khoảnh khắc |
| 58 | `GET` | `/api/me/moments` | Unified Auth | Thư viện tất cả khoảnh khắc của tôi |
| 59 | `GET` | `/api/moments/{id}` | Unified Auth | Chi tiết một khoảnh khắc của tôi |
| 60 | `DELETE` | `/api/moments/{id}` | Unified Auth | Xóa khoảnh khắc khỏi mọi nơi |
| 61 | `GET` | `/api/photo-feed` | Unified Auth | Bảng tin ảnh cá nhân từ mình & bạn bè |
| 62 | `GET` | `/api/rooms/{roomId}/album` | Không | Lấy/tạo thông tin album của phòng |
| 63 | `GET` | `/api/albums/{albumId}/photos` | Unified Auth | Danh sách ảnh trong album phòng |
| 64 | `PATCH` | `/api/albums/{albumId}/post-end-policy` | HOST | Thiết lập chính sách album sau khi kết thúc |
| 65 | `DELETE` | `/api/placements/{placementId}` | Tác giả / HOST | Gỡ ảnh khỏi album |
| 66 | `PUT` | `/api/placements/{placementId}/my-reaction` | Unified Auth | Thả cảm xúc vào ảnh (`HEART`, `LAUGH`, ...) |
| 67 | `DELETE` | `/api/placements/{placementId}/my-reaction` | Unified Auth | Hủy cảm xúc của tôi trên ảnh |
| 68 | `POST` | `/api/placements/{placementId}/comments` | Unified Auth | Bình luận vào ảnh trong phòng |
| 69 | `GET` | `/api/placements/{placementId}/comments` | Unified Auth | Danh sách bình luận trên ảnh |
| 70 | `DELETE` | `/api/photo-comments/{commentId}` | Tác giả / HOST | Xóa bình luận trên ảnh |
| 71 | `POST` | `/api/albums/{albumId}/comments` | Unified Auth | Bình luận chung cho cả album phòng |
| 72 | `GET` | `/api/albums/{albumId}/comments` | Unified Auth | Danh sách bình luận chung của album |
| 73 | `DELETE` | `/api/album-comments/{commentId}` | Tác giả / HOST | Xóa bình luận chung của album |
| 74 | `POST` | `/api/friends/requests` | Unified Auth | Gửi lời mời kết bạn |
| 75 | `GET` | `/api/friends/requests` | Unified Auth | Danh sách lời mời kết bạn (`incoming`, `outgoing`) |
| 76 | `PUT` | `/api/friends/requests/{requestId}/accept` | Unified Auth | Đồng ý lời mời kết bạn |
| 77 | `PUT` | `/api/friends/requests/{requestId}/reject` | Unified Auth | Từ chối lời mời kết bạn |
| 78 | `GET` | `/api/friends` | Unified Auth | Danh sách bạn bè |
| 79 | `POST` | `/api/users/{userId}/block` | Unified Auth | Chặn người dùng |
| 80 | `DELETE` | `/api/users/{userId}/block` | Unified Auth | Bỏ chặn người dùng |
| 81 | `GET` | `/api/users/blocked` | Unified Auth | Danh sách người dùng đã chặn |
| 82 | `POST` | `/api/conversations/direct` | Unified Auth | Mở hoặc tạo cuộc trò chuyện 1-1 |
| 83 | `GET` | `/api/conversations` | Unified Auth | Danh sách cuộc trò chuyện của tôi |
| 84 | `GET` | `/api/conversations/{conversationId}/messages` | Unified Auth | Lịch sử tin nhắn trong cuộc trò chuyện |
| 85 | `POST` | `/api/conversations/{conversationId}/messages` | Unified Auth | Gửi tin nhắn (có thể đính kèm ảnh) |
| 86 | `PUT` | `/api/conversations/{conversationId}/read-watermark` | Unified Auth | Cập nhật mốc tin nhắn đã đọc |
| 87 | `POST` | `/api/messages/{messageId}/recall` | Unified Auth | Thu hồi tin nhắn đã gửi |
| 88 | `GET` | `/api/me/unread-summary` | Unified Auth | Tổng số tin nhắn chưa đọc |

---

## 3. Đặc tả Chi tiết Từng Nhóm Nghiệp vụ

### Nhóm 01 — Hệ thống & Cấu hình công khai (4 API)

#### 1. `GET /api/system/public-config`
Lấy cấu hình client công khai cho Google Sign-In và Web Push.
- **Auth:** Không.
- **Response `200 OK`:**
```json
{
  "vapidPublicKey": "BEl62iUYgUivxIkv69yViEuiBIa-Ib9-SkvMeAtA3LFg...",
  "googleClientId": "1234567890-abcxyz.apps.googleusercontent.com"
}
```

#### 2. `GET /api/system/health`
Kiểm tra trạng thái API và kết nối PostgreSQL.
- **Auth:** Không.
- **Response `200 OK`:**
```json
{
  "status": "ok",
  "database": true
}
```

#### 3. `GET /api/system/cron-ping`
Endpoint công khai cho cron bên ngoài (UptimeRobot, cron-job.org) giữ server không ngủ.
- **Auth:** Không.
- **Response `200 OK`:**
```json
{
  "status": "ok",
  "source": "CRON",
  "lastPingAt": "2026-11-26T11:00:00Z",
  "pingCount": 42
}
```

#### 4. `GET /api/system/self-ping`
Endpoint nội bộ được backend tự gọi mỗi 5 phút. **App FE không cần gọi endpoint này.**
- **Header:** `X-Internal-Ping-Key: <internal-key>` (thiếu hoặc sai trả `403 FORBIDDEN`).

---

### Nhóm 02 — Tài khoản & Xác thực (6 API)

#### 5. `POST /api/auth/register`
Đăng ký tài khoản mới bằng email và mật khẩu.
- **Auth:** Không.
- **Request Body:**
```json
{
  "email": "user@example.com",
  "password": "Password123",
  "displayName": "Minh Anh"
}
```
  - `email`: bắt buộc, định dạng email, tối đa `254` ký tự (BE tự trim và lowercase).
  - `password`: bắt buộc, `8..72` ký tự.
  - `displayName`: bắt buộc, tối đa `60` ký tự.
- **Response `201 CREATED`:**
```json
{
  "accessToken": "opaque-base64url-token...",
  "expiresAt": "2026-12-26T11:15:30.123Z",
  "account": {
    "id": "a1b2c3d4-...",
    "email": "user@example.com",
    "displayName": "Minh Anh"
  }
}
```
- **Lỗi:** `409 CONFLICT` nếu email đã được đăng ký.

#### 6. `POST /api/auth/login`
Đăng nhập bằng email và mật khẩu.
- **Auth:** Không.
- **Request Body:**
```json
{
  "email": "user@example.com",
  "password": "Password123"
}
```
- **Response `200 OK`:** Giống `POST /api/auth/register`.
- **Lỗi:** `401 UNAUTHORIZED` nếu email hoặc mật khẩu sai.

#### 7. `POST /api/auth/google`
Đăng nhập hoặc tự tạo tài khoản bằng Google ID token.
- **Auth:** Không.
- **Request Body:**
```json
{
  "credential": "<google_id_token_from_google_sign_in_sdk>"
}
```
- **Response `200 OK`:** Giống `POST /api/auth/register`.
- **Lưu ý nghiệp vụ:**
  - Google ID token phải được xác minh `email_verified = true`.
  - Nếu email `@gmail.com` hoặc Google Workspace (`hd` claim) đã tồn tại bằng mật khẩu trước đó, BE tự liên kết Google vào tài khoản đó.
  - Nếu email thuộc tên miền khác đã tồn tại bằng mật khẩu, BE trả `409 CONFLICT` để chống chiếm tài khoản.

#### 8. `GET /api/auth/me`
Lấy thông tin tài khoản đang đăng nhập.
- **Auth:** `Authorization: Bearer <accountAccessToken>`
- **Response `200 OK`:**
```json
{
  "id": "a1b2c3d4-...",
  "email": "user@example.com",
  "displayName": "Minh Anh"
}
```

#### 9. `GET /api/auth/rooms`
Danh sách các phòng đã gắn với tài khoản hiện tại.
- **Auth:** `Authorization: Bearer <accountAccessToken>`
- **Response `200 OK`:**
```json
[
  {
    "id": "room-uuid",
    "name": "Đi Đà Lạt cuối tuần",
    "inviteCode": "ABC123",
    "phase": "VOTING",
    "status": "OPEN",
    "eventDate": "2026-12-05",
    "eventTime": "08:00:00",
    "region": "Đà Lạt",
    "createdAt": "2026-11-20T09:00:00Z",
    "revision": 12,
    "memberCount": 5,
    "role": "HOST"
  }
]
```

#### 10. `POST /api/auth/logout`
Đăng xuất thiết bị hiện tại (hủy session token hiện tại).
- **Auth:** `Authorization: Bearer <accountAccessToken>`
- **Response `200 OK`:** Không có body.

---

### Nhóm 03 — Phòng: Quản lý, Thành viên & SSE (11 API)

#### Cấu trúc chuẩn `RoomResponse` (trả về ở hầu hết các API phòng)

```json
{
  "id": "room-uuid",
  "name": "Đi Đà Lạt cuối tuần",
  "inviteCode": "K7P9M2",
  "phase": "COLLECTING",
  "status": "OPEN",
  "eventDate": "2026-12-05",
  "eventTime": "08:00:00",
  "region": "Đà Lạt",
  "createdAt": "2026-11-20T09:00:00Z",
  "revision": 4,
  "memberCount": 3,
  "member": {
    "id": "mem-1",
    "displayName": "Minh Anh",
    "role": "HOST",
    "online": true
  },
  "members": [
    { "id": "mem-1", "displayName": "Minh Anh", "role": "HOST", "online": true },
    { "id": "mem-2", "displayName": "Tuấn", "role": "MEMBER", "online": false }
  ],
  "accessToken": "chi-tra-ve-1-lan-khi-tao-hoac-join-khong-login",
  "selectedProposalId": "prop-1",
  "proposals": [
    {
      "id": "prop-1",
      "createdByMe": true,
      "title": "Ăn lẩu gà lá é",
      "description": "Quán Tao Ngộ",
      "scheduledTime": "2026-12-05T19:00:00",
      "createdAt": "2026-11-20T09:05:00Z",
      "voteCount": 2,
      "voters": [{ "displayName": "Bạn" }, { "displayName": "Ẩn danh" }],
      "votedByMe": true,
      "completed": false,
      "comments": [
        {
          "id": "cmt-1",
          "displayName": "Bạn",
          "content": "Chỗ này đông nên đặt bàn trước",
          "createdAt": "2026-11-20T09:10:00Z",
          "writtenByMe": true
        }
      ],
      "location": "Số 5 đường 3/4, Đà Lạt",
      "estimatedCostPerPerson": 150000,
      "latitude": 11.9365,
      "longitude": 108.4452,
      "bordaScore": 3,
      "myVoteValue": 2,
      "skipped": false
    }
  ],
  "availabilitySlots": [
    {
      "id": "slot-1",
      "startsAt": "2026-12-05T08:00:00",
      "availableCount": 2,
      "availableByMe": true,
      "selected": true,
      "comments": []
    }
  ],
  "availabilityTitle": "Giờ nào mọi người đều rảnh?",
  "planNotes": "Mang áo ấm nhé mọi người",
  "eventLatitude": 11.9404,
  "eventLongitude": 108.4583,
  "meetupLatitude": 10.7769,
  "meetupLongitude": 106.7009,
  "weatherFallback": "Trời lạnh 16°C, có thể có mưa nhẹ",
  "selectedProposalIds": ["prop-1", "prop-2"],
  "endedAt": null
}
```

- **Quy tắc ẩn danh trong `RoomResponse`:**
  - `proposals[].createdByMe`: `true` nếu chính viewer tạo, `false` nếu người khác tạo (không lộ tên tác giả).
  - `voters[].displayName` và `comments[].displayName`: luôn trả `"Bạn"` nếu là chính viewer, và `"Ẩn danh"` nếu là người khác.
  - `phase` gồm: `"COLLECTING"` (hoặc `"IDEAS"` cũ), `"VOTING"`, `"FINALIZED"`.
  - `status` gồm: `"OPEN"`, `"CANCELLED"`, `"ENDED"`.
  - `role` gồm: `"HOST"`, `"MEMBER"`.

#### 11. `POST /api/rooms`
Tạo phòng mới ở giai đoạn `COLLECTING` và cấp quyền `HOST`.
- **Auth:** Không bắt buộc (nếu gửi `Authorization: Bearer <accountToken>` sẽ tạo phòng gắn vào tài khoản).
- **Request Body:**
```json
{
  "requestId": "550e8400-e29b-41d4-a716-446655440000",
  "guestId": "11111111-2222-3333-4444-555555555555",
  "displayName": "Minh Anh",
  "roomName": "Đi Đà Lạt cuối tuần",
  "eventDate": "2026-12-05",
  "eventTime": "08:00:00",
  "region": "Đà Lạt"
}
```
  - `requestId` (UUID, bắt buộc): Khóa idempotency chống tạo trùng khi mạng lag.
  - `guestId` (UUID, bắt buộc): ID cố định của thiết bị khách.
  - `displayName` (bắt buộc, <= 60), `roomName` (bắt buộc, <= 100).
  - `eventDate`, `eventTime`, `region` (<= 120): tùy chọn.
- **Response `201 CREATED`:** Trả về `RoomResponse` (chứa `accessToken` nếu chưa đăng nhập).

#### 12. `POST /api/rooms/preview`
Kiểm tra mã mời và xem thông tin cơ bản của phòng trước khi hỏi người dùng nhập tên.
- **Auth:** Không.
- **Request Body:**
```json
{
  "inviteCode": "K7P9M2"
}
```
  - `inviteCode`: bắt buộc, 6–8 ký tự.
- **Response `200 OK`:**
```json
{
  "id": "room-uuid",
  "name": "Đi Đà Lạt cuối tuần",
  "inviteCode": "K7P9M2",
  "status": "OPEN",
  "phase": "COLLECTING",
  "memberCount": 3,
  "eventDate": "2026-12-05",
  "eventTime": "08:00:00",
  "region": "Đà Lạt"
}
```
- **Lỗi:** `404` (mã không hợp lệ), `409` (phòng không ở trạng thái `OPEN`).

#### 13. `POST /api/rooms/join`
Tham gia phòng bằng mã mời.
- **Auth:** Không bắt buộc (gửi `Authorization: Bearer <accountToken>` nếu đã đăng nhập).
- **Request Body:**
```json
{
  "guestId": "11111111-2222-3333-4444-555555555555",
  "displayName": "Tuấn",
  "inviteCode": "K7P9M2"
}
```
- **Response `200 OK`:** Trả về `RoomResponse` (chứa `accessToken` nếu join ở chế độ khách).

#### 14. `GET /api/rooms/mine`
Hợp nhất danh sách phòng của tài khoản và các guest token lưu trên máy.
- **Headers (ít nhất một trong các header sau):**
  - `Authorization: Bearer <accountAccessToken>` (tùy chọn)
  - `X-Guest-Token: <guestAccessToken>` (tùy chọn)
  - `X-Guest-Tokens: <token1>,<token2>` (tùy chọn, phân tách dấu phẩy)
- **Response `200 OK`:**
```json
[
  {
    "roomId": "room-uuid",
    "name": "Đi Đà Lạt cuối tuần",
    "inviteCode": "K7P9M2",
    "phase": "VOTING",
    "viewerRole": "HOST",
    "memberCount": 4,
    "revision": 12,
    "updatedAt": "2026-11-26T10:00:00Z"
  }
]
```

#### 15. `GET /api/rooms/{roomId}`
Đọc toàn bộ trạng thái hiện tại của phòng.
- **Auth:** `Authorization: Bearer <roomOrAccountToken>`
- **Response `200 OK`:** `RoomResponse` (với `accessToken: null`).

#### 16. `POST /api/rooms/{roomId}/claim`
Gắn membership của phiên khách vào tài khoản đã đăng nhập để đồng bộ đa thiết bị.
- **Headers:**
  - `Authorization: Bearer <accountAccessToken>` (bắt buộc)
  - `X-Guest-Token: <guestAccessToken>` (hoặc `X-Guest-Access-Token`)
- **Response `200 OK`:** Không có body.
- **Lỗi:** `409` nếu tài khoản này đã có membership trong phòng.

#### 17. `POST /api/rooms/{roomId}/leave`
Thành viên rời phòng. Nếu `HOST` rời phòng: thành viên vào sớm nhất được tự động thăng làm `HOST`; nếu là người cuối cùng, phòng sẽ bị xóa.
- **Auth:** `Authorization: Bearer <roomOrAccountToken>`
- **Response `204 NO CONTENT`**.

#### 18. `DELETE /api/rooms/{roomId}/members/{membershipId}`
Mời thành viên khác ra khỏi phòng (chỉ `HOST`).
- **Auth:** `Authorization: Bearer <roomOrAccountToken>` (Role `HOST`)
- **Response `204 NO CONTENT`**.

#### 19. `POST /api/rooms/{roomId}/end`
Chủ phòng đánh dấu chuyến đi đã kết thúc (`status = "ENDED"`), kích hoạt bộ đếm deadline của Album phòng nếu đang đặt chính sách `WINDOWED` / `VIEW_ONLY`.
- **Auth:** `Authorization: Bearer <roomOrAccountToken>` (Role `HOST`)
- **Response `200 OK`:** `RoomResponse`.

#### 20. `POST /api/rooms/{roomId}/reopen`
Chủ phòng mở lại phòng đã kết thúc (`status = "OPEN"`, `endedAt = null`).
- **Auth:** `Authorization: Bearer <roomOrAccountToken>` (Role `HOST`)
- **Response `200 OK`:** `RoomResponse`.

#### 21. `GET /api/rooms/{roomId}/events`
Kết nối SSE realtime của phòng (chi tiết xem [Mục 1.5](#15-luồng-realtime-sse)).
- **Auth:** `Authorization: Bearer <roomOrAccountToken>`
- **Header tùy chọn:** `Last-Event-ID: <revision>`
- **Response `200 OK`:** `text/event-stream`.

---

### Nhóm 04 — Phòng: Đề xuất, Bình chọn Borda & Lịch trình (9 API)

#### 22. `POST /api/rooms/{roomId}/proposals`
Thêm đề xuất hoạt động/địa điểm mới (phòng phải đang `OPEN`).
- **Auth:** `Authorization: Bearer <roomOrAccountToken>`
- **Request Body:**
```json
{
  "title": "Ăn lẩu gà lá é",
  "description": "Quán Tao Ngộ gần trung tâm",
  "scheduledTime": "2026-12-05T19:00:00",
  "location": "Số 5 đường 3/4, Đà Lạt",
  "estimatedCostPerPerson": 150000,
  "latitude": 11.9365,
  "longitude": 108.4452
}
```
  - `title`: bắt buộc, <= 120.
  - `description`: <= 500, `location`: <= 200.
  - `estimatedCostPerPerson`: `>= 0`.
  - `latitude`: `-90.0 .. 90.0`, `longitude`: `-180.0 .. 180.0`.
- **Response `200 OK`:** `RoomResponse`.

#### 23. `PUT /api/rooms/{roomId}/proposals/{proposalId}`
Sửa đề xuất (chỉ tác giả hoặc `HOST`).
- **Lưu ý quan trọng:**
  - Sửa nội dung sẽ **xóa toàn bộ phiếu bình chọn cũ** của đề xuất đó để mọi người bầu lại.
  - Trả về `409 CONFLICT` nếu đề xuất này đang nằm trong `selectedProposalIds` (lịch trình đã chốt).
- **Request Body:** Giống `POST /proposals`.
- **Response `200 OK`:** `RoomResponse`.

#### 24. `DELETE /api/rooms/{roomId}/proposals/{proposalId}`
Xóa đề xuất (chỉ tác giả hoặc `HOST`). Cấm xóa (`409 CONFLICT`) nếu nằm trong `selectedProposalIds`.
- **Response `200 OK`:** `RoomResponse`.

#### 25. `PUT /api/rooms/{roomId}/proposals/{proposalId}/my-vote`
Bình chọn 3 mức (Borda Score) — **nên dùng API này cho App mới**.
- **Auth:** `Authorization: Bearer <roomOrAccountToken>`
- **Request Body:**
```json
{
  "value": 2
}
```
  - `value`: bắt buộc, nhận `2` (Rất muốn), `1` (Ủng hộ), `0` (Bỏ qua/Pass).
- **Response `200 OK`:** `RoomResponse` (`bordaScore` được cộng tổng `voteValue`, `myVoteValue` cập nhật theo `value`).

#### 26. `POST /api/rooms/{roomId}/proposals/{proposalId}/vote`
Bật/tắt bình chọn nhị phân (Legacy). Chỉ hoạt động khi `phase == "VOTING"`.
- **Response `200 OK`:** `RoomResponse`.

#### 27. `POST /api/rooms/{roomId}/proposals/{proposalId}/comments`
Gửi bình luận ẩn danh vào đề xuất.
- **Request Body:** `{ "content": "Quán này rất ngon!" }` (bắt buộc, <= 500 ký tự).
- **Response `200 OK`:** `RoomResponse`.

#### 28. `POST /api/rooms/{roomId}/phase`
Chủ phòng (`HOST`) đổi giai đoạn: `COLLECTING <-> VOTING -> FINALIZED`.
- **Request Body:**
```json
{
  "phase": "FINALIZED",
  "selectedProposalId": "prop-1"
}
```
  - `phase`: bắt buộc (`COLLECTING`, `VOTING`, `FINALIZED`).
  - `selectedProposalId`: tùy chọn; nếu `phase == "FINALIZED"` và bỏ trống, BE tự chọn đề xuất có số phiếu cao nhất.
- **Response `200 OK`:** `RoomResponse`.

#### 29. `PUT /api/rooms/{roomId}/itinerary`
Chủ phòng (`HOST`) sắp xếp danh sách nhiều đề xuất thành lịch trình hoàn chỉnh nhiều chặng.
- **Request Body:**
```json
{
  "selectedProposalIds": ["prop-1", "prop-3", "prop-2"]
}
```
- **Response `200 OK`:** `RoomResponse`.

#### 30. `PUT /api/rooms/{roomId}/proposals/{proposalId}/completion`
Cập nhật trạng thái thực hiện chặng.
- **Request Body:**
```json
{
  "completed": true,
  "skipped": false
}
```
  - Thành viên bất kỳ có thể đổi `completed`; **chỉ `HOST`** mới được phép gửi `skipped` (`403` nếu member thường gửi `skipped`).
- **Response `200 OK`:** `RoomResponse`.

---

### Nhóm 05 — Phòng: Poll Khung giờ rảnh / Availability (5 API)

#### 31. `PUT /api/rooms/{roomId}/availability/options`
Chủ phòng (`HOST`) thiết lập tiêu đề poll và danh sách 1..30 mốc giờ (cấm khi `FINALIZED`).
- **Lưu ý:** Nếu chỉ đổi `title` mà giữ nguyên các mốc `startsAt`, toàn bộ phiếu & bình luận cũ được giữ nguyên. Nếu đổi danh sách `startsAt`, các slot cũ sẽ được thay mới.
- **Request Body:**
```json
{
  "title": "Cuối tuần này đi lúc nào?",
  "startsAt": [
    "2026-12-05T08:00:00",
    "2026-12-05T14:00:00",
    "2026-12-06T09:00:00"
  ]
}
```
- **Response `200 OK`:** `RoomResponse`.

#### 32. `POST /api/rooms/{roomId}/availability/slots`
Mọi thành viên có thể đề xuất thêm 1..30 khung giờ mới (không được trùng với khung giờ đã có).
- **Request Body:**
```json
{
  "startsAt": ["2026-12-06T15:00:00"]
}
```
- **Response `200 OK`:** `RoomResponse`.

#### 33. `PUT /api/rooms/{roomId}/availability`
Thành viên cập nhật toàn bộ các mốc giờ mình có thể tham gia (thay thế lựa chọn cũ).
- **Request Body:**
```json
{
  "slotIds": ["slot-1", "slot-3"]
}
```
- **Response `200 OK`:** `RoomResponse`.

#### 34. `POST /api/rooms/{roomId}/availability/{slotId}/comments`
Gửi bình luận ẩn danh cho một khung giờ.
- **Request Body:** `{ "content": "Sáng thứ 7 mình bận họp tới 9h" }` (<= 500 ký tự).
- **Response `200 OK`:** `RoomResponse`.

#### 35. `POST /api/rooms/{roomId}/availability/{slotId}/select`
Chủ phòng (`HOST`) chốt ngày giờ chính thức của phòng theo `slotId` (cập nhật `eventDate` & `eventTime`).
- **Response `200 OK`:** `RoomResponse`.

---

### Nhóm 06 — Phòng: Kế hoạch, Điểm danh, Đi chung xe & Phối hợp (6 API)

#### 36. `PUT /api/rooms/{roomId}/plan`
Chủ phòng (`HOST`) cập nhật toàn bộ thông tin kế hoạch, tọa độ địa điểm, dự báo thời tiết dự phòng hoặc hủy/mở lại kế hoạch.
- **Request Body:**
```json
{
  "name": "Đi Đà Lạt cuối tuần",
  "eventDate": "2026-12-05",
  "eventTime": "08:00:00",
  "region": "Đà Lạt",
  "notes": "Tập trung đúng giờ tại bến xe",
  "latitude": 11.9404,
  "longitude": 108.4583,
  "weatherFallback": "Mang theo áo mưa mỏng",
  "cancelled": false
}
```
  - `cancelled: true` -> `status = "CANCELLED"`. `cancelled: false` -> `status = "OPEN"` (nếu phòng đang `FINALIZED`, tự chuyển về `COLLECTING`).
- **Response `200 OK`:** `RoomResponse`.

#### 37. `PUT /api/rooms/{roomId}/attendance`
Thành viên cập nhật tình trạng tham gia.
- **Request Body:**
```json
{
  "status": "GOING"
}
```
  - Giá trị hợp lệ: `"GOING"`, `"MAYBE"`, `"NOT_GOING"`, `"ON_THE_WAY"`, `"LATE"`, `"ARRIVED"`.
- **Response `200 OK`:** `RoomResponse`.

#### 38. `PUT /api/rooms/{roomId}/meetup-point`
Đặt tọa độ điểm xuất phát chung của phòng để App tính khoảng cách.
- **Request Body:**
```json
{
  "latitude": 10.7769,
  "longitude": 106.7009
}
```
- **Response `204 NO CONTENT`**.

#### 39. `PUT /api/rooms/{roomId}/preferences`
Lưu sở thích ăn uống/hoạt động và ngân sách dự kiến cá nhân trong phòng.
- **Request Body:**
```json
{
  "preferences": "Không ăn cay, thích cà phê view đồi",
  "budgetMin": 500000,
  "budgetMax": 1500000
}
```
  - `budgetMin <= budgetMax` (nếu nhập cả hai).
- **Response `204 NO CONTENT`**.

#### 40. `PUT /api/rooms/{roomId}/ride`
Khai báo phương tiện cá nhân và khu vực đón cho thành viên khác đi nhờ.
- **Request Body:**
```json
{
  "hasVehicle": true,
  "seatsAvailable": 2,
  "pickupArea": "Quận 1, TP.HCM",
  "note": "Xuất phát lúc 5h sáng"
}
```
  - `seatsAvailable`: `0..20`. Nếu `hasVehicle: false` thì `seatsAvailable` bắt buộc là `0` (`400 BAD_REQUEST` nếu > 0).
- **Response `204 NO CONTENT`**.

#### 41. `GET /api/rooms/{roomId}/collaboration`
Tổng hợp dữ liệu phối hợp trong phòng: điểm danh, sở thích, đi chung xe, hộp thư thông báo (50 gần nhất) và lịch sử thay đổi kế hoạch (25 gần nhất).
- **Response `200 OK`:**
```json
{
  "attendance": [
    { "membershipId": "mem-1", "displayName": "Minh Anh", "status": "GOING" },
    { "membershipId": "mem-2", "displayName": "Tuấn", "status": "NO_RESPONSE" }
  ],
  "preferences": [
    { "membershipId": "mem-1", "preferences": "Không ăn cay", "budgetMin": 500000, "budgetMax": 1500000 }
  ],
  "rides": [
    {
      "membershipId": "mem-1",
      "displayName": "Minh Anh",
      "registered": true,
      "hasVehicle": true,
      "seatsAvailable": 2,
      "pickupArea": "Quận 1",
      "note": "Xuất phát 5h"
    }
  ],
  "notifications": [
    {
      "id": "notif-1",
      "type": "PLAN_UPDATED",
      "title": "Kế hoạch vừa được cập nhật",
      "body": "Đi Đà Lạt cuối tuần",
      "createdAt": "2026-11-26T10:00:00Z",
      "read": false
    }
  ],
  "planHistory": [
    {
      "id": "hist-1",
      "actor": "Minh Anh",
      "summary": "Trước: ... → Sau: ...",
      "createdAt": "2026-11-26T10:00:00Z"
    }
  ]
}
```

---

### Nhóm 07 — Phòng: Sổ chi tiêu, Chia tiền & Quyết toán (7 API)

#### 42. `GET /api/rooms/{roomId}/expenses`
Xem toàn bộ sổ chi tiêu, số dư từng thành viên, gợi ý chuyển tiền tối thiểu (`suggestedTransfers`), lịch sử thanh toán (`settlements`) và audit log.
- **Response `200 OK`:**
```json
{
  "expenses": [
    {
      "id": "exp-1",
      "title": "Tiền lẩu tối",
      "totalAmount": 600000,
      "note": "Quán Tao Ngộ",
      "createdAt": "2026-11-26T12:00:00Z",
      "updatedAt": "2026-11-26T12:00:00Z",
      "payers": [
        { "membershipId": "mem-1", "displayName": "Minh Anh", "amount": 600000 }
      ],
      "shares": [
        { "membershipId": "mem-1", "displayName": "Minh Anh", "amount": 300000 },
        { "membershipId": "mem-2", "displayName": "Tuấn", "amount": 300000 }
      ]
    }
  ],
  "audit": [
    {
      "id": "aud-1",
      "expenseId": "exp-1",
      "actor": "Minh Anh",
      "action": "CREATE",
      "description": "Tạo khoản chi: Tiền lẩu tối · 600000 ₫ ...",
      "createdAt": "2026-11-26T12:00:00Z"
    }
  ],
  "balances": {
    "members": [
      { "membershipId": "mem-1", "displayName": "Minh Anh", "netAmount": 300000 },
      { "membershipId": "mem-2", "displayName": "Tuấn", "netAmount": -300000 }
    ],
    "suggestedTransfers": [
      {
        "fromMembershipId": "mem-2",
        "from": "Tuấn",
        "toMembershipId": "mem-1",
        "to": "Minh Anh",
        "amount": 300000
      }
    ],
    "settlements": [
      {
        "id": "set-1",
        "fromMembershipId": "mem-2",
        "from": "Tuấn",
        "toMembershipId": "mem-1",
        "to": "Minh Anh",
        "amount": 300000,
        "status": "PAID"
      }
    ]
  }
}
```

#### 43. `GET /api/rooms/{roomId}/my-expenses`
Xem các khoản chi liên quan đến mình, số dư cá nhân và các khoản thanh toán của mình (kể cả khi đã rời phòng trước đó nếu vẫn có token).
- **Response `200 OK`:**
```json
{
  "expenses": [ ],
  "myBalance": { "membershipId": "mem-2", "displayName": "Tuấn", "netAmount": -300000 },
  "settlements": [ ]
}
```

#### 44. `POST /api/rooms/{roomId}/expenses`
Thêm khoản chi mới.
- **Request Body:**
```json
{
  "title": "Tiền lẩu tối",
  "totalAmount": 600000,
  "note": "Quán Tao Ngộ",
  "payers": [
    { "membershipId": "mem-1", "amount": 600000 }
  ],
  "shares": [
    { "membershipId": "mem-1", "amount": 300000 },
    { "membershipId": "mem-2", "amount": 300000 }
  ]
}
```
  - **Ràng buộc:**
    - `totalAmount > 0`.
    - Tổng `payers[].amount` phải bằng `totalAmount`, mỗi `payer.amount > 0`, không trùng `membershipId`.
    - Tổng `shares[].amount` phải bằng `totalAmount`, mỗi `share.amount >= 0`, không trùng `membershipId`.
- **Response `200 OK`:** Trả về object `Expense` vừa tạo.

#### 45. `PUT /api/rooms/{roomId}/expenses/{expenseId}`
Sửa khoản chi và phần chia.
- **Lỗi `409 CONFLICT`:** Không thể sửa khoản chi khi phòng đã có bất kỳ giao dịch quyết toán (`settlement`) nào ở trạng thái `PAID`.
- **Response `200 OK`:** Trả về object `Expense` đã cập nhật.

#### 46. `DELETE /api/rooms/{roomId}/expenses/{expenseId}`
Xóa khoản chi (vẫn ghi audit log). Cũng bị khóa `409 CONFLICT` nếu đã có settlement `PAID`.
- **Response `204 NO CONTENT`**.

#### 47. `POST /api/rooms/{roomId}/settlements`
Ghi nhận khoản chuyển tiền giữa hai thành viên (tạo với `status = "PAID"` ngay lập tức).
- **Request Body:**
```json
{
  "fromMembershipId": "mem-2",
  "toMembershipId": "mem-1",
  "amount": 300000
}
```
  - `amount` không được vượt quá số tiền trong `suggestedTransfers` giữa 2 người này (`409 CONFLICT` nếu vượt).
- **Response `200 OK`:** Trả về toàn bộ cấu trúc của `GET /api/rooms/{roomId}/expenses`.

#### 48. `PUT /api/rooms/{roomId}/settlements/{settlementId}`
Cập nhật trạng thái settlement (`PAID` hoặc `PENDING`).
- **Quyền:** Khi đổi sang `PAID`, chỉ **người nhận tiền (`toMembershipId`) hoặc `HOST`** mới có quyền xác nhận (`403 FORBIDDEN`).
- **Request Body:** `{ "status": "PAID" }`
- **Response `200 OK`:** Trả về toàn bộ cấu trúc của `GET /api/rooms/{roomId}/expenses`.

---

### Nhóm 08 — Phòng: Thông báo & Liên kết Google Calendar (4 API)

#### 49. `POST /api/rooms/{roomId}/push-subscriptions`
Đăng ký Web Push VAPID (dành cho Web/PWA; Mobile App dùng SSE + `GET /collaboration`).
- **Request Body:**
```json
{
  "endpoint": "https://fcm.googleapis.com/fcm/send/...",
  "keys": {
    "p256dh": "...",
    "auth": "..."
  }
}
```
- **Response `204 NO CONTENT`**.

#### 50. `POST /api/rooms/{roomId}/notifications/read`
Đánh dấu toàn bộ thông báo trong phòng của thành viên hiện tại là đã đọc.
- **Response `204 NO CONTENT`**.

#### 51. `GET /api/rooms/{roomId}/calendar-link`
Lấy Google Calendar `eventId` đã liên kết với membership hiện tại.
- **Response `200 OK`:** `{ "eventId": "abc123xyz" }` (hoặc `null` nếu chưa liên kết).

#### 52. `PUT /api/rooms/{roomId}/calendar-link`
Lưu Google Calendar `eventId` sau khi FE/App đồng bộ sự kiện lên Google Calendar của người dùng.
- **Request Body:** `{ "eventId": "abc123xyz" }`
- **Response `204 NO CONTENT`**.

---

### Nhóm 09 — Media & Lưu trữ Ảnh (3 API)

#### 53. `POST /api/media/upload`
Tải ảnh lên hệ thống (tự động ưu tiên lưu: Google Drive → Cloudinary → Local storage).
- **Auth:** `Authorization: Bearer <accountOrRoomToken>` (Unified Auth).
- **Content-Type:** `multipart/form-data`
- **Form Field:** `file` (chỉ chấp nhận `image/*`, kích thước tối đa **10MB**).
- **Response `201 CREATED`:**
```json
{
  "mediaAssetId": "asset-uuid",
  "url": "https://res.cloudinary.com/.../image.jpg",
  "thumbnailUrl": "https://res.cloudinary.com/.../thumb.jpg",
  "status": "READY",
  "byteSize": 245760,
  "contentType": "image/jpeg",
  "width": 1280,
  "height": 960,
  "storageProvider": "cloudinary",
  "createdAt": "2026-11-26T11:30:00Z"
}
```

#### 54. `GET /api/media-assets/{mediaAssetId}`
Lấy thông tin một media asset đã upload.
- **Auth:** Unified Auth.
- **Response `200 OK`:** Giống `POST /api/media/upload`.

#### 55. `GET /api/media/files/{filename}`
Endpoint phục vụ file ảnh trực tiếp khi backend lưu bằng `local` storage fallback.
- **Auth:** Không.
- **Response `200 OK`:** Binary stream với `Content-Type` tương ứng và `Cache-Control: public, max-age=86400, immutable`.

---

### Nhóm 10 — Khoảnh khắc (Moments) & Bảng tin Ảnh bạn bè (6 API)

**Quy trình đăng ảnh trên App:**
1. Gọi `POST /api/media/upload` để lấy `mediaAssetId`.
2. Gọi `POST /api/moments` truyền `mediaAssetId` kèm `destinations` (`room` và/hoặc `personal`).

#### 56. `POST /api/moments`
Đăng khoảnh khắc mới lên album phòng và/hoặc bảng tin cá nhân bạn bè.
- **Auth:** Unified Auth.
- **Request Body:**
```json
{
  "clientMutationId": "mut-uuid-123",
  "mediaAssetId": "asset-uuid",
  "caption": "Hoàng hôn trên đồi chè",
  "destinations": {
    "personal": {
      "audienceMode": "SELECTED_FRIENDS",
      "recipientAccountIds": ["acc-friend-1", "acc-friend-2"]
    },
    "room": {
      "roomId": "room-uuid"
    }
  }
}
```
  - Ít nhất một trong `personal` hoặc `room` phải khác `null`.
  - Hỗ trợ idempotency qua `clientMutationId`.
  - Mỗi `mediaAssetId` chỉ tạo được 1 Moment (`409 CONFLICT` nếu đăng lại).
- **Response `201 CREATED`:**
```json
{
  "momentId": "mom-uuid",
  "revision": 1,
  "publishedAt": "2026-11-26T11:31:00Z",
  "placements": [
    {
      "id": "plc-1",
      "kind": "ROOM",
      "roomId": "room-uuid",
      "albumId": "alb-uuid",
      "status": "ACTIVE"
    },
    {
      "id": "plc-2",
      "kind": "PERSONAL",
      "roomId": null,
      "albumId": null,
      "status": "ACTIVE"
    }
  ]
}
```

#### 57. `POST /api/moments/{id}/placements`
Chia sẻ thêm nơi đăng (ví dụ từ cá nhân sang phòng hoặc ngược lại) cho khoảnh khắc đã có.
- **Auth:** Unified Auth (chỉ chủ sở hữu Moment).
- **Request Body:**
```json
{
  "clientMutationId": "mut-uuid-456",
  "destinations": {
    "room": { "roomId": "room-uuid" }
  }
}
```
- **Response `201 CREATED`:** `MomentReceipt`.

#### 58. `GET /api/me/moments`
Lấy thư viện tất cả khoảnh khắc do tôi đăng (`status = "PUBLISHED"`).
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
[
  {
    "momentId": "mom-uuid",
    "mediaAssetId": "asset-uuid",
    "url": "https://...",
    "thumbnailUrl": "https://...",
    "caption": "Hoàng hôn trên đồi chè",
    "status": "PUBLISHED",
    "revision": 1,
    "publishedAt": "2026-11-26T11:31:00Z",
    "placements": [
      { "id": "plc-1", "kind": "ROOM", "roomId": "room-uuid", "albumId": "alb-uuid", "status": "ACTIVE" }
    ]
  }
]
```

#### 59. `GET /api/moments/{id}`
Lấy chi tiết một khoảnh khắc thuộc sở hữu của tôi.
- **Auth:** Unified Auth.
- **Response `200 OK`:** `MomentDetail`.

#### 60. `DELETE /api/moments/{id}`
Xóa khoảnh khắc và gỡ khỏi tất cả các nơi đã chia sẻ (album phòng & bảng tin cá nhân).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 61. `GET /api/photo-feed`
Bảng tin ảnh cá nhân (`PERSONAL`) từ chính mình và các ảnh được bạn bè cấp quyền xem cho mình.
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
[
  {
    "placementId": "plc-2",
    "momentId": "mom-uuid",
    "kind": "PERSONAL",
    "roomId": null,
    "albumId": null,
    "url": "https://...",
    "thumbnailUrl": "https://...",
    "caption": "Hoàng hôn trên đồi chè",
    "createdAt": "2026-11-26T11:31:00Z",
    "author": { "id": "acc-1", "displayName": "Minh Anh" },
    "reactionCount": 3,
    "myReaction": "HEART",
    "commentCount": 0
  }
]
```

---

### Nhóm 11 — Album Phòng, Cảm xúc & Bình luận Ảnh (12 API)

#### 62. `GET /api/rooms/{roomId}/album`
Lấy thông tin album của phòng (tự tạo album nếu phòng chưa có).
- **Auth:** Không bắt buộc.
- **Response `200 OK`:**
```json
{
  "id": "alb-uuid",
  "roomId": "room-uuid",
  "policyMode": "WINDOWED",
  "windowHours": 48,
  "endedAt": "2026-12-06T12:00:00Z",
  "deadlineAt": "2026-12-08T12:00:00Z",
  "revision": 2,
  "effectiveWriteState": "OPEN",
  "readOnlyReason": null,
  "visiblePhotoCount": 14,
  "visibleAlbumCommentCount": 3,
  "coverPhotoUrl": "https://..."
}
```
  - `policyMode`: `"OPEN"` (luôn mở), `"WINDOWED"` (mở thêm `windowHours` giờ sau khi kết thúc phòng), `"VIEW_ONLY"` (khóa ghi ngay khi kết thúc).
  - `effectiveWriteState`: `"OPEN"` hoặc `"READ_ONLY"`.

#### 63. `GET /api/albums/{albumId}/photos`
Danh sách ảnh (`ACTIVE`) trong album phòng, sắp xếp mới nhất trước.
- **Auth:** Unified Auth.
- **Response `200 OK`:** Danh sách `PhotoPlacementView` (xem mẫu ở `GET /api/photo-feed`, với `kind: "ROOM"`, có `roomId`, `albumId`, `commentCount`).

#### 64. `PATCH /api/albums/{albumId}/post-end-policy`
Chủ phòng (`HOST`) cập nhật chính sách đóng góp ảnh sau khi chuyến đi kết thúc.
- **Auth:** Unified Auth (phải là `HOST` của phòng).
- **Request Body:**
```json
{
  "mode": "WINDOWED",
  "windowHours": 72
}
```
  - `mode`: `"OPEN"`, `"WINDOWED"`, `"VIEW_ONLY"`. Nếu `"WINDOWED"`, `windowHours` bắt buộc trong khoảng `1..720`.
- **Response `200 OK`:** `RoomAlbumView`.

#### 65. `DELETE /api/placements/{placementId}`
Gỡ một ảnh khỏi album phòng (chỉ tác giả ảnh hoặc `HOST`).
- **Auth:** Unified Auth.
- **Query Param (tùy chọn):** `?reason=Ảnh%20bị%20mờ`
- **Response `204 NO CONTENT`**.

#### 66. `PUT /api/placements/{placementId}/my-reaction`
Thả hoặc đổi cảm xúc của tôi trên một ảnh.
- **Auth:** Unified Auth.
- **Request Body:** `{ "type": "HEART" }` (Các giá trị: `"HEART"`, `"LAUGH"`, `"WOW"`, `"FIRE"`, `"SAD"`).
- **Response `200 OK`:** Không có body.

#### 67. `DELETE /api/placements/{placementId}/my-reaction`
Hủy cảm xúc của tôi trên ảnh.
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 68. `POST /api/placements/{placementId}/comments`
Bình luận trên một ảnh thuộc album phòng (chỉ hỗ trợ `kind == "ROOM"`).
- **Auth:** Unified Auth.
- **Request Body:** `{ "text": "Ảnh đẹp quá!", "clientMutationId": "cmt-mut-1" }`
- **Response `201 CREATED`:**
```json
{
  "id": "cmt-uuid",
  "author": { "id": "acc-1", "displayName": "Minh Anh" },
  "text": "Ảnh đẹp quá!",
  "createdAt": "2026-11-26T12:00:00Z",
  "writtenByMe": true,
  "state": "ACTIVE"
}
```

#### 69. `GET /api/placements/{placementId}/comments`
Danh sách bình luận của một ảnh.
- **Auth:** Unified Auth.
- **Response `200 OK`:** `CommentView[]`.

#### 70. `DELETE /api/photo-comments/{commentId}`
Xóa bình luận trên ảnh (tác giả bình luận hoặc `HOST` phòng).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 71. `POST /api/albums/{albumId}/comments`
Bình luận chung cho toàn bộ album phòng.
- **Auth:** Unified Auth.
- **Request Body:** `{ "text": "Chuyến đi tuyệt vời!", "clientMutationId": "alb-cmt-1" }`
- **Response `201 CREATED`:** `CommentView`.

#### 72. `GET /api/albums/{albumId}/comments`
Danh sách bình luận chung của album phòng.
- **Auth:** Unified Auth.
- **Response `200 OK`:** `CommentView[]`.

#### 73. `DELETE /api/album-comments/{commentId}`
Xóa bình luận chung của album (tác giả bình luận hoặc `HOST` phòng).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

---

### Nhóm 12 — Bạn bè, Chặn người dùng & Nhắn tin trực tiếp DM (15 API)

#### 74. `POST /api/friends/requests`
Gửi lời mời kết bạn tới một tài khoản khác.
- **Auth:** Unified Auth.
- **Request Body:** `{ "targetAccountId": "acc-target-uuid" }`
- **Response `201 CREATED`:**
```json
{
  "id": "req-uuid",
  "senderAccountId": "acc-me",
  "senderDisplayName": "Minh Anh",
  "receiverAccountId": "acc-target-uuid",
  "receiverDisplayName": "Tuấn",
  "status": "PENDING",
  "createdAt": "2026-11-26T12:10:00Z"
}
```

#### 75. `GET /api/friends/requests`
Lấy danh sách lời mời kết bạn đang chờ (`PENDING`) gồm chiều đến và chiều đi.
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
{
  "incoming": [ ],
  "outgoing": [ ]
}
```

#### 76. `PUT /api/friends/requests/{requestId}/accept`
Đồng ý lời mời kết bạn (chỉ người nhận lời mời).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 77. `PUT /api/friends/requests/{requestId}/reject`
Từ chối lời mời kết bạn (chỉ người nhận lời mời).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 78. `GET /api/friends`
Danh sách bạn bè đã kết bạn (`ACCEPTED`, tự động ẩn những người đang bị chặn 2 chiều).
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
[
  {
    "friendshipId": "req-uuid",
    "accountId": "acc-friend",
    "email": "tuan@example.com",
    "displayName": "Tuấn",
    "avatarUrl": null,
    "friendsSince": "2026-11-26T12:15:00Z"
  }
]
```

#### 79. `POST /api/users/{userId}/block`
Chặn một người dùng.
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 80. `DELETE /api/users/{userId}/block`
Bỏ chặn một người dùng.
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 81. `GET /api/users/blocked`
Danh sách người dùng mà tôi đang chặn.
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
[
  {
    "blockId": "blk-uuid",
    "blockedAccountId": "acc-other",
    "blockedDisplayName": "Người lạ",
    "createdAt": "2026-11-26T12:20:00Z"
  }
]
```

#### 82. `POST /api/conversations/direct`
Mở hoặc lấy cuộc trò chuyện 1-1 với một người dùng khác.
- **Điều kiện nghiệp vụ:** Hai người phải là **bạn bè (`ACCEPTED`) HOẶC cùng tham gia ít nhất 1 phòng**, không bị chặn 2 chiều (`403`), và không tự nhắn với chính mình (`422`).
- **Auth:** Unified Auth.
- **Request Body:** `{ "peerUserId": "acc-friend" }`
- **Response `200 OK`:**
```json
{
  "id": "conv-uuid",
  "peer": {
    "id": "acc-friend",
    "displayName": "Tuấn",
    "avatarUrl": null
  },
  "lastMessage": "Tối nay đi ăn nhé",
  "lastMessageAt": "2026-11-26T12:25:00Z",
  "unreadCount": 1,
  "updatedAt": "2026-11-26T12:25:00Z"
}
```

#### 83. `GET /api/conversations`
Danh sách tất cả cuộc trò chuyện của tôi kèm `unreadCount`.
- **Auth:** Unified Auth.
- **Response `200 OK`:** `ConversationView[]`.

#### 84. `GET /api/conversations/{conversationId}/messages`
Lấy lịch sử tin nhắn theo thứ tự `sequence` tăng dần.
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
[
  {
    "id": "msg-uuid",
    "conversationId": "conv-uuid",
    "senderId": "acc-me",
    "senderDisplayName": "Minh Anh",
    "text": "Xem tấm này nè",
    "referencePlacementId": "plc-1",
    "sequence": 1,
    "state": "SENT",
    "createdAt": "2026-11-26T12:25:00Z"
  }
]
```
  - Lưu ý: Tin nhắn đã thu hồi có `"state": "RECALLED"` và `"text": "Tin nhắn đã được thu hồi"`.

#### 85. `POST /api/conversations/{conversationId}/messages`
Gửi tin nhắn văn bản (có thể đính kèm ảnh khoảnh khắc qua `referencePlacementId`).
- **Auth:** Unified Auth.
- **Request Body:**
```json
{
  "text": "Xem tấm này nè",
  "referencePlacementId": "plc-1",
  "clientMutationId": "msg-mut-1"
}
```
  - `text`: bắt buộc (`@NotBlank`).
  - `referencePlacementId`, `clientMutationId`: tùy chọn (truyền `clientMutationId` để chống gửi trùng khi retry).
- **Response `201 CREATED`:** `MessageView`.

#### 86. `PUT /api/conversations/{conversationId}/read-watermark`
Cập nhật mốc `sequence` tin nhắn đã đọc mới nhất của tôi.
- **Auth:** Unified Auth.
- **Request Body:** `{ "lastReadSequence": 15 }`
- **Response `204 NO CONTENT`**.

#### 87. `POST /api/messages/{messageId}/recall`
Thu hồi tin nhắn đã gửi (chỉ người gửi mới có quyền).
- **Auth:** Unified Auth.
- **Response `204 NO CONTENT`**.

#### 88. `GET /api/me/unread-summary`
Lấy tổng số tin nhắn chưa đọc trên tất cả cuộc hội thoại của tôi.
- **Auth:** Unified Auth.
- **Response `200 OK`:**
```json
{
  "conversationUnreadTotal": 4,
  "notificationUnreadTotal": 0
}
```
