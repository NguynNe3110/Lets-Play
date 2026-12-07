# Ghi yêu cầu để trao đổi với đội backend

Quy tắc này thực hiện yêu cầu của chủ repo: yêu cầu sản phẩm mới hoặc thay đổi hành vi ứng dụng chưa có trong docs phải được ghi Markdown để người dùng trao đổi với đội backend, kể cả chỉ thuộc UI/frontend.

Hỏi đáp học tập, review thuần túy và bảo trì tài liệu không tự trở thành requirement sản phẩm. Chỉ lưu tài liệu riêng cho những việc đó khi người dùng yêu cầu hoặc cần ghi quyết định trong phạm vi công việc; không tự tạo yêu cầu backend.

## Khi nào tạo hoặc cập nhật

1. Tìm và đọc tài liệu liên quan trong `docs/`, gồm đặc tả `LetsPlay-Spec/UNIFIED-SPEC.md`, API, kế hoạch, ghi chú `todo/` và các yêu cầu đã có. Nếu nguồn thiếu trong checkout, ghi rõ giới hạn.
2. Yêu cầu chưa được mô tả: tạo file ngay trong thư mục này, trước khi triển khai phần phụ thuộc hợp đồng chưa rõ.
3. Yêu cầu đã có: bổ sung bản hiện tại nếu cùng phạm vi; dẫn nguồn ghi chú cũ khi cần chuyển thành bản yêu cầu rõ ràng.
4. Không suy ra trạng thái triển khai backend chỉ từ việc thiếu docs hoặc thiếu chỗ gọi ở frontend.
5. Yêu cầu chỉ thuộc UI/frontend vẫn được ghi khi chưa có trong docs. Đánh dấu phạm vi; không tự yêu cầu backend thêm API.

Tên file: `YYYY-MM-DD-mo-ta-ngan.md`, dùng ngày tạo thực tế, tên mô tả nội dung bằng slug không dấu. Dùng một file cho một nhóm yêu cầu liên quan; không nhân bản tài liệu mỗi lần trao đổi.

Các file trong thư mục này hiện không bị `.gitignore` loại trừ; kiểm tra lại khi tạo file. Không lưu credential, dữ liệu người dùng thật, ảnh/log nhạy cảm hoặc tài liệu vận hành trong thư mục này. `QA.txt` là ghi chép học Flutter mang sang, không phải yêu cầu sản phẩm của base Kotlin.

## Phân biệt nguồn và trạng thái

| Loại thông tin | Cách ghi |
| --- | --- |
| Yêu cầu người dùng | Trích đúng ý hoặc nguyên văn, ghi nguồn và ngày |
| Hiện trạng frontend | Dẫn đường dẫn, symbol, test hoặc bước tái hiện đã kiểm tra |
| Hợp đồng API trong tài liệu | Dẫn mục trong API docs; không coi đó là bằng chứng server đang chạy đã triển khai đúng |
| Đề xuất của AI | Gắn nhãn “Đề xuất — chờ xác nhận”; không gán thành ý người dùng |
| Phản hồi backend | Ghi nội dung, ngày và nguồn xác nhận |
| Thông tin còn thiếu | Ghi `[cần xác nhận]` hoặc `[chưa kiểm chứng]`, kèm câu hỏi cụ thể |

Trạng thái yêu cầu có thể ghi “Đã ghi nhận”, “Chờ làm rõ”, “Chờ backend xác nhận”, “Đang triển khai”, “Đã xác minh”. Không tự nâng trạng thái chỉ vì đã tạo file hoặc đã viết code frontend.

Chỉ cập nhật nội dung contract trong `docs/API_DOCS.md` khi có nguồn xác nhận phù hợp và việc cập nhật thuộc phạm vi công việc. File được mang sang không tự chứng minh server đã triển khai hoặc Kotlin đã tích hợp. Nếu contract khác nghiệp vụ đã chốt trong đặc tả, dẫn cả hai nguồn và ghi khoảng lệch; không tự đổi yêu cầu theo backend. Không đưa đề xuất chưa xác nhận vào đó như API đã hỗ trợ.

