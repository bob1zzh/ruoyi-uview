package com.ruoyi.app.mqtt;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;

/**
 * MQTT client: subscribe up-topic, publish down-topic
 */
@Component
public class FogMqttClient implements MqttCallbackExtended
{
    private static final Logger log = LoggerFactory.getLogger(FogMqttClient.class);

    @Autowired
    private FogMqttProperties properties;

    @Autowired
    private FogProtocolService protocolService;

    private volatile MqttClient client;

    private final AtomicBoolean connecting = new AtomicBoolean(false);

    @PostConstruct
    public void start()
    {
        if (!properties.isEnabled())
        {
            log.warn("Fog MQTT disabled (fog.mqtt.enabled=false)");
            return;
        }
        connectAsync();
    }

    @PreDestroy
    public void stop()
    {
        try
        {
            if (client != null && client.isConnected())
            {
                client.disconnect();
            }
            if (client != null)
            {
                client.close();
            }
        }
        catch (Exception e)
        {
            log.warn("Close MQTT client failed: {}", e.getMessage());
        }
    }

    public boolean isConnected()
    {
        return client != null && client.isConnected();
    }

    public synchronized void connectAsync()
    {
        if (!properties.isEnabled() || connecting.get())
        {
            return;
        }
        connecting.set(true);
        Thread t = new Thread(() -> {
            try
            {
                doConnect();
            }
            finally
            {
                connecting.set(false);
            }
        }, "fog-mqtt-connect");
        t.setDaemon(true);
        t.start();
    }

    private synchronized void doConnect()
    {
        try
        {
            if (client != null && client.isConnected())
            {
                return;
            }
            if (client != null)
            {
                try
                {
                    client.close();
                }
                catch (Exception ignored)
                {
                }
            }

            String broker = properties.brokerUrl();
            String clientId = properties.getClientId();
            log.info("Fog MQTT connecting... broker={}, clientId={}, up={}, down={}",
                    broker, clientId, properties.getUpTopic(), properties.getDownTopic());

            client = new MqttClient(broker, clientId, new MemoryPersistence());
            client.setCallback(this);

            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(properties.isAutomaticReconnect());
            options.setCleanSession(properties.isCleanSession());
            options.setConnectionTimeout(properties.getConnectionTimeout());
            options.setKeepAliveInterval(properties.getKeepAliveInterval());
            if (properties.getUsername() != null && !properties.getUsername().isEmpty())
            {
                options.setUserName(properties.getUsername());
            }
            if (properties.getPassword() != null)
            {
                options.setPassword(properties.getPassword().toCharArray());
            }

            client.connect(options);
            client.subscribe(properties.getUpTopic(), properties.getQos());
            log.info("Fog MQTT connected, subscribed: {}", properties.getUpTopic());
            protocolService.onMqttConnected();
        }
        catch (Exception e)
        {
            log.error("Fog MQTT connect failed: {}", e.getMessage(), e);
        }
    }

    public void publish(Map<String, Object> payload) throws MqttException
    {
        if (!isConnected())
        {
            connectAsync();
            throw new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        }
        String json = JSON.toJSONString(payload);
        MqttMessage message = new MqttMessage(json.getBytes(StandardCharsets.UTF_8));
        message.setQos(properties.getQos());
        message.setRetained(false);
        client.publish(properties.getDownTopic(), message);
        log.info("MQTT publish [{}]: {}", properties.getDownTopic(), json);
    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI)
    {
        log.info("Fog MQTT connectComplete reconnect={}, uri={}", reconnect, serverURI);
        try
        {
            if (client != null && client.isConnected())
            {
                client.subscribe(properties.getUpTopic(), properties.getQos());
            }
        }
        catch (Exception e)
        {
            log.error("Resubscribe failed: {}", e.getMessage(), e);
        }
    }

    @Override
    public void connectionLost(Throwable cause)
    {
        log.warn("Fog MQTT connectionLost: {}", cause == null ? "unknown" : cause.getMessage());
        protocolService.onMqttDisconnected();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message)
    {
        String body = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.info("MQTT uplink [{}]: {}", topic, body);
        try
        {
            Map<String, Object> map = JSON.parseObject(body, new TypeReference<Map<String, Object>>() {});
            protocolService.onUplink(map);
        }
        catch (Exception e)
        {
            log.error("Parse uplink MQTT failed: {}", e.getMessage(), e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token)
    {
        // no-op
    }
}