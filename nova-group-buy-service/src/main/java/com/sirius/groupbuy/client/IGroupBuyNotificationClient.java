package com.sirius.groupbuy.client;

import com.sirius.groupbuy.model.bo.NotifyTaskBO;


public interface IGroupBuyNotificationClient {
    /**
     * 只返回本次发送结果；是否再试由领域服务决定。
     */
    String groupBuyNotify(NotifyTaskBO task) throws Exception;
}
