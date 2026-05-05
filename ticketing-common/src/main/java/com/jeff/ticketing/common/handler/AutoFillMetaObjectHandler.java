package com.jeff.ticketing.common.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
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
        // TODO: 從安全上下文取得當前用戶資訊
        // this.strictInsertFill(metaObject, "creatorId", Long.class, currentUserId);
        // this.strictInsertFill(metaObject, "creatorName", String.class, currentUserName);
        // this.strictInsertFill(metaObject, "updaterId", Long.class, currentUserId);
        // this.strictInsertFill(metaObject, "updaterName", String.class, currentUserName);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        // TODO: 從安全上下文取得當前用戶資訊
        // this.strictUpdateFill(metaObject, "updaterId", Long.class, currentUserId);
        // this.strictUpdateFill(metaObject, "updaterName", String.class, currentUserName);
    }
}
