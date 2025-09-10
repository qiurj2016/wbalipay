package org.taojing.redirectapp.service;

import org.taojing.redirectapp.vo.WeiboToken;

public interface TokenStorageService {
    /**
     * 保存token信息
     * @param userId 用户标识
     * @param token token信息
     */
    void saveToken(String userId, WeiboToken token);

    /**
     * 获取token信息
     * @param userId 用户标识
     * @return token信息，如果不存在返回null
     */
    WeiboToken getToken(String userId);

    /**
     * 删除token信息
     * @param userId 用户标识
     */
    void removeToken(String userId);
}
