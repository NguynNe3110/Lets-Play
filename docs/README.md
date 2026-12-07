# Tài liệu Let's Play

Cập nhật ngày **2026-12-07**. Repo này là đích migration Flutter → Android Kotlin/Compose. Bắt đầu theo nhu cầu:

| Cần đọc | Tài liệu |
| --- | --- |
| Kiến trúc Kotlin, sáu module và phân chia DI | [architecture.md](architecture.md) — composition chuyên wiring network/repository/usecase; app/di giữ bindings cấp app |
| Phạm vi chuyển từ Flutter và quyết định migration | [Yêu cầu migration](requirements/2026-12-07-flutter-to-kotlin-migration.md) |
| Nghiệp vụ Kèo và nguồn xác nhận | [Đặc tả thống nhất](LetsPlay-Spec/UNIFIED-SPEC.md) và bộ BA trong submodule |
| Contract API tham chiếu | [API_DOCS.md](API_DOCS.md) — đối chiếu contract/version trước tích hợp |
| Kết bạn, link/QR và lời mời còn cần làm rõ | [more-required.md](requirements/more-required.md) |
| Kế hoạch UI/lifecycle mang từ Flutter | [plans/PLANS.md](plans/PLANS.md) |
| Cách chạy quality gates và giới hạn kiểm chứng | [testing.md](testing.md) |
| Quy trình ghi yêu cầu cho backend | [requirements/README.md](requirements/README.md) |
| Adapter Supabase mẫu | [SUPABASE.md](SUPABASE.md) — fake, chưa phải kết nối cloud |

Phần nghiệp vụ trong spec 16/11 và yêu cầu migration 07/12 có các khoảng lệch được ghi tại tài liệu migration. Không lấy snapshot cũ để ghi đè quyết định mới hoặc coi source/report/prototype là nghiệm thu backend. Kiến trúc module hiện hành dùng architecture.md cùng Gradle/source; bản ghi nhập test theo graph cũ chỉ dùng để truy vết.

## Tham chiếu giao diện và nguồn cũ

- [Prototype nghiệp vụ điện thoại](LetsPlay-Spec/backend-2026-11-11/prototype/dist/index.html) · [hướng dẫn](LetsPlay-Spec/backend-2026-11-11/prototype/README.md).
- [Prototype UX khôi phục](prototype-recovered/README.md): sáu phương án giao diện, không tự coi một phương án là thiết kế đã duyệt. HTML và source tách rời là snapshot, không tự đồng bộ.
- [Bản đồ icon](Keo-icon-map.html) và [nguồn logo](todo/icon.svg).
- [Gói nguồn nghiệp vụ](LetsPlay-Spec/backend-2026-11-11/README.md) · [báo cáo backend 16/11](LetsPlay-Spec/report-update/backend/2026-11-16_backend_continuous_planning_finance_messaging.md).

## Phạm vi dọn tài liệu

Theo yêu cầu 07/12/2026, bỏ sáu báo cáo/kế hoạch base cũ trong archive: ai-improvements-summary, base-v1-review-plan, di-modularization-plan, environment-logging-review-plan, product-driven-roadmap và rest-api-integration-plan. Hướng dẫn DI còn cần được gom vào architecture.md; policy logging chưa triển khai vẫn được ghi tại đó. Không dùng số test/toolchain hoặc snippet lịch sử làm hướng dẫn hiện tại.

Giữ toàn bộ file hiện có trong requirements/, LetsPlay-Spec/ và todo/; chỉ đính chính mô tả DI và liên kết kỹ thuật liên quan. Giữ API docs, kế hoạch migration, prototype và asset còn phục vụ chuyển đổi. Dọn tài liệu không đổi endpoint, schema, nghiệp vụ hoặc xác nhận backend; không cần backend xử lý cho riêng việc này.
