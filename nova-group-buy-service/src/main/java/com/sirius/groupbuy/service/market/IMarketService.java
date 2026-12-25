package com.sirius.groupbuy.service.market;

import com.sirius.groupbuy.model.bo.TrialBalanceBO;
import com.sirius.groupbuy.model.bo.UserGroupBuyOrderDetailBO;
import com.sirius.groupbuy.model.bo.TeamStatisticBO;

import java.util.List;

public interface IMarketService {

    List<UserGroupBuyOrderDetailBO> queryInProgressUserGroupBuyOrderDetailList(
            Long activityId, String userId, Integer ownerCount, Integer randomCount);

    TeamStatisticBO queryTeamStatisticByActivityId(Long activityId);

    TrialBalanceBO indexMarketTrial(com.sirius.groupbuy.model.dto.request.MarketProductRequest request) throws Exception;
}
