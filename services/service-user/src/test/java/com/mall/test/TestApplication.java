package com.mall.test;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;
import java.util.Properties;

@EnableDiscoveryClient
@SpringBootApplication
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

    @EventListener
    public void handleContextRefresh(ContextRefreshedEvent event) throws NacosException {
        // 关键修复：从事件中获取应用上下文，再得到环境对象
        ConfigurableEnvironment environment = (ConfigurableEnvironment) event.getApplicationContext().getEnvironment();

        System.out.println("=== Application Context 已刷新，开始打印 Nacos 配置 ===\n");

        System.out.println("=== 1. 检查所有配置源 ===");
        environment.getPropertySources().forEach(propertySource -> {
            System.out.println("配置源名称: " + propertySource.getName());
        });

        System.out.println("\n=== 2. 重点检查 Nacos 远程配置 ===");
        boolean foundNacosConfig = false;
        for (org.springframework.core.env.PropertySource<?> propertySource : environment.getPropertySources()) {
            String sourceName = propertySource.getName();
            // 匹配Nacos远程配置的属性源（通常是这种格式）
            if (sourceName.startsWith("nacos-config-") || sourceName.contains("NACOS") || sourceName.contains("nacos")) {
                foundNacosConfig = true;
                System.out.println("\n>>> 找到 Nacos 远程配置源: " + sourceName);
                if (propertySource instanceof MapPropertySource) {
                    Map<String, Object> sourceMap = ((MapPropertySource) propertySource).getSource();
                    System.out.println(">>> 共包含 " + sourceMap.size() + " 条配置:");
                    // 按字母顺序输出
                    sourceMap.entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .forEach(entry -> {
                                String key = entry.getKey();
                                Object value = entry.getValue();
                                // 格式化输出，对齐更美观
                                System.out.printf("  %-40s = %s%n", key, value);
                            });
                }
                System.out.println(); // 空行分隔
            }
        }

        if (!foundNacosConfig) {
            System.out.println("!!! 未找到 Nacos 远程配置源。");
            System.out.println("!!! 可能原因: 1) 未正确引入 nacos-config 依赖");
            System.out.println("!!!          2) 配置不正确");
            System.out.println("!!!          3) Nacos 服务不可达或配置不存在");
        }

        System.out.println("\n=== 3. 直接查询关键配置项 ===");
        // 查询Seata相关的配置项示例
        String[] keysToCheck = {
                "store.db.dbType",
                "store.db.url",
                "store.mode",
                "service.vgroupMapping.my_test_tx_group", // 你可以改为自己关心的配置项
                "seata.service.vgroup-mapping.default_tx_group",
                "rocketmq.producer.group"
        };

        for (String key : keysToCheck) {
            String value = environment.getProperty(key);
            System.out.printf("%-50s = %s%n", key, (value != null ? value : "(null)"));
        }

        System.out.println("\n=== 4. 诊断Nacos配置拉取状态 ===");
// 1. 检查Nacos客户端的本地缓存（如果存在）
        java.io.File cacheFile = new java.io.File(
                System.getProperty("user.home"),
                String.format("nacos/config/%s-%s/%s",
                        environment.getProperty("spring.cloud.nacos.config.server-addr", "defaultAddr")
                                .replace(":", "-"),
                        environment.getProperty("spring.cloud.nacos.config.namespace", "defaultNamespace"),
                        "seataServer.properties"
                )
        );
        System.out.println("Nacos本地缓存文件路径: " + cacheFile.getAbsolutePath());
        System.out.println("本地缓存文件是否存在: " + cacheFile.exists());

// 2. 直接检查环境变量中是否有来自Nacos的错误信息（更可靠）
        System.out.println("\n检查 'spring.cloud.nacos.config.import' 相关属性:");
        environment.getPropertySources().forEach(ps -> {
            if (ps.getName().contains("application") || ps.getName().contains("nacos")) {
                if (ps instanceof MapPropertySource) {
                    ((MapPropertySource) ps).getSource().forEach((key, value) -> {
                        if (key.contains("import") || key.contains("fail") || key.contains("error")) {
                            System.out.printf("  %-60s = %s%n", key, value);
                        }
                    });
                }
            }
        });


        Properties p = new Properties();
        p.put("serverAddr", "ubuntu3:8848");
        // 一定要指定和 yml 里相同的租户
        p.put("namespace", "102c4992-e362-4785-aadf-776198d855b6");
        // 关键：把用户名密码留空，强制走匿名
        ConfigService svc = NacosFactory.createConfigService(p);
        String content = svc.getConfig("seataServer.properties", "SEATA_GROUP", 3000);
        System.out.println("==== 内容长度 = " + (content == null ? -1 : content.length()));
        if (content != null) {
            System.out.println("==== 原始内容前500字符 ====");
            System.out.println(content.substring(0, Math.min(500, content.length())));

            // 检查是否有BOM头等不可见字符
            System.out.println("==== 检查前10个字符的Unicode码 ====");
            for (int i = 0; i < Math.min(10, content.length()); i++) {
                System.out.printf("char[%d]: %c (0x%04X)%n", i, content.charAt(i), (int) content.charAt(i));
            }
        }

        System.out.println("\n=== 检查结束 ===");
    }
}