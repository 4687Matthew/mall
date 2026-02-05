package com.mall.api.common.interfaces;

public interface Priceable {
    /**
     * 购买数量
     */
    Integer getCount();

    /**
     * 单品小计（单位：分）
     */
    Long getTotalPrice();

    void calc();
}
