package com.sqx.modules.talk.dao;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.modules.talk.entity.GoodTalk;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface GoodTalkRepository extends JpaRepository<GoodTalk, Long> {

    @Query(value = "select * from good_talk where talk_id=:talkId and user_id=:userId",nativeQuery = true)
    GoodTalk selectGoodTalkCountByTalkIdAndUserId(@Param("talkId") Long talkId, @Param("userId") Long userId);

    @Query(value = "select count(*) from good_talk where talk_id in (select talk_id from talk where user_id=:userId)",nativeQuery = true)
    Integer selectGoodTalkCountByTalkUserId(Long userId);

    @Query(value = "select g.good_talk_id as goodTalkId,g.user_id as userId,g.create_time as createTime,u.user_name as userName,u.avatar from good_talk g " +
            "left join tb_user u on u.user_id=g.user_id " +
            "where g.talk_id=:talkId order by g.create_time desc ",
            countQuery = "select count(*) from good_talk where talk_id=:talkId",nativeQuery = true)
    Page<Map<String,Object>> selectGoodTalkCountByTalkIdList(Pageable pageable, @Param("talkId") Long talkId);


}
