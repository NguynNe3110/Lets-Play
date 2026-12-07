# Prototype tham chiếu đã khôi phục

Bản nguồn ghi ngày khôi phục 2026-11-27. Ngày đối chiếu snapshot trong checkout Kotlin: **2026-12-07**.

## Vai trò trong base Kotlin

[Keo-prototype.html](Keo-prototype.html) là HTML độc lập chứa sáu phương án và ảnh SVG mẫu; dùng làm tham chiếu UX, không phải source UI Compose hoặc bằng chứng đã nối backend. Không tự chọn một phương án làm thiết kế được duyệt khi người dùng chưa chỉ định. Nội dung nghiệp vụ cần đọc cùng [đặc tả thống nhất](../LetsPlay-Spec/UNIFIED-SPEC.md) và yêu cầu mới của người dùng.

Bản nguồn hướng dẫn mở file bằng trình duyệt. Lượt chỉnh tài liệu này chưa chạy trình duyệt hoặc camera; chưa xác minh luồng tương tác và quyền camera trên thiết bị.

Bao gồm A/B/C/D và hai kiểu cuộn lò xo X/Y; camera/viewer, hoạt động ảnh của mình, bạn bè, gửi ảnh, caption, người nhận, retry và lịch sử dài là nội dung mô phỏng, không phải tính năng Kotlin đã triển khai.

## Snapshot hiện tại

Số liệu đo lại từ file HTML UTF-8, chuẩn hóa CRLF về LF:

- Ký tự: **619707**.
- Byte UTF-8: **642726**.
- SHA-256: `7be6f827d8238ce4862d05bd356e42b053344af3ba87d3dac1f9f2f3958cfd31`.

Thư mục `source/` khớp các asset nhúng trong HTML: sáu file JS và `variants.css` khớp trực tiếp; các CSS còn lại là các phần ghép trong `commonCSS`/`springCSS`. Hai bản là snapshot độc lập; sửa source không tự cập nhật HTML. Không sửa một bên rồi tuyên bố bản chạy đã đổi theo.

## Nguồn gốc và báo cáo lịch sử

Bản README được mang sang ghi khôi phục từ lệnh `write_file` trong nhật ký Android Studio, mục `step_422`, cùng số liệu 575707 ký tự, 599977 byte và SHA-256 `084d1c443ea0cadd18b3d7630cd981d8f84fc07f73e2d4a97affede05b91af6a`. Nhật ký đó chưa được đối chiếu trong checkout này và các số liệu không khớp snapshot hiện tại; không kết luận file hiện tại khớp nguyên bản lịch sử.

Báo cáo “24/24 đạt” cũng thuộc bản ghi lịch sử. Chưa có suite/báo cáo cùng snapshot được tái chạy để xác nhận con số đó.

## Kiểm tra snapshot 2026-12-07

- `node --check`: sáu file JS trong `source/` và script nhúng trong HTML đã pass khi rà snapshot.
- Đã đối chiếu nội dung JS/CSS tách ra với asset nhúng.
- Chưa kiểm tra rendering, browser interaction, camera thật hoặc backend. Kết quả cú pháp không thay các kiểm tra này.
