package com.Session14.Bai2;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void cancelOrder(Long orderId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        // 1. Khởi tạo Transaction ở đây
        Transaction transaction = null;

        try {
            // Bắt đầu đơn vị công việc (Unit of Work)
            transaction = session.beginTransaction();

            // Sử dụng find() theo chuẩn Jakarta Persistence (thay thế get() đã bị deprecated)
            Order order = session.find(Order.class, orderId);

            // Bẫy dữ liệu: Kiểm tra đơn hàng tồn tại
            if (order == null) {
                throw new Exception("Đơn hàng không tồn tại trên hệ thống!");
            }

            // Bước 1: Hủy đơn hàng
            order.setStatus("CANCELLED");
            // Lưu ý: Không cần gọi session.update() trong Hibernate 6+ nếu đối tượng đang Managed

            // Bước 2: Hoàn kho
            if (order.getProductId() == null) {
                throw new Exception("Lỗi dữ liệu: Đơn hàng không có ID sản phẩm để hoàn kho!");
            }

            Product product = session.find(Product.class, order.getProductId());
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại, không thể hoàn kho!");
            }

            // Cộng lại số lượng tồn kho
            product.setStock(product.getStock() + order.getQuantity());

            // 2. Xác nhận hoàn tất: Lưu tất cả thay đổi cùng lúc
            transaction.commit();
            System.out.println("Hủy đơn và hoàn kho thành công cho đơn hàng: " + orderId);

        } catch (Exception e) {
            // 3. Xử lý khôi phục dữ liệu (Rollback)
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.out.println("Giao dịch thất bại. Toàn bộ thay đổi đã được hủy bỏ.");
            System.out.println("Chi tiết lỗi: " + e.getMessage());
        } finally {
            // Luôn đóng session để giải phóng tài nguyên
            session.close();
        }
    }
}
