package com.ruoyi.app.mqtt;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cached device uplink fields
 */
public class FogDeviceState
{
    private final ConcurrentHashMap<String, Object> fields = new ConcurrentHashMap<>();

    private volatile long updatedAt;

    private volatile String lastRes = "";

    private volatile Integer lastC95;

    private volatile boolean online;

    public synchronized void merge(Map<String, Object> payload)
    {
        if (payload == null || payload.isEmpty())
        {
            return;
        }
        for (Map.Entry<String, Object> entry : payload.entrySet())
        {
            String key = entry.getKey();
            if (key == null)
            {
                continue;
            }
            Object value = entry.getValue();
            if ("res".equals(key))
            {
                lastRes = value == null ? "" : String.valueOf(value);
                continue;
            }
            if ("C95".equals(key) && value != null)
            {
                lastC95 = toInt(value);
            }
            if (value != null)
            {
                fields.put(key, value);
            }
        }
        updatedAt = System.currentTimeMillis();
        online = true;
    }

    public Object get(String key)
    {
        return fields.get(key);
    }

    public Integer getInt(String key)
    {
        return toInt(fields.get(key));
    }

    public Double getDouble(String key)
    {
        Object value = fields.get(key);
        if (value == null)
        {
            return null;
        }
        if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }
        try
        {
            return Double.parseDouble(String.valueOf(value));
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public boolean flagOn(String key)
    {
        Integer v = getInt(key);
        return v != null && v == 1;
    }

    public Map<String, Object> snapshot()
    {
        return Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }

    public long getUpdatedAt()
    {
        return updatedAt;
    }

    public String getLastRes()
    {
        return lastRes;
    }

    public Integer getLastC95()
    {
        return lastC95;
    }

    public boolean isOnline()
    {
        return online;
    }

    public void setOnline(boolean online)
    {
        this.online = online;
    }

    public boolean isEmpty()
    {
        return fields.isEmpty();
    }

    private static Integer toInt(Object value)
    {
        if (value == null)
        {
            return null;
        }
        if (value instanceof Number)
        {
            return ((Number) value).intValue();
        }
        try
        {
            String text = String.valueOf(value).trim();
            if (text.isEmpty())
            {
                return null;
            }
            if (text.contains("."))
            {
                return (int) Double.parseDouble(text);
            }
            return Integer.parseInt(text);
        }
        catch (Exception e)
        {
            return null;
        }
    }
}