# Kế hoạch chuyển các yêu cầu Flutter sang base Kotlin

Ngày đối chiếu: 2026-12-07. Trạng thái: **yêu cầu/kế hoạch, chưa triển khai trong lượt này**.

Tài liệu gốc mô tả app Flutter và các file `.dart`. Bản này giữ hành vi mong muốn, chuyển điểm đọc source sang Kotlin và tách nhận định về app cũ khỏi hiện trạng base. Các triệu chứng của app Flutter chưa được tái hiện trên Kotlin.

## Nguồn và hiện trạng

- [Đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md): nghiệp vụ mục tiêu, nguồn xác nhận và khoảng trống backend.
- [API docs](../API_DOCS.md): contract được mang sang, cần đối chiếu backend thực tế khi tích hợp.
- [MainScreen.kt](../../app/src/main/java/com/uzuu/letplay/ui/main/MainScreen.kt): bốn tab và nội dung placeholder; chưa phải camera/friends/album hoạt động.
- [BaseScreen.kt](../../app/src/main/java/com/uzuu/letplay/ui/base/BaseScreen.kt): scaffold, loading và UI effects hiện có.
- [Prototype](../prototype-recovered/README.md), [ghi chú UI](../todo/desc.txt), [kết bạn và lời mời](../requirements/more-required.md): nguồn tham chiếu, không phải bằng chứng tính năng Kotlin đã có.

Không dùng kế hoạch này để tự mở rộng phạm vi task hoặc thay yêu cầu đã xác nhận. Nếu kế hoạch và đặc tả mâu thuẫn, ghi câu hỏi trước khi triển khai phần phụ thuộc quyết định đó.

## 1. Camera theo tab và trạng thái chụp

Nguồn cũ nhắc `camera_home_page.dart`; file đó không thuộc base này. Khi triển khai camera Kotlin:

- Chỉ bật camera khi tab Camera đang hiển thị, app ở trạng thái tương tác và UI ở chế độ chụp.
- Khi chuyển preview, hiển thị ảnh ổn định rồi giải phóng camera; rời tab, mở feed hoặc màn khác phải dừng camera.
- Quay lại tab còn nháp thì giữ ảnh, caption và người nhận; chỉ mở lại camera khi người dùng chọn chụp lại và tab còn hiển thị.
- Chặn kết quả khởi tạo đến muộn sau khi đổi tab hoặc owner đã kết thúc.

Tiêu chí đạt: chuyển tab/nền liên tục không mất nháp, không mở nhiều camera hoặc tái kích hoạt camera ở màn khác. Cần test state/lifecycle và kiểm tra trên thiết bị. Transport/library camera chưa được chọn trong tài liệu này.

## 2. Mặc định “Tất cả”, phân biệt album phòng

Yêu cầu mang sang: ảnh nháp mới chọn tất cả bạn bè hiện tại; chưa chọn phòng. Đổi tab/recomposition giữ lựa chọn người dùng đã sửa. Không tự đổi quyền của ảnh đã đăng.

- Bạn bè và “Tất cả” dùng xanh; album phòng dùng đất nung/cam theo thiết kế tham chiếu.
- Dùng thêm biểu tượng và dấu chọn để không phụ thuộc riêng màu sắc.
- Chọn phòng độc lập với chọn bạn bè; “Tất cả” không tự chọn phòng.
- `ALL_FRIENDS_SNAPSHOT` trong contract phải được đối chiếu thời điểm backend chốt người nhận; snapshot khi tạo nháp không được coi là quyền server đã cấp.

Tiêu chí đạt: mặc định chỉ áp dụng cho nháp mới; nháp cũ giữ lựa chọn; album dễ phân biệt ở theme được hỗ trợ. Nếu đặc tả chia sẻ hiện hành khác mặc định này, cần người dùng xác nhận trước khi đổi audience.

## 3. Chuyển từ live camera sang ảnh preview ổn định

Nhận định cũ về `Image.memory`, `FlashMode.off` hoặc controller Flutter là giả thuyết của app nguồn, không phải chẩn đoán Kotlin.

