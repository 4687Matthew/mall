package com.gateway.config;

import com.alibaba.csp.sentinel.datasource.ReadableDataSource;
import com.alibaba.csp.sentinel.datasource.nacos.NacosDataSource;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Properties;

@Component
public class SentinelConfig  implements CommandLineRunner {

    @Value("${spring.cloud.nacos.discovery.server-addr}")
    private String nacosAddress;

    @Value("${sentinel.flowDataId}")
    private String flowDataId;

    @Value("${sentinel.degradeDataId}")
    private String degradeDataId;

    @Value("${sentinel.group-id}")
    private String groupId;

    @Value("${sentinel.namespace}")
    private String namespace;

    @Override
    public void run(String... args) {

        // 配置Nacos连接属性
        Properties properties = new Properties();
        properties.put("serverAddr", nacosAddress);
        properties.put("namespace", namespace);

        // 初始化流控规则
        initFlowRules(properties);

        // 初始化熔断规则
        initDegradeRules(properties);

    }

    private void initFlowRules(Properties properties) {
        ReadableDataSource<String, List<FlowRule>> flowRuleDataSource = new NacosDataSource<>(
                properties,
                groupId,
                flowDataId,
                source -> JSON.parseObject(source, new TypeReference<>() {
                })
        );
        FlowRuleManager.register2Property(flowRuleDataSource.getProperty());
    }

    private void initDegradeRules(Properties properties) {
        ReadableDataSource<String, List<DegradeRule>> degradeRuleDataSource = new NacosDataSource<>(
                properties,
                groupId,
                degradeDataId,
                source -> JSON.parseObject(source, new TypeReference<>() {
                })
        );
        DegradeRuleManager.register2Property(degradeRuleDataSource.getProperty());
    }

}
