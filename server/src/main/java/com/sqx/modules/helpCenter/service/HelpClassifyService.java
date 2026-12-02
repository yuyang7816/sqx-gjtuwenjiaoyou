package com.sqx.modules.helpCenter.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.modules.helpCenter.entity.HelpClassify;


public interface HelpClassifyService extends IService<HelpClassify> {

    void saveBody(HelpClassify helpClassify);

    void updateBody(HelpClassify helpClassify);

    void deleteById(Long helpClassifyId);
}
