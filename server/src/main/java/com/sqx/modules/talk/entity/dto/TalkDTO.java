package com.sqx.modules.talk.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/5/31 14:41
 */
@Data
public class TalkDTO {

    private Long talkId;
    private String content;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
