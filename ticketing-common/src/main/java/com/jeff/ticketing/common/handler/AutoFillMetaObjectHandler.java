package com.jeff.ticketing.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.jeff.ticketing.common.context.UserContext;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AutoFillMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);

        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        if (userId != null) {
            this.strictInsertFill(metaObject, "creatorId", Long.class, userId);
            this.strictInsertFill(metaObject, "updaterId", Long.class, userId);
        }
        if (username != null) {
            this.strictInsertFill(metaObject, "creatorName", String.class, username);
            this.strictInsertFill(metaObject, "updaterName", String.class, username);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());

        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        if (userId != null) {
            this.strictUpdateFill(metaObject, "updaterId", Long.class, userId);
        }
        if (username != null) {
            this.strictUpdateFill(metaObject, "updaterName", String.class, username);
        }
    }
}
