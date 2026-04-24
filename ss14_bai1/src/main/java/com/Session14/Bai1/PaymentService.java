package com.Session14.Bai1;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        // 1. Mở session từ SessionFactory
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            // 2. Bắt đầu Transaction
            transaction = session.beginTransaction();

            // --- BƯỚC 1: CẬP NHẬT ĐƠN HÀNG ---
            Order order = session.find(Order.class, orderId);
            if (order == null) throw new RuntimeException("Đơn hàng không tồn tại!");

            order.setStatus("PAID");
            session.merge(order);

            // --- GIẢ LẬP LỖI KẾT NỐI API VÍ ---
            System.out.println("Đang kết nối đến cổng thanh toán...");
            if (true) { // Giả lập lỗi luôn xảy ra
                throw new RuntimeException("Mất kết nối API ví giữa chừng!");
            }

            // --- BƯỚC 2: TRỪ TIỀN VÍ ---
            Wallet wallet = session.find(Wallet.class, walletId);
            if (wallet == null) throw new RuntimeException("Ví không tồn tại!");

            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư không đủ để thanh toán!");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.merge(wallet);

            // 3. Nếu mọi thứ suôn sẻ, COMMIT toàn bộ thay đổi xuống Database
            transaction.commit();
            System.out.println("Giao dịch thành công hoàn toàn!");

        } catch (Exception e) {
            // 4. NẾU CÓ LỖI: ROLLBACK ngay lập tức
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("Giao dịch thất bại: " + e.getMessage());
            System.err.println("Dữ liệu đã được khôi phục (Order vẫn là PENDING, Ví không bị trừ tiền).");

        } finally {
            // 5. Luôn đóng session để giải phóng bộ nhớ và connection pool
            session.close();
        }
    }
}
