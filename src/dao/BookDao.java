package dao;

import entity.Book;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDao {

    // 业务结果码，让 Main 能给出准确提示
    public static final int SUCCESS = 1;       // 操作成功
    public static final int NOT_FOUND = 0;     // 图书不存在
    public static final int STATUS_ERROR = -1; // 状态不允许（已借出/未借出）

    // 1.新增图书
    public int addBook(Book book) throws SQLException {
        String sql = "insert into book(book_name,author,price,status) values(?,?,?,0)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getBookName());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            return ps.executeUpdate();
        }
    }

    // 2.查询所有图书
    public List<Book> findAllBook() throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "select id,book_name,author,price,status from book order by id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Book b = new Book();
                b.setId(rs.getInt("id"));
                b.setBookName(rs.getString("book_name"));
                b.setAuthor(rs.getString("author"));
                b.setPrice(rs.getDouble("price"));
                b.setStatus(rs.getInt("status"));
                list.add(b);
            }
        }
        return list;
    }

    // 3.删除图书：已借出的不允许删
    public int deleteBook(int id) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            String sql = "delete from book where id=? and status=0";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() > 0) {
                    return SUCCESS;
                }
            }
            return bookExists(conn, id) ? STATUS_ERROR : NOT_FOUND;
        }
    }

    // 4.修改图书
    public int updateBook(Book book) throws SQLException {
        String sql = "update book set book_name=?,author=?,price=? where id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getBookName());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setInt(4, book.getId());
            return ps.executeUpdate() > 0 ? SUCCESS : NOT_FOUND;
        }
    }

    // 5.借阅图书：改状态 + 插借阅记录，放在一个事务里
    public int borrowBook(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 带 status=0 条件，只有“可借阅”才能借，防止重复借阅
            String updateSql = "update book set status=1 where id=? and status=0";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    conn.rollback(); // 事务，只要有一步错误就回滚全部撤销
                    return bookExists(conn, id) ? STATUS_ERROR : NOT_FOUND;
                }
            }

            String insertSql = "insert into `borrow`(book_id,borrow_time) values(?,now())";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
            return SUCCESS;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    // 6.归还图书：改状态 + 回填 return_time，放在一个事务里
    public int returnBook(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 带 status=1 条件，只有“已借出”才能还
            String updateBookSql = "update book set status=0 where id=? and status=1";
            try (PreparedStatement ps = conn.prepareStatement(updateBookSql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return bookExists(conn, id) ? STATUS_ERROR : NOT_FOUND;
                }
            }

            // 回填最近一条未归还记录
            String updateBorrowSql =
                    "update `borrow` set return_time=now() "
                            + "where book_id=? and return_time is null "
                            + "order by id desc limit 1";
            try (PreparedStatement ps = conn.prepareStatement(updateBorrowSql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
            return SUCCESS;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignore) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    private boolean bookExists(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("select 1 from book where id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}