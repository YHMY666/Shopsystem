package edu.fdzcxy.shop.entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Setter
public class    Order {
    private Long id;
    private String orderNo;
    private Integer userId;
    private BigDecimal totalAmount;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;

    // 订单项列表
    private List<OrderItem> orderItems;

    public static final int STATUS_PENDING = 0;     // 待支付
    public static final int STATUS_PAID = 1;        // 已支付
    public static final int STATUS_SHIPPED = 2;     // 已发货
    public static final int STATUS_COMPLETED = 3;   // 已完成
    public static final int STATUS_CANCELLED = 4;   // 已取消

    public boolean isPending() { return STATUS_PENDING == status; }
    public boolean isPaid() { return STATUS_PAID == status; }
    public boolean isShipped() { return STATUS_SHIPPED == status; }
    public boolean isCompleted() { return STATUS_COMPLETED == status; }
    public boolean isCancelled() { return STATUS_CANCELLED == status; }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderNo='" + orderNo + '\'' +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                '}';
    }


}
