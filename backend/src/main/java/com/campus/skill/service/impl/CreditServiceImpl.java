package com.campus.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.skill.entity.Credit;
import com.campus.skill.mapper.CreditMapper;
import com.campus.skill.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CreditServiceImpl extends ServiceImpl<CreditMapper, Credit> implements CreditService {

    @Override
    public Credit queryUserCredit(String userId) {
        LambdaQueryWrapper<Credit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Credit::getUserId, userId);
        Credit credit = this.getOne(wrapper);
        if (credit == null) {
            credit = new Credit();
            credit.setUserId(userId);
            credit.setCreditScore(70);
            credit.setLastUpdate(LocalDateTime.now());
            this.save(credit);
        }
        return credit;
    }

    @Override
    public void updateCredit(String userId, Integer score) {
        LambdaQueryWrapper<Credit> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Credit::getUserId, userId);
        Credit credit = this.getOne(wrapper);
        if (credit == null) {
            credit = new Credit();
            credit.setUserId(userId);
            credit.setCreditScore(70 + score);
        } else {
            int newScore = credit.getCreditScore() + score;
            newScore = Math.max(0, Math.min(100, newScore));
            credit.setCreditScore(newScore);
        }
        credit.setLastUpdate(LocalDateTime.now());
        this.saveOrUpdate(credit);
    }
}
