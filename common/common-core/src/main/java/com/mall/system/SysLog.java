package com.mall.system;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 系统日志实体
 */
@Data
@Entity
@Table(name = "sys_log")
public class SysLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 操作描述
     */
    @Column(name = "operation", length = 500)
    private String operation;

    /**
     * 操作类型
     */
    @Column(name = "type", length = 50)
    private String type;

    /**
     * 请求方法名
     */
    @Column(name = "method", length = 255)
    private String method;

    /**
     * 请求参数
     */
    @Column(name = "params", columnDefinition = "TEXT")
    private String params;

    /**
     * 执行时间（毫秒）
     */
    @Column(name = "execution_time")
    private Long executionTime;

    /**
     * 请求IP
     */
    @Column(name = "ip", length = 50)
    private String ip;

    /**
     * 请求URI
     */
    @Column(name = "uri", length = 500)
    private String uri;

    /**
     * 请求方式（GET、POST等）
     */
    @Column(name = "http_method", length = 10)
    private String httpMethod;

    /**
     * 操作用户ID
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @Column(name = "username", length = 100)
    private String username;

    /**
     * 响应结果
     */
    @Column(name = "response", columnDefinition = "TEXT")
    private String response;

    /**
     * 操作状态（0-失败，1-成功）
     */
    @Column(name = "status")
    private Integer status;

    /**
     * 错误信息
     */
    @Column(name = "error_msg", columnDefinition = "TEXT")
    private String errorMsg;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /**
     * 用户代理（浏览器信息）
     */
    @Column(name = "user_agent", length = 1000)
    private String userAgent;

    /**
     * 请求来源
     */
    @Column(name = "referer", length = 1000)
    private String referer;
}
