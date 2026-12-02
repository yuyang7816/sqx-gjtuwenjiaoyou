package com.sqx.modules.helpCenter.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.modules.helpCenter.entity.HelpWord;


public interface HelpWordService extends IService<HelpWord> {


    void saveBody(HelpWord helpWord);

    void updateBody(HelpWord helpWord);

    void deleteById(Long helpWordId);
}
