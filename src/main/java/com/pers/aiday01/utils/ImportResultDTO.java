package com.pers.aiday01.utils;

import com.alibaba.fastjson.JSONObject;

/**
 * 数据导入接口响应实体
 */
public class ImportResultDTO {
    /** 处理ID */
    private String processId;
    /** 模板编码 */
    private String templateCode;
    /** 附件ID */
    private Long attachmentId;
    /** 耗时 */
    private String duration;
    /** 成功导入条数 */
    private Integer successCount;
    /** 失败条数 */
    private Integer failureCount;
    /** 状态 errors/success */
    private String status;
    /** 响应数据对象 */
    private JSONObject response;
    /** 返回文件名 */
    private String attachmentFileName;
    /** 返回文件大小 */
    private String attachmentFileSize;

    public ImportResultDTO() {
    }

    // Getter & Setter
    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public Long getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Long attachmentId) {
        this.attachmentId = attachmentId;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    public Integer getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public JSONObject getResponse() {
        return response;
    }

    public void setResponse(JSONObject response) {
        this.response = response;
    }

    public String getAttachmentFileName() {
        return attachmentFileName;
    }

    public void setAttachmentFileName(String attachmentFileName) {
        this.attachmentFileName = attachmentFileName;
    }

    public String getAttachmentFileSize() {
        return attachmentFileSize;
    }

    public void setAttachmentFileSize(String attachmentFileSize) {
        this.attachmentFileSize = attachmentFileSize;
    }

    @Override
    public String toString() {
        return "ImportResultDTO{" +
                "processId='" + processId + '\'' +
                ", templateCode='" + templateCode + '\'' +
                ", attachmentId=" + attachmentId +
                ", duration='" + duration + '\'' +
                ", successCount=" + successCount +
                ", failureCount=" + failureCount +
                ", status='" + status + '\'' +
                ", attachmentFileName='" + attachmentFileName + '\'' +
                ", attachmentFileSize='" + attachmentFileSize + '\'' +
                '}';
    }
}
