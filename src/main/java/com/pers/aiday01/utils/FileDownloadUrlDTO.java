package com.pers.aiday01.utils;

import com.alibaba.fastjson.JSONObject;

/**
 * 文件下载地址查询接口响应实体
 */
public class FileDownloadUrlDTO {
    private String resultCode;
    private String resultMsg;
    private DataDTO data;

    public String getResultCode() {
        return resultCode;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public String getResultMsg() {
        return resultMsg;
    }

    public void setResultMsg(String resultMsg) {
        this.resultMsg = resultMsg;
    }

    public DataDTO getData() {
        return data;
    }

    public void setData(DataDTO data) {
        this.data = data;
    }

    public static class DataDTO {
        private String ossUrl;
        private JSONObject attachmentInfo;

        public String getOssUrl() {
            return ossUrl;
        }

        public void setOssUrl(String ossUrl) {
            this.ossUrl = ossUrl;
        }

        public JSONObject getAttachmentInfo() {
            return attachmentInfo;
        }

        public void setAttachmentInfo(JSONObject attachmentInfo) {
            this.attachmentInfo = attachmentInfo;
        }
    }
}