Khi có luồng camera thật, kiểm tra camera trước/sau và flash bật/tắt; đồng bộ nút flash với thiết bị, chuẩn bị ảnh preview trước khi thay live preview và giữ kích thước/crop khung ảnh ổn định. Sau khi ảnh hiển thị kín khung mới giải phóng camera.

Tiêu chí đạt: khi flash tắt, không có khung trắng/đen hoặc nhảy kích thước do UI. Nếu còn nháy native, xác định nguyên nhân riêng, không che bằng độ trễ cố định.

## 4. Bottom navigation nổi và thông báo phía trên

Dùng shell Kotlin và cơ chế UI effects hiện có làm điểm khảo sát; không áp dụng `extendBody`, `KeoToast` hoặc `ViewUtils` của Flutter.

- Nội dung có thể đi phía sau dock; khoảng trống quanh dock không chặn thao tác.
- Tính insets cho dock, system bars và bàn phím; tránh khoảng chừa cố định rải trong màn hình.
- Khi có badge và hành vi ẩn dock theo bàn phím, giữ chúng qua thay đổi bố cục.
- Thông báo phía trên cần xử lý thay thông báo cũ, tự đóng, nội dung dài và cleanup theo owner. Tái sử dụng effect contract; không tự sửa toàn bộ error handling chỉ cho một màn hình.

Tiêu chí đạt: thông báo nhìn thấy từ các tab; sheet/dialog phủ dock đúng; state tab và điều hướng không bị thay đổi ngoài yêu cầu.

## 5. Kết bạn bằng mã, link/QR và mời vào kèo

Yêu cầu chi tiết và câu hỏi backend nằm trong [more-required.md](../requirements/more-required.md). Ghi chú cũ dùng `Account.id` làm mã kết bạn chưa đáp ứng yêu cầu mã 6 chữ số.

- Hiển thị/sao chép mã 6 chữ số từ contract đã xác nhận; hỗ trợ link/QR theo yêu cầu.
- Có lối vào từ Home khi chưa có bạn, trạng thái đang gửi/thành công/lời mời đã gửi.
- Kiểm tra input và hiển thị lỗi server; cập nhật state sau gửi/nhận/chấp nhận.
- Cho chọn người để gửi lời mời vào kèo; quyền mời và quy trình duyệt cần làm rõ.
- Không tự sinh mã local hoặc dùng Practice token để giả lập tích hợp Kèo.

Tiêu chí nghiệm thu nằm trong tài liệu yêu cầu. Luồng `Account.id → gửi lời mời` không được coi là hoàn thành yêu cầu mã ngắn.

## 6. Logo thống nhất

Dùng [icon.svg](../todo/icon.svg) làm nguồn thiết kế. Nhận định cũ về painter `keo_brand.dart` chỉ thuộc Flutter.

Khảo sát manifest/resources Android, kiểm tra gradient/filter của SVG, xuất định dạng thích hợp cho in-app/launcher/splash và adaptive icon với vùng an toàn. Giữ nguồn và cách tạo asset có thể tái sử dụng, tránh lần sinh sau ghi đè logo cũ.

Tiêu chí đạt: launcher/splash/logo trong app giữ cùng mẫu và không bị cắt dưới các hình dạng icon Android. Icon iOS nằm ngoài phạm vi base Android này, chỉ thực hiện nếu được giao riêng.

## Kiểm tra khi triển khai

Trước mỗi nhóm, xác định baseline bằng source và lệnh Gradle phù hợp; không dùng log Flutter Run làm kết quả build Kotlin. Test state/lifecycle, giữ nháp, audience, navigation/effects và contract liên quan theo phạm vi thay đổi. Camera/nháy cần thiết bị thực tế.

Các lệnh và quy tắc báo kết quả nằm trong [AGENTS.md](../../AGENTS.md). Không đánh dấu kế hoạch hoàn tất chỉ vì prototype chạy được hoặc đã có mock.
