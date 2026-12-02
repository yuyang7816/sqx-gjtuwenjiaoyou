package com.sqx.modules.app.form;

import com.sqx.common.vo.BaseFormVO;
import lombok.Data;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/12 13:18
 */
@Data
public class RechargeFromVO extends BaseFormVO {
    private String userName;
    private String phone;
    private Integer type;
}
