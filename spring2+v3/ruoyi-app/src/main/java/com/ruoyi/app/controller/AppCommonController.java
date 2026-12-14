package com.ruoyi.app.controller;

import com.ruoyi.app.service.ISmsService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysDictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 通用接口控制器
 */
@RestController
@RequestMapping("/api/common")
public class AppCommonController extends BaseController {

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    private ISmsService smsService;

    /**
     * 根据字典类型查询字典数据
     */
    @GetMapping("/dictDataList/{dictType}")
    public AjaxResult dictDataList(@PathVariable String dictType) {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (data == null) {
            data = new ArrayList<SysDictData>();
        }
        return success(data);
    }

    /**
     * 发送短信验证码
     * 参数格式: {"phone": "138xxxxxxxx"}
     */
    @PostMapping("/sendSms")
    public AjaxResult sendSms(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        if (StringUtils.isEmpty(phone)) {
            return error("手机号不能为空");
        }
        if (smsService.sendSmsCode(phone)) {
            return success("验证码发送成功");
        }
        return error("验证码发送失败");
    }
}
