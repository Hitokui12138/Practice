package com.zjljr.common.entity.order;

import lombok.Data;

@Data
public class Order {
    Integer id;
    Integer productId;
    Integer totalAmount;
}
