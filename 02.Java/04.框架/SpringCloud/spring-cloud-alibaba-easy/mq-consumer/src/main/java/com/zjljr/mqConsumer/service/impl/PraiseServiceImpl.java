package com.zjljr.mqConsumer.service.impl;

import com.zjljr.mqConsumer.service.PraiseService;
import org.springframework.stereotype.Service;

@Service
public class PraiseServiceImpl implements PraiseService {
    @Override
    public void praise(Integer itemId) {
        System.out.println("消费点赞==itemId=="+itemId);
    }
}
