package com.zjljr.stock.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StockMapper {
    int reduceStock(Integer productId);
}
