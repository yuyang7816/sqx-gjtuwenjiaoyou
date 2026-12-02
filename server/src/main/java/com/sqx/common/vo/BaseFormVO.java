package com.sqx.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/12 13:16
 */
@ApiModel("基础查询实体类")
@Data
public class BaseFormVO {
    @ApiModelProperty("页码")
    private Integer pageNum;
    @ApiModelProperty("每页数量")
    private Integer pageSize;
    @ApiModelProperty("开始时间")
    private String startTime;
    @ApiModelProperty("结束时间")
    private String endTime;
    private Long userId;
}

