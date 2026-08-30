package com.oj_system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 测试数据清理工具：直连数据库，清理有状态用例产生的数据，保证套件可重复执行。
 */
public class DbUtil {

    private DbUtil() {}

    private static Connection open() throws SQLException {
        return DriverManager.getConnection(
                UrlConfig.handle().dbUrl(),
                UrlConfig.handle().dbUsername(),
                UrlConfig.handle().dbPassword());
    }

    /**
     * 按用户名删除某比赛的报名记录（contest_user），使报名用例可重复执行。
     * 通过 username 关联 user 表，避免硬编码 userId。
     */
    public static void deleteContestRegistration(long contestId, String username) {
        String sql = "DELETE cu FROM contest_user cu " +
                     "JOIN user u ON cu.user_id = u.id " +
                     "WHERE cu.contest_id = ? AND u.username = ?";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, contestId);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("清理报名记录失败: contestId=" + contestId + ", username=" + username, e);
        }
    }

    /**
     * 物理删除题目及其关联数据（标签、测试用例）。
     * 与接口的软删除（status='2'）不同，物理删除会真正移除记录并释放 problem_id 唯一键，
     * 避免测试反复运行在 problem 表堆积 status='2' 的残留导致唯一键冲突。
     */
    public static void deleteProblem(long id) {
        String[] sqls = {
                "DELETE FROM problem_tag WHERE pid = ?",
                "DELETE FROM test_case WHERE pid = ?",
                "DELETE FROM problem WHERE id = ?"
        };
        try (Connection conn = open()) {
            conn.setAutoCommit(false);
            try {
                for (String sql : sqls) {
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setLong(1, id);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("物理删除题目失败: id=" + id, e);
        }
    }
}
