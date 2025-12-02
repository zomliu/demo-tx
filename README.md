> 设计文档
> - [交易系统设计](https://ai.feishu.cn/docx/S9ksdIxMTotRwVxn4ZHcjItFn5f?from=from_copylink)
> - [事件选择系统设计](https://ai.feishu.cn/docx/WfdZd58lCoeMhNx0Wg9cg0hOnAf?from=from_copylink)

# 技术选型
- JDK 17
- MySQL 8.x
- SpringBoot 3.3.x
- Mybatis-Plus 3.5.x
- Redis 8.x

# 代码结构
```
/-
  - launcher     # Springboot 启动模块, 包括 controller 入口
  - transaction  # 账户注册查看功能, 转账核心逻辑
  - event        # 事件选择系统核心逻辑
  - model        # DB 实体模块
  - common       # 工具类模块
  - sql          # SQL 语句文件
```