1. Tại sao đơn hàng vẫn bị đổi trạng thái khi bước "Hoàn kho" lỗi?
   Khi chạy ở chế độ "auto-commit" hoặc không có Transaction quản lý:

Thực thi rời rạc: Lệnh order.setStatus("CANCELLED") được thực thi và đẩy xuống Database ngay lập tức (hoặc ngay khi kết thúc phương thức).

Gãy luồng nghiệp vụ: Khi code chạy đến bước lấy Product, nếu order.getProductId() trả về null hoặc xảy ra lỗi logic, một ngoại lệ (Exception) sẽ được ném ra. Lúc này, lệnh cập nhật đơn hàng đã "xong xuôi" và không có cơ chế nào để kéo dữ liệu về trạng thái cũ.

2. Thiệt hại cho kho hàng
   Điều này gây ra sự lệch pha dữ liệu nghiêm trọng:

Mất mát số lượng: Trên hệ thống, đơn hàng báo đã hủy (đáng lẽ hàng phải quay về kho), nhưng thực tế số lượng tồn kho (stock) không được cộng lại.

Thất thoát doanh thu: Sản phẩm bị "giam" ảo, kho báo hết hàng nhưng thực tế hàng vẫn còn trong kho, dẫn đến việc không thể bán cho khách hàng khác.