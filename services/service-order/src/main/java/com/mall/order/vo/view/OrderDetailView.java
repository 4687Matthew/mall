package com.mall.order.vo.view;

public class OrderDetailView {
    public interface Simple {}          // id/payMoney/postFee/orderState
    public interface WithItems extends Simple {}   // 再追加 createTime/skus
    public interface Full extends WithItems {}     // 全部
}
