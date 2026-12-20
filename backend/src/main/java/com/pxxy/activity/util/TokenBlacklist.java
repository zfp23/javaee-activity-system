package com.pxxy.activity.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单（内存实现）
 * <p>
 * 注销登录时将 Token 加入黑名单并记录其过期时间，
 * 认证拦截器校验时拒绝黑名单中的 Token，实现注销后旧 Token 立即失效。
 *
 * @author pxxy
 */
@Slf4j
@Component
public class TokenBlacklist {

    /** token -> 过期时间戳（毫秒） */
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    /**
     * 将 Token 加入黑名单
     *
     * @param token    Token 字符串
     * @param expireAt Token 过期时间戳（毫秒）
     */
    public void add(String token, long expireAt) {
        cleanup();
        blacklist.put(token, expireAt);
        log.info("Token 已加入黑名单，当前黑名单数量：{}", blacklist.size());
    }

    /**
     * 判断 Token 是否已被列入黑名单（过期条目自动清理）
     */
    public boolean contains(String token) {
        Long expireAt = blacklist.get(token);
        if (expireAt == null) {
            return false;
        }
        if (expireAt <= System.currentTimeMillis()) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }

    /** 清理已过期的黑名单条目 */
    private void cleanup() {
        long now = System.currentTimeMillis();
        blacklist.entrySet().removeIf(entry -> entry.getValue() <= now);
    }
}
