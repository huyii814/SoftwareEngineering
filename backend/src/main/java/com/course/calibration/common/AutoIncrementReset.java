package com.course.calibration.common;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 删除记录后回收自增编号：将下一自增编号重置为 max(id)+1，使编号保持连续。
 * 必须在事务提交后执行，否则统计到的 max(id) 仍是删除前的值。
 */
public final class AutoIncrementReset {

    private AutoIncrementReset() {
    }

    public static void resetAfterCommit(JdbcTemplate jdbcTemplate, String table) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            reset(jdbcTemplate, table);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                reset(jdbcTemplate, table);
            }
        });
    }

    private static void reset(JdbcTemplate jdbcTemplate, String table) {
        Long maxId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM " + table, Long.class);
        long nextId = (maxId == null ? 0L : maxId) + 1L;
        try {
            jdbcTemplate.execute("ALTER TABLE " + table + " AUTO_INCREMENT = " + nextId);
        } catch (DataAccessException e) {
            // H2 等数据库使用不同的自增重置语法
            jdbcTemplate.execute("ALTER TABLE " + table + " ALTER COLUMN id RESTART WITH " + nextId);
        }
    }
}
