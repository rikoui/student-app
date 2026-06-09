package com.pers.aiday01.utils;

import com.alibaba.fastjson.JSON;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 数据导入工具类（FastJSON 版本）
 * 独立方法：数据导入、查询文件路径、查询数据量、文件下载
 */
public class DataImportUtil {
    // 接口地址常量
    private static final String IMPORT_API_URL = "https://data/import";
    private static final String FILE_PATH_API_URL = "https://data/getDownloadInfo";
    private static final String COUNT_API_URL = "https://data/queryCount";

    // 超时配置 毫秒
    private static final int CONNECT_TIMEOUT = 30000;
    private static final int SOCKET_TIMEOUT = 60000;

    // 认证Cookie
    private final Map<String, String> cookieMap;
    // 业务配置参数
    private final String templateCode;
    private final String erpOuId;
    private final String exportOrgId;
    private final String exportOrgName;
    private final String downloadFolder;

    /**
     * 构造器初始化配置
     */
    public DataImportUtil(Map<String, String> cookieMap, String templateCode, String erpOuId,
            String exportOrgId, String exportOrgName, String downloadFolder) {
        this.cookieMap = cookieMap;
        this.templateCode = templateCode;
        this.erpOuId = erpOuId;
        this.exportOrgId = exportOrgId;
        this.exportOrgName = exportOrgName;
        this.downloadFolder = downloadFolder;

        // 自动创建下载目录
        File dir = new File(downloadFolder);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("创建下载目录失败: " + downloadFolder);
        }
    }

    // ====================== 1. 数据导入（返回 ImportResultDTO 对象）======================
    public ImportResultDTO importData(File excelFile) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(IMPORT_API_URL);
            // 超时设置
            RequestConfig config = RequestConfig.custom()
                    .setConnectTimeout(CONNECT_TIMEOUT)
                    .setSocketTimeout(SOCKET_TIMEOUT)
                    .build();
            httpPost.setConfig(config);
            // 设置Cookie
            httpPost.setHeader("Cookie", buildCookieHeader());

            // 构造 multipart/form-data 请求体
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addBinaryBody("file", excelFile, ContentType.DEFAULT_BINARY, excelFile.getName());
            builder.addTextBody("templateCode", templateCode, ContentType.TEXT_PLAIN);

            // 构造扩展参数 JSON 字符串
            String extendParams = String.format(
                    "{\"erpOuId\":\"%s\",\"exportOrgId\":\"%s\",\"exportOrgName\":\"%s\"}",
                    erpOuId, exportOrgId, exportOrgName);
            builder.addTextBody("extendParams", extendParams, ContentType.TEXT_PLAIN);

            httpPost.setEntity(builder.build());

            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity entity = response.getEntity();
                if (entity == null) {
                    throw new IOException("导入接口响应体为空");
                }
                String respJson = EntityUtils.toString(entity, StandardCharsets.UTF_8);
                // FastJSON 反序列化为实体对象
                return JSON.parseObject(respJson, ImportResultDTO.class);
            }
        }
    }

    // ====================== 2. 查询文件下载地址 ======================
    /**
     * 2. 查询文件下载地址接口 -> 直接返回 ossUrl
     * 
     * @param fileName 文件名
     * @return 可直接下载的OSS链接
     * @throws IOException 网络异常、解析异常、结果异常
     */
    public String queryFileDownloadUrl(String fileName) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(FILE_PATH_API_URL);
            RequestConfig config = RequestConfig.custom()
                    .setConnectTimeout(CONNECT_TIMEOUT)
                    .setSocketTimeout(SOCKET_TIMEOUT)
                    .build();
            httpPost.setConfig(config);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Cookie", buildCookieHeader());

            String body = String.format("{\"fileName\":\"%s\"}", fileName);
            StringEntity entity = new StringEntity(body, StandardCharsets.UTF_8);
            httpPost.setEntity(entity);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity respEntity = response.getEntity();
                if (respEntity == null) {
                    throw new IOException("文件路径查询接口响应体为空");
                }
                String respJson = EntityUtils.toString(respEntity, StandardCharsets.UTF_8);
                // FastJSON 解析响应
                FileDownloadUrlDTO dto = JSON.parseObject(respJson, FileDownloadUrlDTO.class);

                // 校验业务状态码（示例：ISC-000 代表成功）
                if (!"ISC-000".equals(dto.getResultCode())) {
                    throw new IOException("查询文件地址失败，错误码：" + dto.getResultCode() + "，错误信息：" + dto.getResultMsg());
                }
                if (dto.getData() == null || dto.getData().getOssUrl() == null
                        || "".equals(dto.getData().getOssUrl())) {
                    throw new IOException("未获取到有效的文件下载地址");
                }
                // 直接返回 ossUrl
                return dto.getData().getOssUrl();
            }
        }
    }

    // ====================== 3. 查询数据量 ======================
    public String queryDataCount(String erpOuId) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(COUNT_API_URL);
            RequestConfig config = RequestConfig.custom()
                    .setConnectTimeout(CONNECT_TIMEOUT)
                    .setSocketTimeout(SOCKET_TIMEOUT)
                    .build();
            httpPost.setConfig(config);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Cookie", buildCookieHeader());

            String body = String.format("{\"erpOuId\":\"%s\"}", erpOuId);
            StringEntity entity = new StringEntity(body, StandardCharsets.UTF_8);
            httpPost.setEntity(entity);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                HttpEntity respEntity = response.getEntity();
                if (respEntity == null) {
                    throw new IOException("数据量查询接口响应体为空");
                }
                return EntityUtils.toString(respEntity, StandardCharsets.UTF_8);
            }
        }
    }

    // ====================== 4. 文件下载 ======================
    public String downloadFile(String ossUrl, String originalFileName) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(ossUrl);
            RequestConfig config = RequestConfig.custom()
                    .setConnectTimeout(CONNECT_TIMEOUT)
                    .setSocketTimeout(SOCKET_TIMEOUT)
                    .build();
            httpGet.setConfig(config);
            httpGet.setHeader("Cookie", buildCookieHeader());

            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                HttpEntity entity = response.getEntity();
                if (entity == null) {
                    throw new IOException("文件下载接口响应体为空");
                }
                // 拼接带时间戳文件名，防止覆盖
                String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
                String newName = originalFileName
                        .replace(".xlsx", "_" + timeStamp + ".xlsx")
                        .replace(".xls", "_" + timeStamp + ".xls");
                String fullPath = downloadFolder + File.separator + newName;

                // 流写入本地文件
                try (InputStream in = entity.getContent();
                        FileOutputStream out = new FileOutputStream(fullPath)) {
                    byte[] buf = new byte[1024 * 8];
                    int len;
                    while ((len = in.read(buf)) != -1) {
                        out.write(buf, 0, len);
                    }
                }
                return fullPath;
            }
        }
    }

    // 私有方法：拼接 Cookie 请求头
    private String buildCookieHeader() {
        if (cookieMap == null || cookieMap.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        cookieMap.forEach((k, v) -> sb.append(k).append("=").append(v).append("; "));
        return sb.toString();
    }

    // 测试示例
    public static void main(String[] args) {
        try {
            // 配置认证 Cookie
            Map<String, String> cookie = Map.of(
                    "MAS_TGC", "你的MAS_TGC值",
                    "sso_token", "你的sso_token值");

            // 初始化工具类
            DataImportUtil util = new DataImportUtil(
                    cookie,
                    "temp_code",
                    "222222222",
                    "333333333",
                    "55555555_name",
                    "D:/Users/test/Desktop/数据迁移/下载/");

            // 执行导入，直接拿到实体对象
            File excelFile = new File("D:/Users/test/Desktop/数据迁移/test.xlsx");
            ImportResultDTO result = util.importData(excelFile);

            // 打印导入结果
            System.out.println("文件名对应附件名：" + result.getAttachmentFileName());
            System.out.println("成功条数：" + result.getSuccessCount());
            System.out.println("失败条数：" + result.getFailureCount());
            System.out.println("接口状态：" + result.getStatus());

            // 业务分支判断
            if (result.getFailureCount() > 0) {
                // 有失败数据：查询下载地址
                String fileResp = util.queryFileDownloadUrl(result.getAttachmentFileName());
                System.out.println("文件路径查询结果：" + fileResp);
                // 可继续用 FastJSON 解析 fileResp 拿到 ossUrl，再调用 downloadFile
                util.downloadFile(fileResp, fileResp);

            } else {
                // 全部成功：查询数据量
                String countResp = util.queryDataCount("20074");
                System.out.println("数据量查询结果：" + countResp);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}