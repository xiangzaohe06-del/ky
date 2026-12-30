package com.ruoyi.teach.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.config.RuoYiConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.util.*;

/** Shared research lookups and validation. Money is stored in yuan. */
@Service
@RequiredArgsConstructor
public class ResearchSupport {
    private final JdbcTemplate jdbc;
    public static final List<String> STATUSES = Collections.unmodifiableList(Arrays.asList("进行中", "已结题", "延期", "终止"));
    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList("国家级", "省部级", "横向", "校级", "其他"));

    public Map<String, Object> options() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("statuses", STATUSES);
        result.put("categories", CATEGORIES);
        result.put("leaders", jdbc.queryForList("SELECT user_id AS id, COALESCE(NULLIF(nick_name,''),username) AS name FROM sys_users WHERE delete_time IS NULL AND status='0' ORDER BY user_id"));
        result.put("projects", jdbc.queryForList("SELECT Id AS id, PrjName AS name, PrjCode AS code FROM project_info WHERE DeleteTime IS NULL ORDER BY Id DESC"));
        return result;
    }

    public String leaderName(Long id) {
        if (id == null || id < 1) throw new ServiceException("请选择项目负责人");
        List<String> names = jdbc.query("SELECT COALESCE(NULLIF(nick_name,''),username) FROM sys_users WHERE user_id=? AND delete_time IS NULL AND status='0'", (rs, n) -> rs.getString(1), id);
        if (names.isEmpty()) throw new ServiceException("负责人不存在或已停用");
        return names.get(0);
    }

    public void projectExists(int id) {
        // Lock the parent until the paper transaction completes; deletion also locks this row.
        List<Integer> rows = jdbc.query("SELECT Id FROM project_info WHERE Id=? AND DeleteTime IS NULL FOR UPDATE", (rs, n) -> rs.getInt(1), id);
        if (rows.isEmpty()) throw new ServiceException("关联项目不存在或已删除");
    }

    public void validateFile(String value, boolean pdfOnly) {
        if (value == null || value.isEmpty()) return;
        if (!value.startsWith("/profile/upload/") || value.contains("..") || value.contains("\\") || value.matches("(?s).*[\\x00-\\x1F].*") ||
                !value.toLowerCase(Locale.ROOT).matches(pdfOnly ? ".*\\.pdf$" : ".*\\.(pdf|png|jpg|jpeg|doc|docx|xls|xlsx|zip)$")) {
            throw new ServiceException(pdfOnly ? "请上传 PDF 全文" : "附件路径或类型无效");
        }
        Path root = Paths.get(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
        Path file = root.resolve(value.substring("/profile/".length())).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) throw new ServiceException("附件不存在，请重新上传");
    }

    public boolean can(String permission) {
        Set<String> permissions = SecurityUtils.getLoginUser().getPermissions();
        return permissions != null && (permissions.contains("*:*:*") || permissions.contains(permission));
    }
}
