package com.sirius.groupbuy;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 拼团服务三级包隔离与基础应用配置契约守卫（纯内存）。
 */
class PackageBoundaryUnitTest {

    @Test
    void shouldIsolateGroupBuyScanRootFromCommonStarterAndAlignAppName() throws Exception {
        String appPackage = GroupBuyApplication.class.getPackage().getName();
        assertEquals("com.sirius.groupbuy", appPackage);
        assertFalse("com.sirius.common".startsWith(appPackage),
                "Starter 包不能位于业务主类默认 @ComponentScan 扫描根之下");

        String importsPath = "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports";
        List<String> siriusAutoConfigClasses = new ArrayList<>();
        Enumeration<URL> resources = getClass().getClassLoader().getResources(importsPath);
        while (resources.hasMoreElements()) {
            URL url = resources.nextElement();
            try (InputStream is = url.openStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#") && trimmed.startsWith("com.sirius.")) {
                        siriusAutoConfigClasses.add(trimmed);
                    }
                }
            }
        }
        assertTrue(siriusAutoConfigClasses.contains("com.sirius.common.dcc.config.DccAutoConfiguration"),
                "类路径 AutoConfiguration.imports 缺少 DccAutoConfiguration");
        assertTrue(siriusAutoConfigClasses.contains("com.sirius.common.ratelimiter.config.RateLimiterAutoConfiguration"),
                "类路径 AutoConfiguration.imports 缺少 RateLimiterAutoConfiguration");
        for (String className : siriusAutoConfigClasses) {
            assertTrue(className.startsWith("com.sirius.common."), "Starter 自动配置类应位于 com.sirius.common 下: " + className);
            assertFalse(className.startsWith(appPackage + "."), "禁止业务主类默认 @ComponentScan 误扫自动配置类: " + className);
            assertNotNull(Class.forName(className));
        }

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.yml")) {
            assertNotNull(is, "缺少 application.yml");
            String yaml = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            assertTrue(yaml.contains("application:\n    name: nova-group-buy-service")
                            || yaml.contains("application:\r\n    name: nova-group-buy-service"),
                    "application.yml 应使用标准 spring.application.name: nova-group-buy-service");
            assertTrue(yaml.contains("nova:\n  dcc:") || yaml.contains("nova:\r\n  dcc:"),
                    "application.yml 应使用 nova.dcc 配置前缀");
            assertFalse(yaml.contains("sirius:"), "application.yml 不应残留旧 sirius.wrench 配置前缀");
        }
    }
}
