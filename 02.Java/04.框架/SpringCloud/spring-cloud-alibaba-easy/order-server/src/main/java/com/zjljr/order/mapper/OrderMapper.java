package com.zjljr.order.mapper;

import com.zjljr.common.entity.order.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    void insert(Order order);

}
