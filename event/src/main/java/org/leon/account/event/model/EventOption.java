package org.leon.account.event.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("event_option")
public class EventOption {

    /**
     * option_id BIGINT PRIMARY KEY AUTO_INCREMENT
     */
    @TableId(value = "option_id", type = IdType.AUTO)
    private Long optionId;

    /**
     * event_id BIGINT NOT NULL
     */
    private Long eventId;

    /**
     * option_text VARCHAR(255) NOT NULL
     */
    private String optionText;

    /**
     * display_order INT DEFAULT 0
     */
    private Integer displayOrder = 0;

    /**
     * is_active TINYINT DEFAULT 1 COMMENT '1=有效,0=禁用'
     */
    private Boolean isActive = true; // MyBatis-Plus 自动将 TINYINT(1) 映射为 Boolean

    /**
     * created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
