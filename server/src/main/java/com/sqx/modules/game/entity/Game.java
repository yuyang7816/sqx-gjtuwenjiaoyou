package com.sqx.modules.game.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@ApiModel("组局分类")
public class Game implements Serializable {
    @ApiModelProperty("id")
    @TableId(type = IdType.AUTO)
    private Long id;
    @ApiModelProperty("组局名称")
    @TableField("game_name")
    private String gameName;
    @ApiModelProperty("0启用1删除")
    @TableField("status")
    private Long status;
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private String createTime;
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private String updateTime;
    @ApiModelProperty("组局图片")
    @TableField("game_img")
    private String  gameImg;
    private Integer gameType;
    private Integer sort;
    @ApiModelProperty("组局规则")
    private String gameDetails;
    /**
     * 组局类型 1组局 2活动
     */
    private Integer activityType;
    private String titleImg;
    private String contentImg;
}
