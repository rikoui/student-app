package com.pers.aiday01.common.result;

/**
 * 统一返回状态码枚举
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    NOT_FOUND(404, "资源不存在"),
    SERVER_ERROR(500, "服务器内部错误"),

    STUDENT_NOT_FOUND(1001, "学生不存在"),
    INVALID_SCORE_CHANGE(1002, "加减分分值不能为0"),
    DUPLICATE_STUDENT(1003, "同班级已存在该学生");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
