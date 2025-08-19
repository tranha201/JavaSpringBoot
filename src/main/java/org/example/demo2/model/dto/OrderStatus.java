package org.example.demo2.model.dto;

public enum OrderStatus {
    PENDING,        // Đơn hàng vừa được tạo, chờ xác nhận
    CONFIRMED,      // Đã xác nhận, chờ xử lý
    PROCESSING,     // Đang xử lý, chuẩn bị hàng
    SHIPPED,        // Đã giao cho đơn vị vận chuyển
    DELIVERED,      // Đã giao đến khách hàng
    CANCELLED,      // Đã bị hủy (do khách hoặc admin)
    FAILED,         // Thất bại (do lỗi xử lý, thanh toán, vận chuyển, ...)
    RETURNED        // Khách hàng đã trả hàng (sau khi nhận)
}
