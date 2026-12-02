package com.sqx.modules.comment.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.comment.entity.VirtualComment;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VirtualCommentDao extends BaseMapper<VirtualComment> {



}
