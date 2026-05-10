package com.campus.skill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.skill.entity.Credit;

public interface CreditService extends IService<Credit> {
    Credit queryUserCredit(String userId);
    void updateCredit(String userId, Integer score);
}
