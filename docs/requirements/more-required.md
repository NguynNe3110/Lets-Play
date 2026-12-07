# Kết bạn bằng mã 6 chữ số, link/QR và mời người khác vào kèo

- Ngày đối chiếu/chỉnh lý: 2026-12-07 (đã đối chiếu lại với live Swagger `/v3/api-docs` tại `https://letsplay-be.onrender.com/v3/api-docs`); ngày ghi nhận ban đầu: [cần xác nhận].
- Trạng thái: Chờ backend xác nhận (mã bạn bè 6 chữ số đã có trên live Swagger; link/QR, giá trị `relationshipStatus` và luồng mời trực tiếp vào kèo vẫn chờ xác nhận).
- Phạm vi: Android Kotlin UI/state và tích hợp backend Kèo; chưa triển khai code Kotlin trong lượt cập nhật tài liệu này.
- Nguồn yêu cầu: ghi chú gốc trong chính file này, được mang từ project Flutter.
- Tài liệu liên quan: [API docs](../API_DOCS.md), [kế hoạch](../plans/PLANS.md), [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md), [yêu cầu migration Flutter sang Kotlin](2026-12-07-flutter-to-kotlin-migration.md).

## 1. Yêu cầu gốc

> + tính năng kết bạn bằng mã chưa có (mong muốn là kết bạn bằng mã 6 chữ số có thể gửi link để kết bạn, và tích hợp cả QR)
> + thêm tính năng mời người khác vào kèo (có thể chọn người để gửi lời mời vào kèo)

“Chưa có” là nhận định trong ghi chú nguồn, không phải kết luận backend hiện tại chưa hỗ trợ.

## 2. Hành vi mong muốn

- Người dùng có mã kết bạn gồm 6 chữ số, có thể dùng link và QR để kết bạn.
- Người dùng có thể chọn người khác để gửi lời mời vào kèo.
- Cách hiển thị/chia sẻ mã, nội dung link/QR và thao tác xác nhận sau khi mở link/quét QR cần chốt theo contract; không tự thêm hành vi kết bạn hoặc join tự động.

## 3. Hiện trạng và bằng chứng

| Nội dung | Bằng chứng | Mức xác minh |
| --- | --- | --- |
| Shell Kotlin còn placeholder | [MainScreen.kt](../../app/src/main/java/com/uzuu/letplay/ui/main/MainScreen.kt) | Đã đọc source; chưa có luồng kết bạn/mời Kèo hoạt động tại shell này |
| Live Swagger đã có bộ API mã 6 chữ số (`userCode`) | `GET /api/friends/my-code`, `GET /api/friends/lookup?userCode=...`, `POST /api/friends/requests/by-code`, `POST /api/friends/requests` (`FriendRequestCreate { targetAccountId, userCode }`), `DELETE /api/friends/requests/{requestId}` trong `https://letsplay-be.onrender.com/v3/api-docs` (kiểm tra 2026-12-07) | Đã kiểm tra OpenAPI live; chưa gọi runtime với tài khoản thật |
| Live Swagger đã bổ sung field `userCode` trên DTO | `Profile.userCode`, `FriendView.userCode`, `FriendRequestView.senderUserCode`, `FriendRequestView.receiverUserCode` trong `/v3/api-docs` | Đã kiểm tra OpenAPI live; chưa có trong `docs/API_DOCS.md` (88 endpoints) và Flutter tham chiếu |
| Có mô tả accept/reject/list friends | Nhóm 12 của [API docs](../API_DOCS.md) và `/v3/api-docs` | Đã đối chiếu contract; chưa tích hợp trên Kotlin |
| Kế hoạch cũ dùng `Account.id` | Ghi chú kế hoạch Flutter mang sang | Đã có `userCode` trên live BE thay cho việc dùng `Account.id` |
| Đường dẫn tham gia phòng và mời trực tiếp | Nhóm 03 của [API docs](../API_DOCS.md) và `/v3/api-docs` chỉ có `POST /api/rooms/preview` và `POST /api/rooms/join` bằng `inviteCode` | Đã kiểm tra `/v3/api-docs`; chưa thấy endpoint chọn người gửi lời mời trực tiếp vào kèo |

