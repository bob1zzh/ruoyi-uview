package com.ruoyi.app.mqtt;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/**
 * Fog MQTT protocol service: state cache, send-and-wait by res
 */
@Service
public class FogProtocolService
{
    private static final Logger log = LoggerFactory.getLogger(FogProtocolService.class);

    @Autowired
    private FogMqttProperties properties;

    @Lazy
    @Autowired
    private FogMqttClient mqttClient;

    private final FogDeviceState state = new FogDeviceState();

    private final ConcurrentHashMap<String, PendingRequest> pending = new ConcurrentHashMap<>();

    public FogDeviceState getState()
    {
        return state;
    }

    public void onMqttConnected()
    {
        state.setOnline(true);
        log.info("Fog protocol: MQTT connected");
    }

    public void onMqttDisconnected()
    {
        state.setOnline(false);
        log.warn("Fog protocol: MQTT disconnected");
    }

    /**
     * Device uplink: merge state; wake pending request when res exists
     */
    public void onUplink(Map<String, Object> payload)
    {
        if (payload == null || payload.isEmpty())
        {
            return;
        }
        state.merge(payload);

        Object resObj = payload.get("res");
        String res = resObj == null ? "" : String.valueOf(resObj);
        if (res.isEmpty())
        {
            return;
        }
        PendingRequest req = pending.get(res);
        if (req != null)
        {
            req.offer(payload);
        }
    }

    /**
     * Read cached status; optional force readsta
     */
    public Map<String, Object> readStatus(boolean refresh) throws Exception
    {
        if (refresh)
        {
            Map<String, Object> cmd = new LinkedHashMap<>();
            cmd.put("cmd", "readsta");
            Map<String, Object> reply = sendAndWait(cmd, properties.getCommandTimeoutMs());
            return buildView(reply);
        }
        return buildView(null);
    }

    /**
     * Raw command with auto res, wait reply
     */
    public Map<String, Object> rawCommand(Map<String, Object> payload) throws Exception
    {
        if (payload == null || payload.isEmpty())
        {
            throw new IllegalArgumentException("command payload is empty");
        }
        Map<String, Object> cmd = new LinkedHashMap<>(payload);
        cmd.remove("res");
        Map<String, Object> reply = sendAndWait(cmd, properties.getCommandTimeoutMs());
        return buildView(reply);
    }

    /**
     * Publish only, do not wait
     */
    public void publishOnly(Map<String, Object> payload) throws MqttException
    {
        ensureConnected();
        Map<String, Object> cmd = new LinkedHashMap<>(payload == null ? new LinkedHashMap<>() : payload);
        if (!cmd.containsKey("res") || cmd.get("res") == null || String.valueOf(cmd.get("res")).isEmpty())
        {
            cmd.put("res", nextRes());
        }
        mqttClient.publish(cmd);
    }

    public Map<String, Object> connectionInfo()
    {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("enabled", properties.isEnabled());
        info.put("connected", mqttClient.isConnected());
        info.put("broker", properties.brokerUrl());
        info.put("clientId", properties.getClientId());
        info.put("upTopic", properties.getUpTopic());
        info.put("downTopic", properties.getDownTopic());
        info.put("updatedAt", state.getUpdatedAt());
        info.put("hasState", !state.isEmpty());
        info.put("online", state.isOnline());
        return info;
    }

    public Map<String, Object> buildView(Map<String, Object> lastReply)
    {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("mqtt", connectionInfo());
        view.put("fields", state.snapshot());
        view.put("lastRes", state.getLastRes());
        view.put("lastC95", state.getLastC95());
        if (lastReply != null)
        {
            view.put("lastReply", lastReply);
        }
        return view;
    }

    private Map<String, Object> sendAndWait(Map<String, Object> cmd, long timeoutMs) throws Exception
    {
        ensureConnected();
        String res = nextRes();
        cmd.put("res", res);

        PendingRequest pendingReq = new PendingRequest();
        pending.put(res, pendingReq);
        try
        {
            mqttClient.publish(cmd);
            Map<String, Object> reply = pendingReq.await(timeoutMs);
            if (reply == null)
            {
                throw new IllegalStateException("wait device reply timeout (" + timeoutMs + "ms), res=" + res);
            }
            return reply;
        }
        finally
        {
            pending.remove(res);
        }
    }

    private void ensureConnected() throws MqttException
    {
        if (!properties.isEnabled())
        {
            throw new IllegalStateException("MQTT disabled (fog.mqtt.enabled=false)");
        }
        if (!mqttClient.isConnected())
        {
            mqttClient.connectAsync();
            throw new IllegalStateException("MQTT not connected, reconnecting, retry later");
        }
    }

    private String nextRes()
    {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private static final class PendingRequest
    {
        private final CountDownLatch latch = new CountDownLatch(1);

        private final AtomicReference<Map<String, Object>> payload = new AtomicReference<>();

        void offer(Map<String, Object> map)
        {
            payload.set(map);
            latch.countDown();
        }

        Map<String, Object> await(long timeoutMs) throws InterruptedException
        {
            boolean ok = latch.await(timeoutMs, TimeUnit.MILLISECONDS);
            return ok ? payload.get() : null;
        }
    }
}