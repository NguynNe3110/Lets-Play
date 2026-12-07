# Điều chỉnh hướng dẫn agent và tài liệu mang sang cho base Kotlin

- Ngày: 2026-12-07.
- Nguồn: người dùng yêu cầu “sửa lại cho tôi cho phù hợp với base này, nhất là file AGENTS” sau lượt review các file mới trong Git status.
- Phạm vi: bảo trì hướng dẫn/tài liệu; không triển khai tính năng ứng dụng hoặc đổi cấu hình build.
- Trạng thái: Đã chỉnh lý tài liệu và kiểm tra tĩnh; không phải nghiệm thu tính năng sản phẩm.

## Yêu cầu và hiện trạng

Các file mang từ repo Flutter gồm hướng dẫn stack, đường dẫn và lệnh không đúng base Kotlin/Compose. Đính chính cấu trúc DI ngày 2026-12-07: [settings.gradle.kts](../../settings.gradle.kts), [Gradle gốc](../../build.gradle.kts) và source xác nhận **sáu module app/composition/domain/data/shared/resources**. Composition sở hữu Hilt wiring network/repository/usecase; app/di giữ config runtime và bindings cấp app. Domain/data/shared là JVM, độc lập Android/Hilt theo source rules. Xem [kiến trúc và DI](../architecture.md).

## Thay đổi tài liệu

- [AGENTS.md](../../AGENTS.md): sửa kiến trúc, dependency, UI/lifecycle/cancellation/retry, auth, quy trình skill, Gradle checks và cách xử lý bằng chứng.
- [API docs](../API_DOCS.md): thêm nguồn/giới hạn xác minh và xung đột; giữ contract endpoint/payload đã mang sang.
- [Supabase](../SUPABASE.md): mô tả adapter/fake Kotlin thay setup Flutter.
- [Kế hoạch](../plans/PLANS.md): giữ mục tiêu, tiêu chí đạt và tách hiện trạng Flutter khỏi Kotlin.
- [Kết bạn và lời mời](more-required.md): làm rõ yêu cầu mã 6 chữ số/link/QR, mời vào kèo và câu hỏi backend; chưa triển khai.
- [Quy trình requirements](README.md): phân biệt yêu cầu sản phẩm với học tập/review/bảo trì tài liệu.
- QA.txt và todo/desc.txt: giữ nội dung gốc, thêm nhãn nguồn và phạm vi.
- Bản đồ icon và README prototype: ghi rõ mapping Flutter tham chiếu, checksum hiện tại và giới hạn của kết quả kiểm tra lịch sử.

## Tiêu chí bàn giao

- [x] Agent hướng dẫn đúng base Kotlin/Compose, Gradle và đường dẫn có thật.
- [x] Không coi placeholder, fake, snapshot hay report lịch sử là tích hợp Kèo hoàn tất.
- [x] Các liên kết Markdown nội bộ của tài liệu chỉnh lý được kiểm tra tồn tại.
- [x] Giữ mã nguồn ứng dụng, contract endpoint/payload và con trỏ submodule ngoài phạm vi sửa.
- [x] Kiểm tra cú pháp script của bản đồ icon, snapshot/hash và diff sau chỉnh lý.

## Backend và giới hạn

Không cần thay backend để chỉnh bộ tài liệu này. Vẫn cần nguồn backend/version xác nhận khoảng lệch settlement, account/guest legacy và contract mã ngắn/link/QR/mời trực tiếp; xem API docs và more-required.md. Chưa có xác nhận backend mới và chưa gửi tài liệu ra ngoài.

Kiểm tra tĩnh không xác nhận server runtime hoặc UI/camera trên thiết bị. Không chạy Gradle build/test vì chỉ đổi tài liệu và lời mô tả của trang icon tham chiếu.
