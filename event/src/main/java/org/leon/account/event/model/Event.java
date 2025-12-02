package org.leon.account.event.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("event")
public class Event {

    /**
     * event_id BIGINT PRIMARY KEY AUTO_INCREMENT
     */
    @TableId(value = "event_id", type = IdType.AUTO)
    private Long eventId;

    /**
     * title VARCHAR(255) NOT NULL
     */
    private String title;

    /**
     * description VARCHAR(1000)
     */
    private String description;

    /**
     * status TINYINT NOT NULL DEFAULT 1 COMMENT '1=未开始, 2=进行中, 3=结束'
     */
    private Integer status = 1; // 使用 Integer 保留原始值，便于业务判断

    /**
     * start_time TIMESTAMP COMMENT 'Event 开始时间'
     */
    private LocalDateTime startTime;

    /**
     * end_time TIMESTAMP COMMENT 'Event 截至时间'
     */
    private LocalDateTime endTime;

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