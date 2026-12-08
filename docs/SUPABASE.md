# Supabase trong base Kotlin

Ngày đối chiếu source: 2026-12-07. Tài liệu này thay hướng dẫn setup Flutter được mang sang; mô tả các thành phần Kotlin hiện có, chưa xác nhận kết nối Supabase cloud.

## Hiện trạng có bằng chứng

| Thành phần | Vai trò và giới hạn |
| --- | --- |
| [SupabaseAdapter.kt](../data/src/main/java/com/uzuu/letplay/data/integration/supabase/SupabaseAdapter.kt) | Interface auth và database CRUD trả về `shared.result.Result` |
| [SupabaseModels.kt](../data/src/main/java/com/uzuu/letplay/data/integration/supabase/SupabaseModels.kt) | Model user/session, credential và query/filter của adapter |
| [SupabaseConfig.kt](../data/src/main/java/com/uzuu/letplay/data/integration/supabase/SupabaseConfig.kt) | Nhận `url`, `anonKey`, `environment`; kiểm tra chuỗi cấu hình khi khởi tạo |
| [FakeSupabaseClient.kt](../data/src/main/java/com/uzuu/letplay/data/integration/supabase/FakeSupabaseClient.kt) | Mô phỏng auth/CRUD trong RAM, seed dữ liệu và inject lỗi; không gọi cloud |
| [SupabaseErrorMapper.kt](../data/src/main/java/com/uzuu/letplay/data/integration/supabase/SupabaseErrorMapper.kt) | Ánh xạ lỗi adapter sang `AppException` |
| [SupabaseAdapterTest.kt](../data/src/test/java/com/uzuu/letplay/data/integration/SupabaseAdapterTest.kt) | Test adapter/fake; không chứng minh RLS, token hoặc mạng của Supabase thật |

Đã kiểm tra `data/build.gradle.kts`, version catalog, thư mục adapter và wiring DI trong composition/app: chưa thấy dependency SDK Supabase thật hoặc provider nối adapter này vào luồng app. Không có cơ chế `SUPABASE_ENABLED`/`SUPABASE_URL` được wiring trong app đã kiểm tra.

Các lệnh Flutter/Melos, `env/develop.env`, ObjectBox và injectable trong bản tài liệu mang sang không áp dụng cho checkout này.

## Kiểm tra adapter hiện có

Chạy từ gốc repo:

```powershell
.\gradlew.bat :data:test --tests "com.uzuu.letplay.data.integration.SupabaseAdapterTest"
```

Đây là lệnh cho test hiện có; chưa được chạy trong lượt cập nhật tài liệu này. Test dùng fake không xác nhận cấu hình cloud production.

## Phạm vi nếu tích hợp thật trong tương lai

Chỉ triển khai khi người dùng giao yêu cầu cụ thể. Đây là hướng tổ chức theo base, không phải tích hợp đã có:

1. Làm rõ tính năng cần Supabase và quan hệ với backend REST Kèo; ghi yêu cầu theo [quy trình](requirements/README.md).
2. Chọn transport/SDK phù hợp module JVM `data`; wiring SDK ở `composition`, Android adapter thuộc app giữ ở `app`. Giữ [ranh giới sáu module](architecture.md).
3. Triển khai adapter/repository trong data, ánh xạ về domain và đăng ký provider/qualifier ở `composition`. App/di chỉ cấp config runtime và bindings cấp app; composition không phụ thuộc app. Không đưa SDK model hoặc client vào Composable.
4. Xác định cấu hình theo flavor `dev/prod`, session storage/refresh/logout, lỗi và cleanup theo transport được chọn. Chưa có hợp đồng cấu hình này trong app.
5. Kiểm tra server permissions/RLS/storage policies thật theo yêu cầu; fault injection của fake không thay kiểm tra quyền trên backend.

## Danh tính và credential

- Auth mẫu đang nối qua [AuthNetworkModule.kt](../composition/src/main/java/com/uzuu/letplay/composition/practice/AuthNetworkModule.kt) và [AuthRepositoryModule.kt](../composition/src/main/java/com/uzuu/letplay/composition/practice/AuthRepositoryModule.kt) dùng Practice API. Contract account/guest của Kèo nằm trong [API docs](API_DOCS.md); chúng không tự trở thành Supabase identity.
- Giữ riêng token, DTO và refresh mechanism theo backend; không tự chuyển token REST sang Supabase hoặc thay auth Kèo bằng Supabase JWT.
- Không nhúng secret/admin/`service_role` key vào client, log hoặc fixture. Giá trị build config phía client không phải nơi giữ secret.
- `SupabaseConfig` hiện từ chối key chứa chuỗi `service_role`; kiểm tra chuỗi này không chứng minh một key bất kỳ là public hoặc quyền server đã đúng.
- Các URL/key trong `FakeSupabaseClient` là giá trị demo của fake; không dùng chúng để báo đã kết nối cloud.

Chưa có yêu cầu đổi backend chỉ để chỉnh tài liệu này. Những API/schema/bucket/policy cần cho một tính năng Supabase thật phải được xác nhận riêng.
