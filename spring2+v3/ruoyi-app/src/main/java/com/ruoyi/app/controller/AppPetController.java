package com.ruoyi.app.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ruoyi.app.domain.AppConfig;
import com.ruoyi.app.service.IAppConfigService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.domain.AppPet;
import com.ruoyi.app.service.IAppPetService;

import static com.ruoyi.common.core.domain.AjaxResult.success;

/**
 * 宠物列表 前端控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/api/pet")
@MyToken(required = false)
public class AppPetController extends BaseController {
    @Autowired
    private IAppPetService appPetService;

    @Autowired
    private IAppConfigService appConfigService;

    /**
     * 查询宠物列表（公开接口）
     */
    @PostMapping("/petList")
    public Map<String, Object> petList(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "操作成功");

        AppPet query = new AppPet();
        List<AppPet> list = appPetService.selectAppPetList(query);

        // 映射为前端需要的数据结构
        List<Map<String, Object>> result = list.stream().map(pet -> mapPetToFrontend(pet)).collect(Collectors.toList());
        response.put("data", result);

        return response;
    }

    /**
     * 查询宠物列表（分页，后台管理用）
     */
    @PostMapping("/list")
    public TableDataInfo list(@RequestBody AppPet appPet) {
        startPage();
        List<AppPet> list = appPetService.selectAppPetList(appPet);
        return getDataTable(list);
    }

    /**
     * 添加宠物
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody AppPet appPet) {
        return toAjax(appPetService.insertAppPet(appPet));
    }

    /**
     * 修改宠物
     */
    @PostMapping("/edit")
    public AjaxResult edit(@RequestBody AppPet appPet) {
        return toAjax(appPetService.updateAppPet(appPet));
    }

    /**
     * 删除宠物
     */
    @PostMapping("/remove")
    public AjaxResult remove(@RequestBody Long[] ids) {
        return toAjax(appPetService.deleteAppPetByIds(ids));
    }

    /**
     * 将后端宠物实体映射为前端需要的数据结构
     */
    private Map<String, Object> mapPetToFrontend(AppPet pet) {
        Map<String, Object> item = new HashMap<>();

        // 基础信息
        item.put("listKey", "pet-" + pet.getId());
        item.put("id", pet.getId());

        // 宠物类型: 0猫猫，1狗狗，2小宠，3其他
        String petType = "other";
        if (pet.getPetType() != null) {
            if (pet.getPetType() == 0)
                petType = "cat";
            else if (pet.getPetType() == 1)
                petType = "dog";
        }
        item.put("petType", petType);

        // 图片
        item.put("image", pet.getImage());

        // 状态: 0等待领养，1已领养，2下架
        String status = "等待领养";
        if (pet.getStatus() != null) {
            if (pet.getStatus() == 1)
                status = "已领养";
            else if (pet.getStatus() == 2)
                status = "已下架";
        }
        item.put("status", status);

        // 描述
        item.put("desc", pet.getDescription());

        // 标签数组
        List<String> tags = new ArrayList<>();
        // 疫苗状态: 0已接种，1接种中，2未接种
        if (pet.getVaccineStatus() != null) {
            if (pet.getVaccineStatus() == 0)
                tags.add("已接种");
            else if (pet.getVaccineStatus() == 1)
                tags.add("接种中");
        }
        // 性别: 0男生，1女生
        if (pet.getGender() != null) {
            if (pet.getGender() == 0)
                tags.add("男生");
            else if (pet.getGender() == 1)
                tags.add("女生");
        }
        // 绝育状态: 0已绝育，1未绝育
        if (pet.getSterilization() != null) {
            if (pet.getSterilization() == 0)
                tags.add("已绝育");
            else if (pet.getSterilization() == 1)
                tags.add("未绝育");
        }
        // 驱虫状态: 0内驱，1以内驱，2已外驱
        if (pet.getDeworming() != null) {
            if (pet.getDeworming() == 0)
                tags.add("内驱");
            else if (pet.getDeworming() == 1)
                tags.add("内外驱");
            else if (pet.getDeworming() == 2)
                tags.add("已外驱");
        }
        item.put("tags", tags);

        // 年龄描述
        String age = "";
        if (pet.getAgeStage() != null) {
            switch (pet.getAgeStage()) {
                case 0:
                    age = "幼年(0-6个月)";
                    break;
                case 1:
                    age = "青年(7个月-2岁)";
                    break;
                case 2:
                    age = "壮年(3-5岁)";
                    break;
                case 3:
                    age = "中年(6-10岁)";
                    break;
                case 4:
                    age = "老年(11岁+)";
                    break;
            }
        }
        item.put("age", age);

        // 位置
        String location = "";
        if (pet.getCity() != null)
            location += pet.getCity();
        if (pet.getDistrict() != null)
            location += " " + pet.getDistrict();
        item.put("location", location);

        // 发布者信息
        item.put("publisherAvatar", pet.getPublisherAvatar() != null ? pet.getPublisherAvatar()
                : "https://cdn.uviewui.com/uview/album/2.jpg");
        item.put("publisherName", pet.getPublisherName());
        item.put("verified", pet.getPublisherRealname() != null && pet.getPublisherRealname() == 1);

        // 过滤字段
        item.put("gender", pet.getGender() != null && pet.getGender() == 1 ? "female" : "male");

        String ageGroup = "young";
        if (pet.getAgeStage() != null) {
            switch (pet.getAgeStage()) {
                case 0:
                    ageGroup = "baby";
                    break;
                case 1:
                    ageGroup = "young";
                    break;
                case 2:
                    ageGroup = "prime";
                    break;
                case 3:
                    ageGroup = "middle";
                    break;
                case 4:
                    ageGroup = "old";
                    break;
            }
        }
        item.put("ageGroup", ageGroup);

        String vaccine = "none";
        if (pet.getVaccineStatus() != null) {
            if (pet.getVaccineStatus() == 0)
                vaccine = "done";
            else if (pet.getVaccineStatus() == 1)
                vaccine = "doing";
        }
        item.put("vaccine", vaccine);

        item.put("neuter", pet.getSterilization() != null && pet.getSterilization() == 0 ? "yes" : "no");

        String deworm = "all";
        if (pet.getDeworming() != null) {
            if (pet.getDeworming() == 0)
                deworm = "in";
            else if (pet.getDeworming() == 1)
                deworm = "both";
            else if (pet.getDeworming() == 2)
                deworm = "out";
        }
        item.put("deworm", deworm);

        return item;
    }

    /**
     * 获取宠物详细信息（包含通知和注意事项）
     */
    @PostMapping("/petInfo")
    public AjaxResult getInfo(@RequestBody Map<String, Object> params) {
        Long id = params.get("id") != null ? Long.parseLong(params.get("id").toString()) : null;
        if (id == null) {
            return AjaxResult.error("宠物ID不能为空");
        }

        AppPet pet = appPetService.selectAppPetById(id);
        if (pet == null) {
            return AjaxResult.error("宠物不存在");
        }

        Map<String, Object> result = mapPetToDetail(pet);

        // 获取通知（id=1）
        AppConfig noticeConfig = appConfigService.selectAppConfigById(1);
        if (noticeConfig != null) {
            result.put("noticeText",
                    noticeConfig.getTitle() != null ? noticeConfig.getTitle() : noticeConfig.getContent());
        }

        // 获取注意事项（id=2）
        AppConfig precautionsConfig = appConfigService.selectAppConfigById(2);
        if (precautionsConfig != null) {
            result.put("precautions", precautionsConfig.getContent());
        }

        return success(result);
    }

    /**
     * 将后端宠物实体映射为详情页需要的数据结构
     */
    private Map<String, Object> mapPetToDetail(AppPet pet) {
        Map<String, Object> item = new HashMap<>();

        // 基础信息
        item.put("id", pet.getId());
        item.put("petIdText", String.valueOf(pet.getId()));
        item.put("petName", pet.getName());
        item.put("image", pet.getImage());

        // 多图片处理
        if (pet.getImages() != null && !pet.getImages().isEmpty()) {
            String[] imageArray = pet.getImages().split(",");
            List<String> imageList = new ArrayList<>();
            for (String img : imageArray) {
                if (img != null && !img.trim().isEmpty()) {
                    imageList.add(img.trim());
                }
            }
            item.put("images", imageList);
        } else {
            List<String> singleImage = new ArrayList<>();
            if (pet.getImage() != null) {
                singleImage.add(pet.getImage());
            }
            item.put("images", singleImage);
        }

        // 宠物类型映射
        String petTypeText = "其他";
        if (pet.getPetType() != null) {
            switch (pet.getPetType()) {
                case 0:
                    petTypeText = "猫猫";
                    break;
                case 1:
                    petTypeText = "狗狗";
                    break;
                case 2:
                    petTypeText = "小宠";
                    break;
            }
        }
        item.put("petType", petTypeText);

        // 状态
        String statusText = "等待领养";
        if (pet.getStatus() != null) {
            switch (pet.getStatus()) {
                case 0:
                    statusText = "等待领养";
                    break;
                case 1:
                    statusText = "已领养";
                    break;
                case 2:
                    statusText = "已下架";
                    break;
            }
        }
        item.put("status", statusText);

        // 描述
        item.put("desc", pet.getDescription());

        // 标签数组
        List<String> tags = new ArrayList<>();
        if (pet.getVaccineStatus() != null) {
            if (pet.getVaccineStatus() == 0)
                tags.add("已接种");
            else if (pet.getVaccineStatus() == 1)
                tags.add("接种中");
        }
        if (pet.getGender() != null) {
            if (pet.getGender() == 0)
                tags.add("男生");
            else if (pet.getGender() == 1)
                tags.add("女生");
        }
        if (pet.getSterilization() != null) {
            if (pet.getSterilization() == 0)
                tags.add("已绝育");
            else if (pet.getSterilization() == 1)
                tags.add("未绝育");
        }
        if (pet.getDeworming() != null) {
            if (pet.getDeworming() == 0)
                tags.add("内驱");
            else if (pet.getDeworming() == 1)
                tags.add("内外驱");
            else if (pet.getDeworming() == 2)
                tags.add("已外驱");
        }
        item.put("tags", tags);

        // 年龄描述
        String ageText = "";
        if (pet.getAgeStage() != null) {
            switch (pet.getAgeStage()) {
                case 0:
                    ageText = "幼年(0-6个月)";
                    break;
                case 1:
                    ageText = "青年(7个月-2岁)";
                    break;
                case 2:
                    ageText = "壮年(3-5岁)";
                    break;
                case 3:
                    ageText = "中年(6-10岁)";
                    break;
                case 4:
                    ageText = "老年(11岁+)";
                    break;
            }
        }
        item.put("age", ageText);

        // 性别文本
        String genderText = "";
        if (pet.getGender() != null) {
            genderText = pet.getGender() == 0 ? "男生" : "女生";
        }
        item.put("genderText", genderText);

        // 绝育文本
        String neuterText = "";
        if (pet.getSterilization() != null) {
            neuterText = pet.getSterilization() == 0 ? "是" : "否";
        }
        item.put("neuterText", neuterText);

        // 疫苗文本
        String vaccineText = "否";
        if (pet.getVaccineStatus() != null) {
            if (pet.getVaccineStatus() == 0)
                vaccineText = "是";
            else if (pet.getVaccineStatus() == 1)
                vaccineText = "接种中";
        }
        item.put("vaccineText", vaccineText);

        // 驱虫文本
        String dewormText = "否";
        if (pet.getDeworming() != null) {
            if (pet.getDeworming() == 0)
                dewormText = "内驱";
            else if (pet.getDeworming() == 1)
                dewormText = "内外驱";
            else if (pet.getDeworming() == 2)
                dewormText = "已外驱";
        }
        item.put("dewormText", dewormText);

        // 位置
        String location = "";
        if (pet.getCity() != null)
            location += pet.getCity();
        if (pet.getDistrict() != null)
            location += " " + pet.getDistrict();
        item.put("location", location);

        // 发布者信息
        item.put("publisherAvatar", pet.getPublisherAvatar() != null ? pet.getPublisherAvatar()
                : "https://cdn.uviewui.com/uview/album/2.jpg");
        item.put("publisherName", pet.getPublisherName());
        item.put("verified", pet.getPublisherRealname() != null && pet.getPublisherRealname() == 1);

        // 是否收藏（暂默认为0）
        item.put("isCollect", pet.getIsCollect() != null ? pet.getIsCollect() : 0);
        item.put("is_collect", pet.getIsCollect() != null ? pet.getIsCollect() : 0);

        return item;
    }

}