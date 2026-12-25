package com.sirius.mall;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商城服务三级包隔离与基础应用配置契约守卫（纯内存）。
 */
class PackageBoundaryUnitTest {

    @Test
    void shouldIsolateMallScanRootFromCommonStarterAndAlignAppName() throws Exception {
        String appPackage = MallApplication.class.getPackage().getName();
        assertEquals("com.sirius.mall", appPackage);
        assertFalse("com.sirius.common".startsWith(appPackage),
                "Starter 包不能位于商城启动类默认 @ComponentScan 扫描根之下");
        assertFalse("com.sirius.groupbuy".startsWith(appPackage),
                "拼团包不能位于商城启动类扫描根之下");

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.yml")) {
            assertNotNull(is, "缺少 application.yml");
            String yaml = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            assertTrue(yaml.contains("application:\n    name: nova-mall-service")
                            || yaml.contains("application:\r\n    name: nova-mall-service"),
                    "application.yml 应使用标准 spring.application.name: nova-mall-service");
            assertFalse(yaml.contains("s-pay-mall-service"),
                    "application.yml 不应残留旧服务名 s-pay-mall-service");
        }
    }
}
