package org.leon.account.event.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("event_vote_record")
public class EventVoteRecord {

    /**
     * record_id BIGINT PRIMARY KEY AUTO_INCREMENT
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    /**
     * event_id BIGINT NOT NULL
     */
    private Long eventId;

    /**
     * option_id BIGINT NOT NULL
     */
    private Long optionId;

    /**
     * user_id BIGINT DEFAULT NULL -- 匿名投票可为空
     */
    private Long userId;

    /**
     * amount INT DEFAULT 1 COMMENT '投票的权重，1=普通投票'
     */
    private Integer amount = 1;

    /**
     * created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}