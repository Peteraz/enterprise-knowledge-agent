package com.payment.agent.system.api.response;

/**
 * 连接枚举定义。
 */
public class ConnectionStatusResponse {

    private final ServiceStatus mysql;
    private final ServiceStatus redis;
    private final ServiceStatus elasticsearch;

    public ConnectionStatusResponse(ServiceStatus mysql, ServiceStatus redis, ServiceStatus elasticsearch) {
        this.mysql = mysql;
        this.redis = redis;
        this.elasticsearch = elasticsearch;
    }

    public ServiceStatus getMysql() { return mysql; }
    public ServiceStatus getRedis() { return redis; }
    public ServiceStatus getElasticsearch() { return elasticsearch; }

    /**
 * 连接枚举定义。
 */
    public static class ServiceStatus {
        private final String name;
        private final String status;
        private final String message;

        public ServiceStatus(String name, String status, String message) {
            this.name = name;
            this.status = status;
            this.message = message;
        }

        public String getName() { return name; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }
}
