package com.sqx.modules.talk.dao;


import com.sqx.modules.talk.entity.GoodComment;
import com.sqx.modules.talk.entity.GoodTalk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GoodCommentRepository extends JpaRepository<GoodComment, Long> {

    @Query(value = "select * from good_comment where comment_id=:commentId and user_id=:userId",nativeQuery = true)
    GoodComment selectGoodCommentCountByCommentIdAndUserId(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Query(value = "select count(*) from good_comment where comment_id in (select comment_id from comment where user_id=:userId)",nativeQuery = true)
    Integer selectGoodCommentCountByCommentUserId(Long userId);
}