## Mẫu nội dung

Sao chép phần dưới vào file yêu cầu mới, thay các hướng dẫn trong ngoặc vuông bằng thông tin có bằng chứng. Mục không áp dụng phải ghi lý do; mục chưa rõ giữ nhãn cần xác nhận.

```markdown
# [Tên yêu cầu cụ thể]

- Ngày ghi nhận: [Ngày thực tế]
- Trạng thái: Đã ghi nhận
- Phạm vi: [Frontend / có liên quan API / cần backend bổ sung / chưa xác định]
- Nguồn yêu cầu: [Tin nhắn người dùng hoặc đường dẫn tài liệu/ảnh]
- Tài liệu liên quan: [Link các tài liệu đã kiểm tra]

## 1. Yêu cầu của người dùng

[Trích nguyên văn hoặc diễn đạt sát yêu cầu. Tách ý chưa rõ; không tự thêm tính năng.]

## 2. Hành vi mong muốn

[Mô tả ai thao tác, điều kiện ban đầu, các bước và kết quả cần đạt.
Chỉ khẳng định những gì đã được yêu cầu hoặc xác nhận.]

## 3. Hiện trạng và bằng chứng

| Nội dung | Bằng chứng | Mức xác minh |
| --- | --- | --- |
| [Hành vi hiện tại hoặc triệu chứng được báo] | [File/symbol, test, bước tái hiện hoặc báo cáo người dùng] | [Đã kiểm tra / người dùng báo / chưa tái hiện] |

[Tách nguyên nhân đã xác minh khỏi giả thuyết. Ghi rõ các nguồn đã tìm khi chưa thấy tính năng.]

## 4. Phần frontend có thể xử lý

[Những thay đổi cần trong UI/state/validation/tích hợp, dựa trên yêu cầu.
Ghi phần làm được bằng API hiện có và phần phải chờ xác nhận.]

## 5. Đối chiếu backend/API

| Nhu cầu | API/field đang được tài liệu hóa | Nguồn | Khoảng trống hoặc câu hỏi |
| --- | --- | --- | --- |
| [Nhu cầu thật của người dùng] | [API/field có bằng chứng hoặc “chưa tìm thấy trong tài liệu đã đọc”] | [Link/mục tài liệu] | [Điều cần backend xác nhận] |

[Nếu chỉ liên quan frontend, ghi rõ căn cứ chưa cần đổi backend.
Nếu cần đề xuất endpoint/payload/auth/error, đặt dưới nhãn:
“Đề xuất — chờ backend xác nhận”.
Không tự tạo hợp đồng, mã lỗi hoặc quy tắc server rồi trình bày như đã có.]

## 6. Câu hỏi cần backend xác nhận

[Liệt kê câu hỏi cụ thể về dữ liệu, hợp đồng, quyền truy cập, lỗi hoặc giới hạn
thực sự liên quan. Không có thì ghi “Chưa có câu hỏi backend theo phạm vi hiện tại”.]

## 7. Tiêu chí chấp nhận và kiểm tra

- [ ] [Điều kiện đầu vào và kết quả mong muốn từ yêu cầu]
- [ ] [Trường hợp lỗi/biên có cơ sở, nếu liên quan]

[Ghi kiểm tra đã chạy và phần chưa thể kiểm tra.
Không đánh dấu tích hợp hoàn tất khi mới có mock hoặc còn chờ backend.]

## 8. Xác nhận và thay đổi sau trao đổi

[Ngày, nội dung, nguồn xác nhận và quyết định. Nếu chưa có, ghi “Chưa có xác nhận backend”.]
```

## Bàn giao

- Trong câu trả lời cuối, AI phải dẫn đường dẫn file đã tạo/cập nhật và nêu câu hỏi còn mở.
- Tài liệu cần tự đủ ngữ cảnh để người đọc không phải xem lại toàn bộ cuộc chat.
- Người dùng có thể gửi file cho đội backend. AI không tự gửi tin nhắn, tạo ticket hoặc công bố tài liệu ra ngoài nếu chưa được yêu cầu.
