package com.ruoyi.app.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.mqtt.FogProtocolService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * Fog device MQTT API
 */
@RestController
@RequestMapping("/api/fog")
@MyToken(required = false)
public class AppFogController extends BaseController
{
    @Autowired
    private FogProtocolService fogProtocolService;

    /**
     * MQTT connection info
     * GET /api/fog/conn
     */
    @GetMapping("/conn")
    public AjaxResult conn()
    {
        return success(fogProtocolService.connectionInfo());
    }

    /**
     * Device status (optional force readsta)
     * POST /api/fog/status  { "refresh": true }
     */
    @PostMapping("/status")
    public AjaxResult status(@RequestBody(required = false) Map<String, Object> body)
    {
        try
        {
            boolean refresh = body != null && Boolean.TRUE.equals(body.get("refresh"));
            if (!refresh && fogProtocolService.getState().isEmpty())
            {
                refresh = true;
            }
            return success(fogProtocolService.readStatus(refresh));
        }
        catch (Exception e)
        {
            return error(e.getMessage());
        }
    }

    /**
     * Raw command and wait reply
     * POST /api/fog/raw
     */
    @PostMapping("/raw")
    public AjaxResult raw(@RequestBody Map<String, Object> body)
    {
        try
        {
            return success(fogProtocolService.rawCommand(body));
        }
        catch (Exception e)
        {
            return error(e.getMessage());
        }
    }

    /**
     * Publish only (debug)
     * POST /api/fog/publish
     */
    @PostMapping("/publish")
    public AjaxResult publish(@RequestBody Map<String, Object> body)
    {
        try
        {
            fogProtocolService.publishOnly(body);
            return success(fogProtocolService.connectionInfo());
        }
        catch (Exception e)
        {
            return error(e.getMessage());
        }
    }
}