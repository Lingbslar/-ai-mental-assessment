package com.mental.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mental.dto.DiaryDTO;
import com.mental.entity.Diary;
import com.mental.mapper.DiaryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiaryService {

    private final DiaryMapper diaryMapper;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> createDiary(Long userId, DiaryDTO dto) {
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setType(dto.getType() != null ? dto.getType() : "text");
        diary.setTitle(dto.getTitle());
        diary.setContent(dto.getContent());

        // AI分析
        if (Boolean.TRUE.equals(dto.getUseAi()) && dto.getContent() != null && !dto.getContent().isEmpty()) {
            try {
                if ("drawing".equals(dto.getType()) && dto.getMediaBase64() != null) {
                    Map<String, Object> analysis = aiService.analyzeDrawing(dto.getMediaBase64(), dto.getContent());
                    diary.setSentiment((String) analysis.getOrDefault("sentiment", "neutral"));
                    diary.setEmotionType((String) analysis.getOrDefault("dominantEmotion", ""));
                    diary.setSuggestion((String) analysis.getOrDefault("suggestion", ""));
                    diary.setAiAnalysis(objectMapper.writeValueAsString(analysis));
                } else if ("selfie".equals(dto.getType()) && dto.getMediaBase64() != null) {
                    Map<String, Object> analysis = aiService.analyzeExpression(dto.getMediaBase64());
                    diary.setSentiment((String) analysis.getOrDefault("expression", "平静"));
                    diary.setSentimentScore(((Number) analysis.getOrDefault("moodScore", 5)).doubleValue() / 10.0);
                    diary.setEmotionType((String) analysis.getOrDefault("expression", ""));
                    diary.setSuggestion((String) analysis.getOrDefault("suggestion", ""));
                    diary.setAiAnalysis(objectMapper.writeValueAsString(analysis));
                } else {
                    Map<String, Object> analysis = aiService.analyzeSentiment(dto.getContent());
                    diary.setSentiment((String) analysis.getOrDefault("sentiment", "neutral"));
                    diary.setSentimentScore(((Number) analysis.getOrDefault("score", 0)).doubleValue());
                    diary.setEmotionType((String) analysis.getOrDefault("emotion_type", ""));
                    diary.setKeywords(objectMapper.writeValueAsString(analysis.getOrDefault("keywords", List.of())));
                    diary.setSuggestion((String) analysis.getOrDefault("suggestion", ""));
                    diary.setAiAnalysis(objectMapper.writeValueAsString(analysis));
                }
            } catch (Exception e) {
                log.error("AI分析失败: {}", e.getMessage());
            }
        }

        diaryMapper.insert(diary);

        Map<String, Object> result = new HashMap<>();
        result.put("id", diary.getId());
        if (diary.getAiAnalysis() != null) {
            try { result.put("aiAnalysis", objectMapper.readValue(diary.getAiAnalysis(), Map.class)); }
            catch (Exception e) { result.put("aiAnalysis", Map.of("raw", diary.getAiAnalysis())); }
        }
        return result;
    }

    public Map<String, Object> getDiaryList(Long userId, Integer page, Integer size, String sentiment) {
        IPage<Diary> p = new Page<>(page != null ? page : 1, size != null ? size : 20);
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<Diary>()
                .eq(Diary::getUserId, userId)
                .orderByDesc(Diary::getCreateTime);
        if (sentiment != null && !sentiment.equals("all")) {
            wrapper.eq(Diary::getSentiment, sentiment);
        }
        IPage<Diary> result = diaryMapper.selectPage(p, wrapper);

        List<Map<String, Object>> records = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Diary d : result.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", d.getId());
            m.put("type", d.getType());
            m.put("title", d.getTitle());
            m.put("content", d.getContent());
            m.put("sentiment", d.getSentiment());
            m.put("emotionType", d.getEmotionType());
            m.put("createTime", d.getCreateTime() != null ? d.getCreateTime().format(fmt) : "");
            records.add(m);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", result.getTotal());
        return data;
    }

    public Map<String, Object> getDiaryDetail(Long diaryId) {
        Diary d = diaryMapper.selectById(diaryId);
        if (d == null) throw new RuntimeException("日记不存在");
        Map<String, Object> m = new HashMap<>();
        m.put("id", d.getId());
        m.put("type", d.getType());
        m.put("title", d.getTitle());
        m.put("content", d.getContent());
        m.put("mediaUrl", d.getMediaUrl());
        m.put("sentiment", d.getSentiment());
        m.put("sentimentScore", d.getSentimentScore());
        m.put("emotionType", d.getEmotionType());
        m.put("suggestion", d.getSuggestion());
        if (d.getAiAnalysis() != null) {
            try { m.put("aiAnalysis", objectMapper.readValue(d.getAiAnalysis(), Map.class)); }
            catch (Exception e) { m.put("aiAnalysis", Map.of()); }
        }
        if (d.getKeywords() != null) {
            try { m.put("keywords", objectMapper.readValue(d.getKeywords(), List.class)); }
            catch (Exception e) { m.put("keywords", List.of()); }
        }
        m.put("createTime", d.getCreateTime() != null ?
                d.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
        return m;
    }
}
