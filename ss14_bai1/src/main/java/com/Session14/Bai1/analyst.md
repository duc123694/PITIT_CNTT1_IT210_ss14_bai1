1. Tại sao đơn hàng vẫn bị cập nhật dù có lỗi?
   Trong đoạn code hiện tại, vấn đề nằm ở việc Hibernate mặc định có chế độ auto-commit (hoặc cơ chế Flush tự động của Session) tùy thuộc vào cấu hình.

Trace code: 1.  Lệnh order.setStatus("PAID") và session.update(order) được thực thi. Lúc này, Hibernate đưa đối tượng order vào trạng thái Managed.
2.  Khi lỗi RuntimeException xảy ra, chương trình nhảy vào khối catch.
3.  Tại khối finally, lệnh session.close() được gọi.

Vấn đề: Trong nhiều cấu hình Hibernate/JDBC, khi một Session bị đóng mà không có sự kiểm soát của Transaction, các thay đổi đã thực hiện trên các đối tượng Managed có thể đã được tự động "Flush" (đẩy xuống DB) trước đó hoặc ngay khi đóng session. Vì bạn không bao bọc chúng trong một Transaction để quản lý việc "quay xe" (rollback), những thay đổi này trở thành vĩnh viễn.

2. Vòng đời Transaction đang thiếu lệnh gì?
   Đoạn code hoàn toàn thiếu sự kiểm soát chu trình sống của một đơn vị công việc (Unit of Work). Các lệnh quan trọng bị thiếu gồm:

session.beginTransaction(): Thiết lập điểm bắt đầu, đánh dấu các thao tác sau đó thuộc về một nhóm duy nhất.

transaction.commit(): Chỉ thực thi việc lưu dữ liệu xuống DB khi tất cả các bước đều thành công.

transaction.rollback(): Lệnh quan trọng nhất trong khối catch. Nó có nhiệm vụ hủy bỏ mọi thay đổi nếu có bất kỳ lỗi nào xảy ra ở giữa quá trình, đưa dữ liệu về trạng thái trước khi giao dịch bắt đầu.