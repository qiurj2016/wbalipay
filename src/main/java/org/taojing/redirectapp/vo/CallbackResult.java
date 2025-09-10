package org.taojing.redirectapp.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CallbackResult {
    private boolean success;
    private String message;
    // 可选：成功后跳转的URL
    private String redirectUrl;

    public CallbackResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
