package com.mental.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mental.config.AiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final AiProperties aiProperties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ============ 文本情感分析 (DeepSeek) ============
    public Map<String, Object> analyzeSentiment(String text) {
        String prompt = """
            你是专业心理分析师。分析以下日记文本的情感状态。
            返回严格JSON（不要markdown包裹）：
            {"sentiment":"positive/neutral/negative","score":-1到1的小数,"keywords":["词"],"emotion_type":"情绪类型","intensity":"轻度/中度/强烈","suggestion":"50字内的共情回应和建议"}
            文本：%s""".formatted(text);
        return callDeepSeek(prompt);
    }

    // ============ AI量表解读 (DeepSeek) ============
    public Map<String, Object> interpretScale(String scaleName, Map<String, Object> scores) {
        String prompt = """
            你是资深心理咨询师。请用通俗易懂的语言解读这份心理量表结果。
            量表：%s  各维度得分：%s
            返回严格JSON：
            {"summary":"50字总体评价","strengths":["优势"],"concerns":["关注点"],"dailyTips":["建议"],"professionalAdvice":"专业建议","nextStep":"下一步行动"}
            """.formatted(scaleName, scores.toString());
        return callDeepSeek(prompt);
    }

    // ============ AI心理伴侣对话 (DeepSeek) ============
    public String chat(String userMessage, List<Map<String, String>> history) {
        return callDeepSeekChat(userMessage, history);
    }

    // ============ AI冥想引导 (DeepSeek) ============
    public Map<String, Object> generateMeditation(String mood, int durationMin) {
        String prompt = """
            你是正念冥想导师。根据用户情绪生成冥想引导词。情绪：%s 时长：%d分钟
            返回JSON：{"title":"标题","theme":"场景","backgroundMusicSuggestion":"背景音","breathingPattern":"呼吸模式","script":"完整引导词含分钟阶段、呼吸指导、身体扫描、意象引导"}
            """.formatted(mood, durationMin);
        return callDeepSeek(prompt);
    }

    // ============ AI音乐推荐 (DeepSeek) ============
    public Map<String, Object> recommendMusic(String mood, String sentiment, int count) {
        String prompt = """
            你是音乐治疗师。根据情绪推荐治愈音乐。情绪：%s 情感：%s
            返回JSON：{"moodDescription":"解读","recommendations":[{"title":"歌名","artist":"艺术家","genre":"风格","reason":"推荐理由","searchKeyword":"搜索词"}]共%d首,"playlistTheme":"歌单主题","musicTherapyNote":"音乐治疗知识"}
            """.formatted(mood, sentiment, count);
        return callDeepSeek(prompt);
    }

    // ============ 综合报告建议 (DeepSeek) ============
    public String generateReportAdvice(Map<String, Object> reportData) {
        String prompt = "你是心理健康专家。基于以下数据生成综合评估建议（150字以内）：%s。要求：个性化、具体、温暖、可执行。".formatted(reportData.toString());
        return callDeepSeekText(prompt);
    }

    // ============ 绘画图像分析 (MiMo 多模态) ============
    public Map<String, Object> analyzeDrawing(String base64Image, String description) {
        String prompt = """
            你是专业艺术治疗分析师。分析这幅画。
            返回严格JSON：{"sentiment":"positive/neutral/negative","dominantEmotion":"主要情绪","colorAnalysis":"色彩分析","compositionAnalysis":"构图分析","artisticElements":["元素"],"psychologicalInterpretation":"心理学解读100字","riskFlag":true/false,"suggestion":"温暖建议50字"}
            用户描述：%s""".formatted(description);
        return callMiMoVision(prompt, base64Image);
    }

    // ============ 表情自拍分析 (MiMo 多模态) ============
    public Map<String, Object> analyzeExpression(String base64Image) {
        String prompt = """
            你是专业微表情分析师。分析这张自拍的面部表情和情绪状态。
            返回严格JSON：{"expression":"微笑/大笑/平静/悲伤/疲惫/紧张/生气/哭泣","confidence":0到1,"eyeAnalysis":"眼神描述","mouthAnalysis":"嘴部描述","overallMood":"整体情绪","moodScore":1-10,"suggestion":"30字温暖回应"}
            """;
        return callMiMoVision(prompt, base64Image);
    }

    // ==================== DeepSeek (OpenAI协议) ====================

    private Map<String, Object> callDeepSeek(String prompt) {
        String text = callDeepSeekText(prompt);
        try { return objectMapper.readValue(extractJson(text), Map.class); }
        catch (Exception e) { return Map.of("raw", text); }
    }

    private String callDeepSeekText(String prompt) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", aiProperties.getDeepseek().getModel());
            body.put("messages", List.of(Map.of("role", "user", "content", prompt)));
            body.put("temperature", 0.7);
            body.put("max_tokens", 2000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + aiProperties.getDeepseek().getApiKey());

            ResponseEntity<String> resp = restTemplate.postForEntity(
                aiProperties.getDeepseek().getApiUrl() + "/v1/chat/completions",
                new HttpEntity<>(body, headers), String.class);

            String content = objectMapper.readTree(resp.getBody())
                .get("choices").get(0).get("message").get("content").asText();
            log.info("DeepSeek response length: {}", content.length());
            return content;
        } catch (Exception e) {
            log.error("DeepSeek调用失败: {}", e.getMessage());
            return "AI服务暂时不可用";
        }
    }

    private String callDeepSeekChat(String userMsg, List<Map<String, String>> history) {
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content",
                "你是\"小暖\"，温暖专业的AI心理伴侣。用中文，温柔自然。先共情再引导。有自伤倾向立即建议专业帮助。每次100字以内。适当用表情符号。不给医学诊断。"));
            if (history != null) messages.addAll(history);
            messages.add(Map.of("role", "user", "content", userMsg));

            Map<String, Object> body = new HashMap<>();
            body.put("model", aiProperties.getDeepseek().getModel());
            body.put("messages", messages);
            body.put("temperature", 0.8);
            body.put("max_tokens", 500);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + aiProperties.getDeepseek().getApiKey());

            ResponseEntity<String> resp = restTemplate.postForEntity(
                aiProperties.getDeepseek().getApiUrl() + "/v1/chat/completions",
                new HttpEntity<>(body, headers), String.class);

            return objectMapper.readTree(resp.getBody())
                .get("choices").get(0).get("message").get("content").asText();
        } catch (Exception e) {
            log.error("DeepSeek Chat失败: {}", e.getMessage());
            return "小暖正在休息，请稍后再来哦 💤";
        }
    }

    // ==================== MiMo (Anthropic协议) ====================

    private Map<String, Object> callMiMoVision(String prompt, String base64Image) {
        try {
            List<Map<String, Object>> content = new ArrayList<>();
            content.add(Map.of("type", "image", "source",
                Map.of("type", "base64", "media_type", "image/png", "data", base64Image)));
            content.add(Map.of("type", "text", "text", prompt));

            Map<String, Object> body = new HashMap<>();
            body.put("model", aiProperties.getMimo().getModel());
            body.put("max_tokens", 2000);
            body.put("messages", List.of(Map.of("role", "user", "content", content)));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key", aiProperties.getMimo().getApiKey());
            headers.set("anthropic-version", "2023-06-01");

            ResponseEntity<String> resp = restTemplate.postForEntity(
                aiProperties.getMimo().getApiUrl() + "/v1/messages",
                new HttpEntity<>(body, headers), String.class);

            String text = objectMapper.readTree(resp.getBody())
                .get("content").get(0).get("text").asText();
            return objectMapper.readValue(extractJson(text), Map.class);
        } catch (Exception e) {
            log.error("MiMo Vision调用失败: {}", e.getMessage());
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("dominantEmotion", "暂时无法分析");
            fallback.put("suggestion", "请稍后重试");
            return fallback;
        }
    }

    private String extractJson(String text) {
        text = text.trim();
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) return text.substring(start, end + 1);
        return "{}";
    }
}
