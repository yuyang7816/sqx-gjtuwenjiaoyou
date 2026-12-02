package com.sqx.modules.utils.typeHandler;

import com.alibaba.fastjson.TypeReference;

import java.util.List;

/**
 *mysql存取时<List<AreaVo>自动转换。无需转义
 */
public class AreaVoTypeHandler extends ListTypeHandler<AreaVo> {

    @Override
    protected TypeReference<List<AreaVo>> specificType() {
        return new TypeReference<List<AreaVo>>() {
        };
    }
}
