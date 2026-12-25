package com.sirius.groupbuy.service.trade;

import com.sirius.groupbuy.model.dto.request.LockMarketPayOrderRequestDTO;
import com.sirius.groupbuy.model.dto.response.LockMarketPayOrderResponseDTO;
import com.sirius.groupbuy.model.dto.response.SettlementMarketPayOrderResponseDTO;
import com.sirius.groupbuy.model.dto.request.SettlementMarketPayOrderRequestDTO;

public interface ITradeService {

    LockMarketPayOrderResponseDTO lockMarketPayOrder(LockMarketPayOrderRequestDTO request)
            throws Exception;

    SettlementMarketPayOrderResponseDTO settlementMarketPayOrder(SettlementMarketPayOrderRequestDTO request)
            throws Exception;

}
