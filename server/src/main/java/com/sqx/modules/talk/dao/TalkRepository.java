package com.sqx.modules.talk.dao;

import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.entity.dto.TalkDTO;
import org.apache.ibatis.annotations.ResultType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public interface TalkRepository extends JpaRepository<Talk, Long> {

    @Query(value = "select t.talk_id as talkId,t.status,u.user_name as nickName,u.avatar as imageUrl," +
            "t.create_time as createTime,t.content,t.img,t.share_num as shareNum,t.user_id as userId," +
            "(select count(*) from comment c where c.talk_id=t.talk_id) as commentCount," +
            "(select count(*) from talk_reward c where c.talk_id=t.talk_id and c.user_id=:byUserId) as rewardByUserCount," +
            "(select count(*) from talk_reward c where c.talk_id=t.talk_id) as rewardCount," +
            "(select count(*) from comment c where c.talk_id=t.talk_id and c.user_id=:byUserId) as commentByUserCount," +
            "(select count(*) from good_talk c where c.talk_id=t.talk_id and c.user_id=:byUserId) as goodTalkByUserCount, " +
            "(select ifnull(sum(content),0) from message_info c where c.platform_id=t.talk_id and c.state=120) as browseCount, " +
            "(select count(*) from good_talk c where c.talk_id=t.talk_id) as goodTalkCount " +
            "from talk t " +
            "left join tb_user u on u.user_id=t.user_id " +
            "where u.user_id is not null and  if(:followUserId!=0,u.user_id in (select by_user_id from attention where user_id=:followUserId),1=1) " +
            "and if(:userId!=0, t.user_id not in (select by_user_id from blacklist where user_id=:userId) and t.user_id not in (select user_id from blacklist where by_user_id=:userId),1=1)"+
            "and if(:userId!=0,t.user_id=:userId,1=1) and t.status=:status order by t.create_time desc ",
            countQuery = "select count(*) from talk t " +
                    "left join tb_user u on u.user_id=t.user_id " +
                    "where u.user_id is not null and  if(:followUserId!=0,u.user_id in (select by_user_id from attention where user_id=:followUserId),1=1) " +
                    "and if(:userId!=0, t.user_id not in (select by_user_id from blacklist where user_id=:userId) and t.user_id not in (select user_id from blacklist where by_user_id=:userId),1=1)"+
                    "and if(:userId!=0,t.user_id=:userId,1=1) and t.status=:status  order by t.create_time desc ",nativeQuery = true)
    Page<Map<String,Object>> selectTalkPage(Pageable pageable, @Param("status") Integer status, @Param("userId") Long userId, @Param("byUserId") Long byUserId, @Param("followUserId") Long followUserId);

    @Query(value = "select t.talk_id as talkId,t.status,u.user_name as nickName,u.avatar as imageUrl,t.audit_content as auditContent," +
            "t.create_time as createTime,t.content,t.img,t.video_url as videoUrl,t.share_num as shareNum,t.user_id as userId," +
            "u.sex,u.consortia_id as consortiaId,t.address,t.longitude,t.latitude,u.age," +
            "(select count(*) from comment c where c.talk_id=t.talk_id  and c.is_delete is null) as commentCount,t.activity_id as activityId," +
            "(select count(*) from talk_reward c where c.talk_id=t.talk_id and c.user_id=:byUserId) as rewardByUserCount," +
            "(select count(*) from talk_reward c where c.talk_id=t.talk_id) as rewardCount," +
            "(select count(*) from comment c where c.talk_id=t.talk_id and c.user_id=:byUserId and c.is_delete is null) as commentByUserCount," +
            "(select count(*) from good_talk c where c.talk_id=t.talk_id and c.user_id=:byUserId) as goodTalkByUserCount, " +
            "(select ifnull(sum(content),0) from message_info c where c.platform_id=t.talk_id and c.state=120) as browseCount, " +
            "(select count(*) from user_follow c where c.follow_user_id=t.user_id and c.user_id=:byUserId) as followCount, " +
            "(select count(*)+ifnull(t.good_num,0) from good_talk c where c.talk_id=t.talk_id) as goodTalkCount,"+
            "(6371000 * acos( cos(radians(t.latitude)) * cos(radians(:latitude)) * cos(radians(:longitude) - radians(t.longitude)) + sin(radians(t.latitude)) * sin(radians(:latitude)) )) AS distance, "+
            "(select count(*) from good_talk c where c.talk_id=t.talk_id) as goodCount " +
            "from talk t " +
            "left join tb_user u on u.user_id=t.user_id  " +
            "where if(:talkId!=0,t.talk_id=:talkId,1=1) " +
            "and if(:userId!=0,t.user_id=:userId,1=1) and if(:status!=0,t.status=:status,1=1) order by t.create_time desc ",
            nativeQuery = true)
    Map<String,Object> selectTalkByTalkId(@Param("talkId") Long talkId, @Param("status") Integer status, @Param("userId") Long userId,
                                          @Param("byUserId") Long byUserId,@Param("longitude") String longitude,@Param("latitude") String latitude);



    @Transactional
    @Modifying
    @Query(value = "update talk set share_num=share_num+1 where talk_id=:talkId",nativeQuery = true)
    int updateAddShareNum(@Param("talkId") Long talkId);


    @Transactional
    @Modifying
    @Query(value = "update talk set status=3 where user_id=:userId",nativeQuery = true)
    int updateTalkStatusByUserId(@Param("userId") Long userId);



    @Transactional
    @Modifying
    @Query(value = "update talk set popular_value=:value where talk_id=:talkId",nativeQuery = true)
    int editTalkPopu(@Param("talkId") Long talkId,@Param("value")Integer value);


    @Query(nativeQuery = true,value = "SELECT " +
            "ifnull((SELECT count(*) from talk where create_time between :startTime and :endTime),0) as totalCount," +
            "ifnull((SELECT count(*) from talk where `status`='1' and create_time between :startTime and :endTime),0) as auditIng," +
            "ifnull((SELECT count(*) from talk where `status`='2' and create_time between :startTime and :endTime),0) as auditEd," +
            "ifnull((SELECT count(*) from talk where `status`='3' and create_time between :startTime and :endTime),0) as auditOut")
    Map<String, Object> queryTalkMap(@Param("startTime")String startTime,@Param("endTime")String endTime);


    @Query(nativeQuery = true,value = "SELECT " +
            "talk_id as talkId," +
            "content," +
            "create_time as createTime," +
            "is_auto_comment as isAutoCommont, " +
            "is_auto_good as isAutoGood, " +
            "is_auto_view as isAutoView, " +
            "auto_comment_count as autoCommentCount, " +
            "auto_comment_time as autoCommentTime, " +
            "next_comment_interval as nextCommentInterval " +
            "from talk where create_time between :startTime and :endTime and `status`='2' ")
    List<Map<String, Object>> queryTalkForCommnet(@Param("startTime")String startTime,@Param("endTime")String endTime);


    @Query(nativeQuery = true,value = "SELECT " +
            "talk_id as talkId," +
            "content," +
            "create_time as createTime," +
            "is_auto_comment as isAutoCommont, " +
            "is_auto_good as isAutoGood, " +
            "is_auto_view as isAutoView, " +
            "auto_comment_count as autoCommentCount, " +
            "auto_comment_time as autoCommentTime, " +
            "next_comment_interval as nextCommentInterval " +
            "from talk where `status`='2' and auto_comment_count is not null and auto_comment_count != is_auto_comment ")
    List<Map<String, Object>> randomCommnet();

    @Transactional
    @Modifying
    @Query(nativeQuery = true,value = "update talk set is_auto_comment='1' where talk_id=:talkId ")
    int updateAutoComment(@Param("talkId")Integer talkId);


    @Transactional
    @Modifying
    @Query(nativeQuery = true,value = "update talk set is_auto_comment=:isAutoComment, auto_comment_time =:autoCommentTime, next_comment_interval=:nextCommentInterval where talk_id=:talkId ")
    int updateAutoCommentCount(@Param("talkId")Integer talkId,@Param("isAutoComment")Integer isAutoComment,@Param("autoCommentTime")String autoCommentTime,@Param("nextCommentInterval")Integer nextCommentInterval);
    @Transactional
    @Modifying
    @Query(nativeQuery = true,value = "update talk set is_auto_good=:isAutoGoods,good_num=:goodNum where talk_id=:talkId ")
    int updateTalkGoodNum(@Param("talkId")Long talkId,@Param("isAutoGoods")Integer isAutoGoods,@Param("goodNum")Integer goodNum);


    @Transactional
    @Modifying
    @Query(nativeQuery = true,value = "update talk set is_auto_view=:isAutoView,virtual_view_count=:viewCount where talk_id=:talkId ")
    int updateTalkViewCount(@Param("talkId")Long talkId,@Param("isAutoView")Integer isAutoView,@Param("viewCount")Integer viewCount);

    @Transactional
    @Modifying
    @Query(nativeQuery = true,value = "update talk set group_plan_id=:circleId where talk_id=:talkId ")
    int setTaliCircleId(@Param("talkId")Integer talkId,@Param("circleId")Integer circleId);
}
