package com.sqx.modules.utils.typeHandler;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class AreaVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 城市名
     */
    @ApiModelProperty("城市名")
    private String label;
    /**
     * 编码
     */
    @ApiModelProperty("编码")
    private String value;
}
