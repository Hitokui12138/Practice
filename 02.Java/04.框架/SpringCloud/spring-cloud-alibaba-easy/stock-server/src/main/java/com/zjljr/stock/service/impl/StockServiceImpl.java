package com.zjljr.stock.service.impl;

import com.zjljr.stock.mapper.StockMapper;
import com.zjljr.stock.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StockServiceImpl implements StockService {

    @Autowired
    private StockMapper stockMapper;

    @Override
    public int reduceStock(Integer productId) {
        return stockMapper.reduceStock(productId);
    }
}
