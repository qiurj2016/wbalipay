package org.taojing.redirectapp.vo;

import lombok.Data;

@Data
public class CallbackRequest {
    private String code;
    private String state;

    // 可选：如果有错误信息
    private String error;
    private String errorDescription;
}
