package com.sqx.modules.utils.typeHandler;

import com.alibaba.fastjson.TypeReference;
import com.sqx.modules.utils.WMPoint;

import java.util.List;

/**
 *mysql存取时<List<WMPoint>自动转换。无需转义
 */
public class DataWMPointTypeHandler extends ListTypeHandler<WMPoint> {

    @Override
    protected TypeReference<List<WMPoint>> specificType() {
        return new TypeReference<List<WMPoint>>() {
        };
    }
}
