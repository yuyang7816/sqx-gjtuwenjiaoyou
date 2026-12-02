package com.sqx.modules.banArea.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.utils.WMPoint;
import com.sqx.modules.utils.typeHandler.DataWMPointTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author wuChang
 * @since 2023-08-28
 */
@Getter
@Setter
@TableName(value = "ban_area",autoResultMap = true)
@ApiModel(value = "BanArea对象", description = "屏蔽区域表")
public class BanArea implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("区域id")
    @TableId(value = "area_id", type = IdType.AUTO)
    private Long areaId;

    @ApiModelProperty("区域坐标点")
    @TableField(typeHandler = DataWMPointTypeHandler.class)
    private List<WMPoint> points;

    @ApiModelProperty("是否启用 0否 1是")
    private Integer isEnable;

    @ApiModelProperty("组局地点名称")
    @TableField(condition = SqlCondition.LIKE)
    private String addressName;

    /**
     * 组局省
     */
    private String province;

    /**
     * 组局市
     */
    private String city;

    /**
     * 组局区
     */
    private String district;

    /**
     * 组局详细地址
     */
    @TableField(condition = SqlCondition.LIKE)
    private String address;

    /**
     * 组局经度
     */
    private String longitude;

    /**
     * 组局纬度
     */
    private String latitude;

    @ApiModelProperty("备注")
    @TableField(condition = SqlCondition.LIKE)
    private String remarks;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 保护地址人
     */
    private String protectUserIds;

    private String createTime;

    @TableField(exist = false)
    private List<UserEntity> userEntityList;

}
