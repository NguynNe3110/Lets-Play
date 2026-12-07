# Kết bạn bằng mã 6 chữ số, link/QR và mời người khác vào kèo

- Ngày đối chiếu/chỉnh lý: 2026-12-07; ngày ghi nhận ban đầu: [cần xác nhận].
- Trạng thái: Đã ghi nhận; chi tiết contract chờ backend xác nhận.
- Phạm vi: Android Kotlin UI/state và tích hợp backend Kèo; chưa triển khai trong lượt chỉnh tài liệu.
- Nguồn yêu cầu: ghi chú gốc trong chính file này, được mang từ project Flutter.
- Tài liệu liên quan: [API docs](../API_DOCS.md), [kế hoạch](../plans/PLANS.md), [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md).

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
| API gửi lời mời kết bạn dùng account ID | `POST /api/friends/requests`, body `targetAccountId` trong API docs | Contract tài liệu; chưa gọi backend |
| Có mô tả accept/reject/list friends | Nhóm 12 của API docs | Contract tài liệu; không đồng nghĩa client đã tích hợp |
| Kế hoạch cũ dùng Account.id | Ghi chú kế hoạch Flutter mang sang | Không đáp ứng mã 6 chữ số nếu chưa có mapping được backend xác nhận |
| Đường dẫn tham gia phòng và mời trực tiếp là hai nhu cầu cần đối chiếu | Nhóm 03 của API docs mô tả preview/join | Chưa đủ bằng chứng về contract chọn người và gửi lời mời vào kèo |

Đã đối chiếu API docs, đặc tả thống nhất, kế hoạch và shell Kotlin. Chưa kiểm tra source/runtime backend; không kết luận endpoint ngoài tài liệu không tồn tại.

## 4. Phần frontend

Có thể thiết kế màn nhập/hiển thị mã, chia sẻ link, hiển thị/quét QR, chọn người nhận lời mời và trạng thái đang gửi/thành công/lỗi theo contract được chốt. Chưa chọn thư viện hoặc bổ sung dependency trong lượt này.

Không coi mã 6 chữ số là `Account.id`, không tự tạo mapping local và không dùng dữ liệu giả để đánh dấu tích hợp xong.

## 5. Đối chiếu API và câu hỏi backend

| Nhu cầu | Bằng chứng đang có | Cần xác nhận |
| --- | --- | --- |
| Mã 6 chữ số | Gửi request nhận `targetAccountId` | Có field/API mã ngắn và tra mã ra account không? |
| Link và QR | Chưa tìm thấy contract đúng yêu cầu trong các nguồn đã đọc | Scheme/domain/path/payload nào, mở app/web thế nào? |
| Mã hợp lệ | Chưa có quy tắc mã ngắn được dẫn nguồn | Mã cố định hay đổi/hết hạn; xử lý số 0 đầu, mã trùng và giới hạn thử? |
| Kết bạn | Request/accept/reject được tài liệu hóa | Các trạng thái tự mời, đã là bạn, đang chờ, bị block xử lý thế nào? |
| Mời vào kèo | Có preview/join bằng mã phòng | API mời trực tiếp, người có quyền mời và danh sách người có thể chọn? |
| Nhận lời mời | Đặc tả có join ngay hoặc duyệt | Accept lời mời có cần host duyệt không; khi phòng đóng, rời/kick hoặc mời trùng thì sao? |

Chưa đề xuất endpoint/payload mới. Nếu cần bổ sung, phải gắn nhãn **Đề xuất — chờ backend xác nhận**.

## 6. Tiêu chí chấp nhận

- [ ] Hai tài khoản dùng mã 6 chữ số theo contract để thực hiện luồng gửi/chấp nhận kết bạn.
- [ ] Link và QR dẫn tới đúng người và đúng luồng kết bạn đã xác nhận.
- [ ] Người dùng chọn được người nhận và gửi lời mời vào đúng kèo.
- [ ] Hành vi nhận/chấp nhận/từ chối, quyền mời và join/duyệt đúng quyết định đã xác nhận.
- [ ] Có trạng thái đang xử lý, thành công và lỗi; không báo thành công khi chưa có kết quả backend.
- [ ] Kiểm tra trường hợp mã sai và quyền/trạng thái liên quan sau khi chốt contract.

Các mục cần làm rõ vẫn mở; chưa có kiểm thử tích hợp hoặc xác nhận backend trong lượt chỉnh tài liệu này.
