package com.ruoyi.app.service;

import org.springframework.stereotype.Service;

@Service
public class DistributionRewardService
{
    public static final String INVITE_REWARD_KEY = "app.invite.reward";
    public static final String DIRECT_ORDER_RATE_KEY = "app.direct.order.rate";
    public static final String INDIRECT_ORDER_RATE_KEY = "app.indirect.order.rate";

    public void rewardInviteSuccess(Long parentId, Long userId)
    {
    }
}
