package com.sqx.modules.talk.dao;


import com.sqx.modules.talk.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query(value = "select c.content,ifnull(u.user_name,'神秘用户') as nickName,u.avatar as imageUrl,c.create_time as createTime," +
            "c.comment_id as commentId,u.user_id as userId,c.good_num as goodNum,u.province,c.content_img as contentImg,c.is_recommend as isRecommend," +
            "(select count(*) from good_comment cc where cc.comment_id=c.comment_id) as goodCount,c.user_id_str as userIdStr,  " +
            "(select count(*)+ifnull(c.good_num,0) from good_comment cc where cc.comment_id=c.comment_id) as goodCounts,  " +
            "(select count(*) from good_comment cc where cc.comment_id=c.comment_id and cc.user_id=:byUserId) as goodUserCounts,  " +
            "(select count(*) from comment cc where cc.parent_id=c.comment_id) as counts  " +
            "from comment c " +
            "left join tb_user u on u.user_id=c.user_id " +
            "where parent_id=0 and is_delete is null and  if(:userId!=0,c.user_id=:userId,1=1) " +
            "and if(:talkId!=0,c.talk_id=:talkId,1=1) order by counts desc,c.is_recommend=1 desc,goodCounts desc,c.create_time asc ",
            countQuery = "select count(*) from comment c " +
                    "left join tb_user u on u.user_id=c.user_id " +
                    "where parent_id=0 and is_delete is null  and  if(:userId!=0,c.user_id=:userId,1=1) " +
                    "and if(:talkId!=0,c.talk_id=:talkId,1=1) ",
            nativeQuery = true)
    Page<Map<String,Object>> selectCommentPage(Pageable pageable, @Param("userId") Long userId,@Param("talkId") Long talkId,@Param("byUserId") Long byUserId);


    @Query(value = "select c.content,ifnull(u1.user_name,'神秘用户') as nickName,u1.avatar as imageUrl,u1.user_id as userId,u1.province,c.is_recommend as isRecommend," +
            "(select count(*)+ifnull(c.good_num,0) from good_comment cc where cc.comment_id=c.comment_id) as goodCounts,c.content_img as contentImg,  " +
            "(select count(*) from good_comment cc where cc.comment_id=c.comment_id and cc.user_id=:byUserId) as goodUserCounts,  " +
            "(select count(*) from good_comment cc where cc.comment_id=c.comment_id) as goodCount,c.good_num as goodNum,c.user_id_str as userIdStr,  " +
            "u2.user_name as byNickName,u2.avatar as byImageUrl,u2.user_id as byUserId,c.create_time as createTime,c.comment_id as commentId  " +
            "from comment c " +
            "left join tb_user u1 on u1.user_id=c.user_id " +
            "left join tb_user u2 on u2.user_id=c.by_user_id " +
            "where parent_id=:parentId and is_delete is null and  if(:userId!=0,c.user_id=:userId,1=1) " +
            "and if(:talkId!=0,c.talk_id=:talkId,1=1) order by c.is_recommend=1 desc,goodCounts desc,c.create_time asc ",
            nativeQuery = true)
    Page<Map<String,Object>> selectCommentParentIdPage(Pageable pageable,@Param("userId") Long userId,@Param("talkId") Long talkId,@Param("parentId") Long parentId,@Param("byUserId") Long byUserId);

    @Transactional
    @Modifying
    @Query(value = "update comment set is_delete=1 where parent_id=:parentId",nativeQuery = true)
    Integer deleteCommentByParentId(Long parentId);

}