Đã đối chiếu [API docs](../API_DOCS.md), [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md), [kế hoạch](../plans/PLANS.md), shell Kotlin và live OpenAPI `/v3/api-docs`. Chưa kiểm tra runtime với tài khoản thật trên server.

## 4. Phần frontend

Có thể triển khai màn hiển thị/sao chép `userCode` 6 chữ số từ `GET /api/friends/my-code` (và `Profile.userCode`), tra cứu bạn qua `GET /api/friends/lookup?userCode=...`, gửi lời mời qua `POST /api/friends/requests/by-code` (hoặc `POST /api/friends/requests` với `userCode`), hủy lời mời đã gửi qua `DELETE /api/friends/requests/{requestId}`, cùng trạng thái đang gửi/thành công/lỗi.

Phần link/QR kết bạn và chọn người gửi lời mời trực tiếp vào kèo cần chờ backend xác nhận định dạng payload/scheme/endpoint (không tự bịa mapping hoặc dùng dữ liệu giả để đánh dấu tích hợp xong).

## 5. Đối chiếu API và câu hỏi backend

| Nhu cầu | Bằng chứng đang có | Cần xác nhận |
| --- | --- | --- |
| Mã 6 chữ số (`userCode`) | Live Swagger đã có `GET /api/friends/my-code` (`MyFriendCodeView`), `GET /api/friends/lookup?userCode=...` (`UserLookupView`), `POST /api/friends/requests/by-code`, `POST /api/friends/requests` (`targetAccountId` hoặc `userCode`), `DELETE /api/friends/requests/{requestId}` và `userCode` trên `Profile`/`FriendView`/`FriendRequestView` | Giá trị chuỗi chính xác của `UserLookupView.relationshipStatus` (vì OpenAPI không liệt kê mảng `enum`); quy tắc sinh/độ dài/giữ số 0 đầu/rate-limit của `userCode` |
| Link và QR | Chưa tìm thấy contract link/QR kết bạn trong `/v3/api-docs` hoặc các tài liệu đã đọc | Scheme/domain/path/payload nào cho link và QR (ví dụ encode `userCode` hay token/URL riêng), mở app/web thế nào? |
| Kết bạn | Request/cancel/accept/reject/list đã có trên `/v3/api-docs` | Mã lỗi/xử lý cụ thể khi tự mời, đã là bạn, đang chờ, hoặc bị block (nhất là qua `by-code` và `lookup`)? |
| Mời vào kèo | Có `preview`/`join` bằng `inviteCode` phòng; chưa thấy endpoint mời trực tiếp trong `/v3/api-docs` | Có endpoint chọn người gửi lời mời trực tiếp vào kèo không, hay dùng deep-link/inviteCode; quyền mời và danh sách người có thể chọn? |
| Nhận lời mời | Đặc tả có join ngay hoặc duyệt | Accept lời mời có cần host duyệt không; khi phòng đóng, rời/kick hoặc mời trùng thì sao? |

Chưa đề xuất endpoint/payload mới. Nếu cần bổ sung, phải gắn nhãn **Đề xuất — chờ backend xác nhận**.

## 6. Tiêu chí chấp nhận

- [ ] Hai tài khoản dùng mã 6 chữ số (`userCode`) theo live contract (`my-code`, `lookup`, `requests/by-code`, `DELETE requests/{requestId}`) để thực hiện luồng gửi/hủy/chấp nhận kết bạn.
- [ ] Link và QR dẫn tới đúng người và đúng luồng kết bạn đã xác nhận.
- [ ] Người dùng chọn được người nhận và gửi lời mời vào đúng kèo theo contract được chốt.
- [ ] Hành vi nhận/chấp nhận/từ chối, quyền mời và join/duyệt đúng quyết định đã xác nhận.
- [ ] Có trạng thái đang xử lý, thành công và lỗi; không báo thành công khi chưa có kết quả backend.
- [ ] Kiểm tra trường hợp mã sai, `relationshipStatus` và quyền/trạng thái liên quan sau khi chốt contract.

Các mục link/QR, giá trị `relationshipStatus` và mời trực tiếp vào kèo vẫn mở; chưa có kiểm thử tích hợp runtime trên server trong lượt chỉnh tài liệu này.
