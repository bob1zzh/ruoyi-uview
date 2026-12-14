package com.ruoyi.app.domain;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 宠物列表 app_pet
 *
 * @author ruoyi
 */
public class AppPet extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 宠物ID */
    private Long id;

    /** 宠物名称 */
    private String name;

    /** 宠物类型（0猫猫，1狗狗，2小宠，3其他） */
    private Integer petType;

    /** 性别（0男生，1女生） */
    private Integer gender;

    /** 年龄阶段（0幼年，1青年，2壮年，3中年，4老年） */
    private Integer ageStage;

    /** 疫苗状态（0已接种，1接种中，2未接种） */
    private Integer vaccineStatus;

    /** 绝育状态（0已绝育，1未绝育） */
    private Integer sterilization;

    /** 驱虫状态（0内驱，1以内驱，2已外驱） */
    private Integer deworming;

    /** 城市 */
    private String city;

    /** 区域 */
    private String district;

    /** 描述 */
    private String description;

    /** 图片URL */
    private String image;

    /** 多图片URL，逗号分隔 */
    private String images;

    /** 发布者头像 */
    private String publisherAvatar;

    /** 状态（0等待领养，1已领养，2下架） */
    private Integer status;

    /** 发布者ID */
    private Long publisherId;

    /** 发布者名称 */
    private String publisherName;

    /** 发布者是否已实名（0未实名，1已实名） */
    private Integer publisherRealname;

    /** 是否收藏（非数据库字段） */
    private Integer isCollect;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPetType() {
        return petType;
    }

    public void setPetType(Integer petType) {
        this.petType = petType;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAgeStage() {
        return ageStage;
    }

    public void setAgeStage(Integer ageStage) {
        this.ageStage = ageStage;
    }

    public Integer getVaccineStatus() {
        return vaccineStatus;
    }

    public void setVaccineStatus(Integer vaccineStatus) {
        this.vaccineStatus = vaccineStatus;
    }

    public Integer getSterilization() {
        return sterilization;
    }

    public void setSterilization(Integer sterilization) {
        this.sterilization = sterilization;
    }

    public Integer getDeworming() {
        return deworming;
    }

    public void setDeworming(Integer deworming) {
        this.deworming = deworming;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getPublisherAvatar() {
        return publisherAvatar;
    }

    public void setPublisherAvatar(String publisherAvatar) {
        this.publisherAvatar = publisherAvatar;
    }

    public Integer getIsCollect() {
        return isCollect;
    }

    public void setIsCollect(Integer isCollect) {
        this.isCollect = isCollect;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public Integer getPublisherRealname() {
        return publisherRealname;
    }

    public void setPublisherRealname(Integer publisherRealname) {
        this.publisherRealname = publisherRealname;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "AppPet{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", petType=" + petType +
                ", gender=" + gender +
                ", ageStage=" + ageStage +
                ", vaccineStatus=" + vaccineStatus +
                ", sterilization=" + sterilization +
                ", deworming=" + deworming +
                ", city='" + city + '\'' +
                ", district='" + district + '\'' +
                ", description='" + description + '\'' +
                ", image='" + image + '\'' +
                ", images='" + images + '\'' +
                ", publisherAvatar='" + publisherAvatar + '\'' +
                ", status=" + status +
                ", publisherId=" + publisherId +
                ", publisherName='" + publisherName + '\'' +
                ", publisherRealname=" + publisherRealname +
                ", isCollect=" + isCollect +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}