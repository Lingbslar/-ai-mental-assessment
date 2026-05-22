package com.mental.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mental.config.LoginInterceptor;
import com.mental.dto.SubmitScaleDTO;
import com.mental.entity.*;
import com.mental.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ScaleService {

    private final ScaleMapper scaleMapper;
    private final QuestionMapper questionMapper;
    private final DimensionMapper dimensionMapper;
    private final ScaleRecordMapper recordMapper;
    private final AiService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Map<String, Object>> getScaleList(Long userId) {
        List<Scale> scales = scaleMapper.selectList(new LambdaQueryWrapper<Scale>().eq(Scale::getStatus, 1));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Scale s : scales) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("name", s.getName());
            map.put("description", s.getDescription());
            map.put("questionCount", s.getQuestionCount());
            map.put("dimensionCount", s.getDimensionCount());
            map.put("estimatedTime", s.getEstimatedTime());

            ScaleRecord last = recordMapper.selectOne(new LambdaQueryWrapper<ScaleRecord>()
                    .eq(ScaleRecord::getUserId, userId)
                    .eq(ScaleRecord::getScaleId, s.getId())
                    .orderByDesc(ScaleRecord::getCreateTime).last("LIMIT 1"));
            if (last != null) {
                Map<String, Object> lastRecord = new HashMap<>();
                lastRecord.put("totalScore", last.getTotalScore());
                lastRecord.put("createTime", last.getCreateTime() != null ?
                        last.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "");
                map.put("lastRecord", lastRecord);
            }
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> getScaleDetail(Long scaleId) {
        Scale scale = scaleMapper.selectById(scaleId);
        if (scale == null) throw new RuntimeException("量表不存在");
        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getScaleId, scaleId).orderByAsc(Question::getSortOrder));

        Map<String, Object> result = new HashMap<>();
        result.put("id", scale.getId());
        result.put("name", scale.getName());
        result.put("description", scale.getDescription());
        result.put("instruction", scale.getInstruction());
        result.put("questionCount", scale.getQuestionCount());
        List<Map<String, Object>> qlist = new ArrayList<>();
        for (Question q : questions) {
            Map<String, Object> qm = new HashMap<>();
            qm.put("id", q.getId());
            qm.put("content", q.getContent());
            qm.put("sortOrder", q.getSortOrder());
            qm.put("dimensionId", q.getDimensionId());
            qlist.add(qm);
        }
        result.put("questions", qlist);
        return result;
    }

    public Map<String, Object> submitScale(Long userId, SubmitScaleDTO dto) {
        Scale scale = scaleMapper.selectById(dto.getScaleId());
        if (scale == null) throw new RuntimeException("量表不存在");

        // 按维度分组计分
        Map<Long, Double> dimScores = new LinkedHashMap<>();
        Map<Long, String> dimNames = new LinkedHashMap<>();
        List<Dimension> dims = dimensionMapper.selectList(
                new LambdaQueryWrapper<Dimension>().eq(Dimension::getScaleId, dto.getScaleId()));
        for (Dimension d : dims) {
            dimNames.put(d.getId(), d.getName());
            dimScores.put(d.getId(), 0.0);
        }

        Map<Long, Integer> dimCounts = new HashMap<>();
        for (SubmitScaleDTO.AnswerItem ans : dto.getAnswers()) {
            Question q = questionMapper.selectById(ans.getQuestionId());
            if (q != null) {
                dimScores.merge(q.getDimensionId(), (double) ans.getScore(), Double::sum);
                dimCounts.merge(q.getDimensionId(), 1, Integer::sum);
            }
        }

        // 计算各维度均分和总分
        double totalScore = 0;
        Map<String, Double> finalScores = new LinkedHashMap<>();
        for (Map.Entry<Long, Double> entry : dimScores.entrySet()) {
            int count = dimCounts.getOrDefault(entry.getKey(), 1);
            double avg = entry.getValue() / count;
            finalScores.put(dimNames.get(entry.getKey()), Math.round(avg * 100.0) / 100.0);
            totalScore += avg;
        }
        totalScore = Math.round(totalScore * 100.0) / 100.0;

        // 判断等级
        int level;
        if (totalScore <= 2) level = 0;
        else if (totalScore <= 3) level = 1;
        else if (totalScore <= 4) level = 2;
        else level = 3;

        // 保存记录
        try {
            ScaleRecord record = new ScaleRecord();
            record.setUserId(userId);
            record.setScaleId(dto.getScaleId());
            record.setTotalScore(totalScore);
            record.setLevel(level);
            record.setDimensionScores(objectMapper.writeValueAsString(finalScores));
            record.setAnswers(objectMapper.writeValueAsString(dto.getAnswers()));
            recordMapper.insert(record);

            Map<String, Object> result = new HashMap<>();
            result.put("id", record.getId());
            result.put("scaleId", dto.getScaleId());
            result.put("scaleName", scale.getName());
            result.put("totalScore", totalScore);
            result.put("level", level);
            result.put("dimensionScores", finalScores);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("保存测评记录失败: " + e.getMessage());
        }
    }

    public Map<String, Object> getRecordDetail(Long recordId) {
        ScaleRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new RuntimeException("记录不存在");
        Scale scale = scaleMapper.selectById(record.getScaleId());
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("id", record.getId());
            result.put("scaleId", record.getScaleId());
            result.put("scaleName", scale != null ? scale.getName() : "");
            result.put("totalScore", record.getTotalScore());
            result.put("level", record.getLevel());
            result.put("dimensionScores",
                    objectMapper.readValue(record.getDimensionScores(), new TypeReference<Map<String, Double>>() {}));
            result.put("createTime", record.getCreateTime() != null ?
                    record.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
            return result;
        } catch (Exception e) {
            throw new RuntimeException("解析记录失败");
        }
    }

    public List<Map<String, Object>> getHistory(Long userId, Long scaleId) {
        List<ScaleRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ScaleRecord>()
                .eq(ScaleRecord::getUserId, userId)
                .eq(ScaleRecord::getScaleId, scaleId)
                .orderByAsc(ScaleRecord::getCreateTime));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ScaleRecord r : records) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("totalScore", r.getTotalScore());
            m.put("level", r.getLevel());
            m.put("createTime", r.getCreateTime() != null ?
                    r.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
            result.add(m);
        }
        return result;
    }

    public Map<String, Object> getRecent(Long userId) {
        ScaleRecord last = recordMapper.selectOne(new LambdaQueryWrapper<ScaleRecord>()
                .eq(ScaleRecord::getUserId, userId)
                .orderByDesc(ScaleRecord::getCreateTime).last("LIMIT 1"));
        if (last == null) return null;
        Scale scale = scaleMapper.selectById(last.getScaleId());
        Map<String, Object> m = new HashMap<>();
        m.put("id", last.getId());
        m.put("scaleName", scale != null ? scale.getName() : "");
        m.put("totalScore", last.getTotalScore());
        m.put("createTime", last.getCreateTime() != null ?
                last.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "");
        return m;
    }

    public Map<String, Object> aiInterpret(Long userId, Long recordId) {
        ScaleRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new RuntimeException("记录不存在");
        Scale scale = scaleMapper.selectById(record.getScaleId());
        try {
            Map<String, Double> scores = objectMapper.readValue(
                    record.getDimensionScores(), new TypeReference<Map<String, Double>>() {});
            return aiService.interpretScale(scale.getName(), new HashMap<>(scores));
        } catch (Exception e) {
            throw new RuntimeException("AI解读失败");
        }
    }

    public Map<String, Object> aiInterpretDirect(String scaleName, Map<String, Object> scores) {
        return aiService.interpretScale(scaleName, scores);
    }
}
