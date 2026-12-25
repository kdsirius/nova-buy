package com.sirius.common;

import com.sirius.common.dcc.config.DccAutoConfiguration;
import com.sirius.common.dcc.config.DccProperties;
import com.sirius.common.dcc.core.DccBeanPostProcessor;
import com.sirius.common.dcc.core.DccConfigManager;
import com.sirius.common.dcc.core.DccConfigPublisher;
import com.sirius.common.ratelimiter.config.RateLimiterAutoConfiguration;
import com.sirius.common.ratelimiter.core.RateLimiterDynamicSwitch;
import com.sirius.common.ratelimiter.core.RateLimiterKeyResolver;
import com.sirius.common.ratelimiter.core.RateLimiterMethodInterceptor;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.redisson.api.RBucket;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * nova-buy-common 自动装配纯内存守卫测试（零外部中间件依赖）。
 */
class CommonAutoConfigurationUnitTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    DccAutoConfiguration.class,
                    RateLimiterAutoConfiguration.class));

    @Test
    @SuppressWarnings("unchecked")
    void shouldAutoConfigureDccAndRateLimiterWhenRedissonPresent() {
        RedissonClient redissonClient = Mockito.mock(RedissonClient.class);
        RTopic topic = Mockito.mock(RTopic.class);
        RBucket<Object> bucket = Mockito.mock(RBucket.class);
        when(redissonClient.getTopic("NOVA_DCC_TOPIC_group-buy-market")).thenReturn(topic);
        when(redissonClient.getBucket(anyString())).thenReturn(bucket);
        when(bucket.isExists()).thenReturn(false);

        contextRunner
                .withBean(RedissonClient.class, () -> redissonClient)
                .withPropertyValues(
                        "nova.dcc.enabled=true",
                        "nova.dcc.system=group-buy-market",
                        "nova.rate-limiter.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(DccProperties.class);
                    assertThat(context).hasSingleBean(DccConfigManager.class);
                    assertThat(context).hasSingleBean(DccConfigPublisher.class);
                    assertThat(context).hasSingleBean(DccBeanPostProcessor.class);
                    assertThat(context).hasBean("dccConfigTopic");

                    DccProperties dccProperties = context.getBean(DccProperties.class);
                    assertThat(dccProperties.buildTopicName()).isEqualTo("NOVA_DCC_TOPIC_group-buy-market");
                    assertThat(dccProperties.buildConfigKey("downgradeSwitch"))
                            .isEqualTo("group-buy-market_dcc_downgradeSwitch");
                    verify(redissonClient).getTopic("NOVA_DCC_TOPIC_group-buy-market");

                    assertThat(context).hasSingleBean(RateLimiterDynamicSwitch.class);
                    assertThat(context).hasSingleBean(RateLimiterKeyResolver.class);
                    assertThat(context).hasSingleBean(RateLimiterMethodInterceptor.class);
                    assertThat(context).hasBean("rateLimiterPointcutAdvisor");
                    assertThat(context.getBean("rateLimiterPointcutAdvisor")).isInstanceOf(Advisor.class);

                    BeanDefinition advisorDef = context.getBeanFactory().getBeanDefinition("rateLimiterPointcutAdvisor");
                    BeanDefinition interceptorDef = context.getBeanFactory().getBeanDefinition("rateLimiterMethodInterceptor");
                    assertThat(advisorDef.getRole()).isEqualTo(BeanDefinition.ROLE_INFRASTRUCTURE);
                    assertThat(interceptorDef.getRole()).isEqualTo(BeanDefinition.ROLE_INFRASTRUCTURE);
                });
    }

    @Test
    void shouldSkipDccWhenRedissonAbsentButKeepRateLimiterActive() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(DccConfigManager.class);
            assertThat(context).doesNotHaveBean(DccConfigPublisher.class);
            assertThat(context).doesNotHaveBean(DccBeanPostProcessor.class);

            assertThat(context).hasSingleBean(RateLimiterDynamicSwitch.class);
            assertThat(context).hasSingleBean(RateLimiterMethodInterceptor.class);
            assertThat(context).hasBean("rateLimiterPointcutAdvisor");
        });
    }

    @Test
    void shouldDisableDccAndRateLimiterWhenPropertiesFalse() {
        RedissonClient redissonClient = Mockito.mock(RedissonClient.class);

        contextRunner
                .withBean(RedissonClient.class, () -> redissonClient)
                .withPropertyValues(
                        "nova.dcc.enabled=false",
                        "nova.rate-limiter.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(DccConfigManager.class);
                    assertThat(context).doesNotHaveBean(DccConfigPublisher.class);
                    assertThat(context).doesNotHaveBean(RateLimiterMethodInterceptor.class);
                    assertThat(context).doesNotHaveBean("rateLimiterPointcutAdvisor");
                });
    }

    @Test
    void shouldLoadAllClassesDeclaredInAutoConfigurationImports() throws Exception {
        String resource = "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports";
        List<String> classNames = new ArrayList<>();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertThat(is).as("缺少 %s", resource).isNotNull();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                        classNames.add(trimmed);
                    }
                }
            }
        }

        assertThat(classNames).containsExactlyInAnyOrder(
                DccAutoConfiguration.class.getName(),
                RateLimiterAutoConfiguration.class.getName());
        for (String className : classNames) {
            assertThat(className).startsWith("com.sirius.common.");
            assertThat(Class.forName(className)).isNotNull();
        }
    }
}
