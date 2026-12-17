package dao;

import entity.Borrow;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BorrowDao {

    /** 查询全部借阅记录，按 id 倒序，最新在前 */
    public List<Borrow> findAllBorrow() throws SQLException {
        List<Borrow> list = new ArrayList<>();
        String sql = "select bo.id, bo.book_id, bk.book_name, bo.borrow_time, bo.return_time "
                + "from `borrow` bo left join book bk on bo.book_id = bk.id "
                + "order by bo.id desc";
        try (Connection conn = DBUtil.getConnection(); //资源释放
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Borrow br = new Borrow();
                br.setId(rs.getInt("id"));
                br.setBookId(rs.getInt("book_id"));
                br.setBookName(rs.getString("book_name"));

                Timestamp bt = rs.getTimestamp("borrow_time");
                br.setBorrowTime(bt == null ? null : bt.toLocalDateTime());

                Timestamp rt = rs.getTimestamp("return_time");
                br.setReturnTime(rt == null ? null : rt.toLocalDateTime());

                list.add(br);
            }
        }
        return list;
    }
}