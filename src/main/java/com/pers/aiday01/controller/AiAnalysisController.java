// package com.pers.aiday01.controller;

// import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
// import com.pers.aiday01.common.constant.AiPromptConstant;
// import com.pers.aiday01.common.result.Result;
// import com.pers.aiday01.entity.ScoreRecord;
// import com.pers.aiday01.entity.Student;
// import com.pers.aiday01.mapper.ScoreRecordMapper;
// import com.pers.aiday01.mapper.StudentMapper;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.ai.chat.client.ChatClient;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import java.time.format.DateTimeFormatter;
// import java.util.List;

// /**
// * AI 分析控制器
// *
// * 这是你的第一个 AI 功能！核心流程：
// * 1. 查询学生信息和积分记录（你已经会的后端技能）
// * 2. 把数据组装成 Prompt（AI 开发新技能）
// * 3. 调用大模型 API（Spring AI ChatClient）
// * 4. 返回 AI 的分析结果
// */
// @Slf4j
// @RestController
// @RequestMapping("/api/ai")
// @RequiredArgsConstructor
// public class AiAnalysisController {

// private final StudentMapper studentMapper;
// private final ScoreRecordMapper scoreRecordMapper;

// // ChatClient 由 Spring AI 自动创建，配置来自 application.properties
// // 这是 Spring AI 的核心类，封装了与大模型的对话能力
// private final ChatClient chatClient;

// /**
// * AI 学生分析接口
// *
// * @param studentId 学生ID
// * @return AI 生成的分析报告（Markdown 格式）
// */
// @GetMapping("/analyze/{studentId}")
// public Result<String> analyzeStudent(@PathVariable Long studentId) {
// // 1. 查询学生基本信息
// Student student = studentMapper.selectById(studentId);
// if (student == null) {
// return Result.fail("学生不存在");
// }

// // 2. 查询最近 20 条积分记录（按时间倒序）
// LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<>();
// wrapper.eq(ScoreRecord::getStudentId, studentId)
// .orderByDesc(ScoreRecord::getCreateTime)
// .last("LIMIT 20");
// List<ScoreRecord> records = scoreRecordMapper.selectList(wrapper);

// // 3. 组装 User Prompt（把业务数据变成 AI 能理解的文本）
// // 这是 AI 开发的核心技能：数据 -> Prompt
// String userPrompt = buildUserPrompt(student, records);

// // 4. 调用大模型
// // chatClient 是 Spring AI 提供的统一调用接口
// // .system() 设置 System Prompt（角色和任务）
// // .user() 设置 User Prompt（具体数据）
// // .call().content() 发起调用并获取文本结果
// String analysis = chatClient.prompt()
// .system(AiPromptConstant.STUDENT_ANALYSIS_SYSTEM)
// .user(userPrompt)
// .call()
// .content();

// log.info("AI 分析完成: 学生={}, Token 消耗见下方日志", student.getName());
// return Result.success(analysis);
// }

// /**
// * 把学生数据和积分记录组装成 Prompt 文本
// *
// * Prompt 组装技巧：
// * - 用清晰的结构（标题、列表）让 AI 容易理解
// * - 关键数据用明确的标签标注
// * - 控制总长度，避免超出模型上下文限制
// */
// private String buildUserPrompt(Student student, List<ScoreRecord> records) {
// DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
// StringBuilder sb = new StringBuilder();

// sb.append("### 学生信息\n");
// sb.append("- 姓名：").append(student.getName()).append("\n");
// sb.append("- 班级：").append(student.getClassName() != null ?
// student.getClassName() : "未分班").append("\n");
// sb.append("- 当前总分：").append(student.getTotalScore()).append(" 分\n\n");

// sb.append("### 积分记录（最近 20 条）\n");
// if (records.isEmpty()) {
// sb.append("该学生暂无积分记录。\n");
// } else {
// for (ScoreRecord r : records) {
// String change = r.getScoreChange() > 0 ? "+" + r.getScoreChange() :
// String.valueOf(r.getScoreChange());
// String time = r.getCreateTime() != null ? r.getCreateTime().format(fmt) :
// "未知时间";
// sb.append("- [").append(change).append("分] ").append(time);
// if (r.getReason() != null && !r.getReason().isEmpty()) {
// sb.append(" - ").append(r.getReason());
// }
// sb.append("\n");
// }
// }

// return sb.toString();
// }
// }
