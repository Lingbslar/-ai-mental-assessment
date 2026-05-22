package com.mental.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.config.JwtUtils;
import com.mental.entity.*;
import com.mental.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final ScaleMapper scaleMapper;
    private final ScaleRecordMapper recordMapper;
    private final DiaryMapper diaryMapper;
    private final AlertMapper alertMapper;
    private final SystemConfigMapper configMapper;
    private final QuestionMapper questionMapper;
    private final DimensionMapper dimensionMapper;
    private final JwtUtils jwtUtils;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ========== 登录 ==========
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username).eq(User::getRole, 1));
        if (user == null || !encoder.matches(password, user.getPassword()))
            throw new RuntimeException("用户名或密码错误");
        String token = jwtUtils.generateToken(user.getId(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", Map.of("id", user.getId(), "username", user.getUsername(),
                "realName", user.getRealName()));
        return data;
    }

    // ========== 数据看板 ==========
    public Map<String, Object> dashboard() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        Map<String, Object> d = new HashMap<>();
        d.put("userCount", userMapper.selectCount(null));
        d.put("todayScaleCount", recordMapper.selectCount(
                new LambdaQueryWrapper<ScaleRecord>().ge(ScaleRecord::getCreateTime, LocalDate.now())));
        d.put("alertCount", alertMapper.selectCount(
                new LambdaQueryWrapper<Alert>().eq(Alert::getStatus, 0)));
        d.put("activeUserCount", recordMapper.selectCount(
                new LambdaQueryWrapper<ScaleRecord>().ge(ScaleRecord::getCreateTime, LocalDate.now().minusDays(7))
                        .select(ScaleRecord::getUserId).groupBy(ScaleRecord::getUserId)));

        // 近7天趋势
        List<String> dates = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            dates.add(day.format(fmt));
            values.add(recordMapper.selectCount(
                    new LambdaQueryWrapper<ScaleRecord>().ge(ScaleRecord::getCreateTime, day)
                            .lt(ScaleRecord::getCreateTime, day.plusDays(1))));
        }
        d.put("trendDates", dates);
        d.put("trendValues", values);

        // 量表分布
        List<Map<String, Object>> scaleDist = new ArrayList<>();
        for (Scale s : scaleMapper.selectList(null)) {
            long count = recordMapper.selectCount(
                    new LambdaQueryWrapper<ScaleRecord>().eq(ScaleRecord::getScaleId, s.getId()));
            scaleDist.add(Map.of("name", s.getName(), "value", count));
        }
        d.put("scaleDistribution", scaleDist);

        // 情感统计
        d.put("positiveCount", diaryMapper.selectCount(
                new LambdaQueryWrapper<Diary>().eq(Diary::getSentiment, "positive")));
        d.put("neutralCount", diaryMapper.selectCount(
                new LambdaQueryWrapper<Diary>().eq(Diary::getSentiment, "neutral")));
        d.put("negativeCount", diaryMapper.selectCount(
                new LambdaQueryWrapper<Diary>().eq(Diary::getSentiment, "negative")));

        // 最近预警
        List<Map<String, Object>> alerts = new ArrayList<>();
        for (Alert a : alertMapper.selectList(new LambdaQueryWrapper<Alert>()
                .eq(Alert::getStatus, 0).orderByDesc(Alert::getCreateTime).last("LIMIT 5"))) {
            User u = userMapper.selectById(a.getUserId());
            alerts.add(Map.of("realName", u != null ? u.getRealName() : "", "reason", a.getReason(),
                    "riskLevel", a.getRiskLevel()));
        }
        d.put("recentAlerts", alerts);
        return d;
    }

    // ========== 用户管理 ==========
    public Map<String, Object> userList(int page, int size, String keyword) {
        IPage<User> p = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>().eq(User::getRole, 0);
        if (keyword != null && !keyword.isEmpty())
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getRealName, keyword)
                    .or().like(User::getStudentNo, keyword));
        wrapper.orderByDesc(User::getCreateTime);
        IPage<User> result = userMapper.selectPage(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        return data;
    }

    public Map<String, Object> userDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        List<ScaleRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<ScaleRecord>().eq(ScaleRecord::getUserId, userId)
                        .orderByDesc(ScaleRecord::getCreateTime));
        List<Diary> diaries = diaryMapper.selectList(
                new LambdaQueryWrapper<Diary>().eq(Diary::getUserId, userId)
                        .orderByDesc(Diary::getCreateTime));

        List<Map<String, Object>> recMaps = new ArrayList<>();
        for (ScaleRecord r : records) {
            Scale s = scaleMapper.selectById(r.getScaleId());
            recMaps.add(Map.of("id", r.getId(), "scaleName", s != null ? s.getName() : "",
                    "totalScore", r.getTotalScore(), "createTime", r.getCreateTime() != null ?
                            r.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""));
        }
        List<Map<String, Object>> diaryMaps = new ArrayList<>();
        for (Diary d : diaries) {
            diaryMaps.add(Map.of("id", d.getId(), "title", d.getTitle(),
                    "createTime", d.getCreateTime() != null ?
                            d.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("records", recMaps);
        data.put("diaries", diaryMaps);
        return data;
    }

    public void toggleUserStatus(Long userId) {
        User user = userMapper.selectById(userId);
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(user);
    }

    // ========== 量表管理 ==========
    public List<Scale> scaleList() { return scaleMapper.selectList(null); }
    public void updateScale(Long scaleId, Scale s) { s.setId(scaleId); scaleMapper.updateById(s); }

    public Map<String, Object> questionList(Long scaleId) {
        Scale scale = scaleMapper.selectById(scaleId);
        List<Question> questions = questionMapper.selectList(
                new LambdaQueryWrapper<Question>().eq(Question::getScaleId, scaleId)
                        .orderByAsc(Question::getSortOrder));
        List<Dimension> dimensions = dimensionMapper.selectList(
                new LambdaQueryWrapper<Dimension>().eq(Dimension::getScaleId, scaleId));
        List<Map<String, Object>> qs = new ArrayList<>();
        for (Question q : questions) {
            String dimName = dimensions.stream().filter(d -> d.getId().equals(q.getDimensionId()))
                    .findFirst().map(Dimension::getName).orElse("");
            qs.add(Map.of("id", q.getId(), "content", q.getContent(), "sortOrder", q.getSortOrder(),
                    "dimensionId", q.getDimensionId(), "dimensionName", dimName));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("scaleName", scale.getName());
        data.put("questions", qs);
        data.put("dimensions", dimensions);
        return data;
    }

    public void addQuestion(Long scaleId, Question q) {
        q.setScaleId(scaleId);
        questionMapper.insert(q);
    }

    public void updateQuestion(Long questionId, Question q) {
        q.setId(questionId);
        questionMapper.updateById(q);
    }

    public void deleteQuestion(Long questionId) { questionMapper.deleteById(questionId); }

    // ========== 预警管理 ==========
    public Map<String, Object> alertList(int page, int size, Integer riskLevel, Integer status) {
        IPage<Alert> p = new Page<>(page, size);
        LambdaQueryWrapper<Alert> wrapper = new LambdaQueryWrapper<>();
        if (riskLevel != null) wrapper.eq(Alert::getRiskLevel, riskLevel);
        if (status != null) wrapper.eq(Alert::getStatus, status);
        wrapper.orderByDesc(Alert::getCreateTime);
        IPage<Alert> result = alertMapper.selectPage(p, wrapper);
        List<Map<String, Object>> records = new ArrayList<>();
        for (Alert a : result.getRecords()) {
            User u = userMapper.selectById(a.getUserId());
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId()); m.put("userId", a.getUserId());
            m.put("sourceType", a.getSourceType()); m.put("reason", a.getReason());
            m.put("riskLevel", a.getRiskLevel()); m.put("status", a.getStatus());
            m.put("createTime", a.getCreateTime() != null ?
                    a.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
            m.put("realName", u != null ? u.getRealName() : "");
            m.put("college", u != null ? u.getCollege() : "");
            records.add(m);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", result.getTotal());
        return data;
    }

    public Map<String, Object> alertDetail(Long alertId) {
        Alert a = alertMapper.selectById(alertId);
        if (a == null) throw new RuntimeException("预警不存在");
        User u = userMapper.selectById(a.getUserId());
        Map<String, Object> m = new HashMap<>();
        m.put("id", a.getId()); m.put("sourceType", a.getSourceType());
        m.put("sourceId", a.getSourceId()); m.put("reason", a.getReason());
        m.put("riskLevel", a.getRiskLevel()); m.put("status", a.getStatus());
        m.put("createTime", a.getCreateTime() != null ?
                a.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
        m.put("realName", u != null ? u.getRealName() : "");
        return m;
    }

    public void handleAlert(Long alertId, Integer status, String note) {
        Alert a = alertMapper.selectById(alertId);
        a.setStatus(status);
        a.setHandleNote(note);
        alertMapper.updateById(a);
    }

    // ========== 系统设置 ==========
    public Map<String, String> getSettings() {
        Map<String, String> map = new HashMap<>();
        for (SystemConfig c : configMapper.selectList(null))
            map.put(c.getConfigKey(), c.getConfigValue());
        return map;
    }

    public void updateSettings(Map<String, String> settings) {
        for (var entry : settings.entrySet()) {
            SystemConfig c = configMapper.selectOne(
                    new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, entry.getKey()));
            if (c != null) { c.setConfigValue(entry.getValue()); configMapper.updateById(c); }
        }
    }
}
