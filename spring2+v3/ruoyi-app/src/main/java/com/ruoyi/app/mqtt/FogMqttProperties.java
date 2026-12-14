package com.ruoyi.app.mqtt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Fog MQTT properties (fog.mqtt)
 */
@Component
@ConfigurationProperties(prefix = "fog.mqtt")
public class FogMqttProperties
{
    private boolean enabled = true;

    private String host = "127.0.0.1";

    private int port = 1883;

    private String username;

    private String password;

    private String clientId = "wusen_backend_test001";

    private String upTopic = "fog/test/up";

    private String downTopic = "fog/test/down";

    private int qos = 1;

    private long commandTimeoutMs = 8000L;

    private boolean automaticReconnect = true;

    private boolean cleanSession = true;

    private int connectionTimeout = 10;

    private int keepAliveInterval = 30;

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getHost()
    {
        return host;
    }

    public void setHost(String host)
    {
        this.host = host;
    }

    public int getPort()
    {
        return port;
    }

    public void setPort(int port)
    {
        this.port = port;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getClientId()
    {
        return clientId;
    }

    public void setClientId(String clientId)
    {
        this.clientId = clientId;
    }

    public String getUpTopic()
    {
        return upTopic;
    }

    public void setUpTopic(String upTopic)
    {
        this.upTopic = upTopic;
    }

    public String getDownTopic()
    {
        return downTopic;
    }

    public void setDownTopic(String downTopic)
    {
        this.downTopic = downTopic;
    }

    public int getQos()
    {
        return qos;
    }

    public void setQos(int qos)
    {
        this.qos = qos;
    }

    public long getCommandTimeoutMs()
    {
        return commandTimeoutMs;
    }

    public void setCommandTimeoutMs(long commandTimeoutMs)
    {
        this.commandTimeoutMs = commandTimeoutMs;
    }

    public boolean isAutomaticReconnect()
    {
        return automaticReconnect;
    }

    public void setAutomaticReconnect(boolean automaticReconnect)
    {
        this.automaticReconnect = automaticReconnect;
    }

    public boolean isCleanSession()
    {
        return cleanSession;
    }

    public void setCleanSession(boolean cleanSession)
    {
        this.cleanSession = cleanSession;
    }

    public int getConnectionTimeout()
    {
        return connectionTimeout;
    }

    public void setConnectionTimeout(int connectionTimeout)
    {
        this.connectionTimeout = connectionTimeout;
    }

    public int getKeepAliveInterval()
    {
        return keepAliveInterval;
    }

    public void setKeepAliveInterval(int keepAliveInterval)
    {
        this.keepAliveInterval = keepAliveInterval;
    }

    public String brokerUrl()
    {
        return "tcp://" + host + ":" + port;
    }
}