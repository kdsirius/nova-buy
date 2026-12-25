package com.sirius.mall.client;

import com.sirius.mall.model.Product;

/** 商品查询客户端；业务层不依赖具体远程协议或商品 DTO。 */
public interface IProductClient {

    /**
     * @param productId 商品 ID
     * @return 商品快照
     */
    Product queryProductByProductId(String productId);

}
