package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.entity.*;
import com.mental.mapper.*;
import com.mental.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ScaleRecordMapper recordMapper;
    private final ScaleMapper scaleMapper;
    private final DiaryMapper diaryMapper;
    private final UserMapper userMapper;
    private final AiService aiService;

    @GetMapping("/overview")
    public Result<?> overview() {
        Long userId = LoginInterceptor.USER_ID.get();
        User user = userMapper.selectById(userId);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 量表汇总
        List<ScaleRecord> allRecords = recordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ScaleRecord>()
                        .eq(ScaleRecord::getUserId, userId).orderByAsc(ScaleRecord::getCreateTime));
        List<Map<String, Object>> scaleSummary = new ArrayList<>();
        Map<Long, String> scaleNames = new HashMap<>();
        for (ScaleRecord r : allRecords) {
            if (!scaleNames.containsKey(r.getScaleId())) {
                Scale s = scaleMapper.selectById(r.getScaleId());
                scaleNames.put(r.getScaleId(), s != null ? s.getName() : "");
            }
        }
        for (ScaleRecord r : allRecords) {
            Map<String, Object> sm = new HashMap<>();
            sm.put("name", scaleNames.get(r.getScaleId()));
            sm.put("totalScore", r.getTotalScore());
            sm.put("level", r.getLevel());
            sm.put("date", r.getCreateTime() != null ? r.getCreateTime().format(fmt) : "");
            scaleSummary.add(sm);
        }

        // 趋势数据
        List<String> trendDates = new ArrayList<>();
        List<Double> trendScores = new ArrayList<>();
        for (ScaleRecord r : allRecords) {
            trendDates.add(r.getCreateTime() != null ? r.getCreateTime().format(fmt) : "");
            trendScores.add(r.getTotalScore());
        }

        // 日记情感统计
        List<Diary> diaries = diaryMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Diary>()
                        .eq(Diary::getUserId, userId));
        long positiveCount = diaries.stream().filter(d -> "positive".equals(d.getSentiment())).count();
        long neutralCount = diaries.stream().filter(d -> "neutral".equals(d.getSentiment())).count();
        long negativeCount = diaries.stream().filter(d -> "negative".equals(d.getSentiment())).count();

        // 生成AI建议
        Map<String, Object> reportData = new HashMap<>();
        reportData.put("scaleCount", allRecords.size());
        reportData.put("lastScores", scaleSummary.isEmpty() ? "无" : scaleSummary.get(scaleSummary.size() - 1));
        reportData.put("diarySentiment", Map.of("positive", positiveCount, "neutral", neutralCount, "negative", negativeCount));
        String advice = aiService.generateReportAdvice(reportData);

        Map<String, Object> result = new HashMap<>();
        result.put("date", LocalDateTime.now().format(fmt));
        result.put("scaleCount", allRecords.size());
        result.put("scaleSummary", scaleSummary);
        result.put("trendDates", trendDates);
        result.put("trendScores", trendScores);
        result.put("positiveCount", positiveCount);
        result.put("neutralCount", neutralCount);
        result.put("negativeCount", negativeCount);
        result.put("advice", advice);
        return Result.ok(result);
    }
}
