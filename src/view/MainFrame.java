package view;

import dao.BookDao;
import entity.Book;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {

    // 改成 protected，MainFrameExt 子类才能访问和刷新表格
    protected JTable table;
    protected DefaultTableModel tableModel;
    protected BookDao bookDao = new BookDao();
    protected JTextField searchField;

    public MainFrame() {
        setTitle("图书管理系统 - 主界面");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BackgroundPanel bgPanel = new BackgroundPanel();
        bgPanel.setLayout(new BorderLayout());
        setContentPane(bgPanel);

        // 顶部按钮区
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);

        JButton addBtn = new JButton("新增图书");
        JButton delBtn = new JButton("删除图书");
        JButton borrowBtn = new JButton("借阅图书");
        JButton returnBtn = new JButton("归还图书");
        JButton refreshBtn = new JButton("刷新");

        topPanel.add(new JLabel(" 搜索："));
        searchField = new JTextField(12);
        JButton searchBtn = new JButton("查询");

        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(addBtn);
        topPanel.add(delBtn);
        topPanel.add(borrowBtn);
        topPanel.add(returnBtn);
        topPanel.add(refreshBtn);

        bgPanel.add(topPanel, BorderLayout.NORTH);

        // 中间表格
        String[] columns = {"ID", "书名", "作者", "价格", "状态"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        bgPanel.add(scrollPane, BorderLayout.CENTER);

        loadData();

        // 刷新
        refreshBtn.addActionListener(e -> loadData());

        // 查询
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            searchBooks(keyword);
        });

        // 新增
        addBtn.addActionListener(e -> {
            JTextField nameField = new JTextField();
            JTextField authorField = new JTextField();
            JTextField priceField = new JTextField();
            Object[] message = {"书名:", nameField, "作者:", authorField, "价格:", priceField};

            int option = JOptionPane.showConfirmDialog(
                    this, message, "新增图书", JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                try {
                    Book newBook = new Book();
                    newBook.setBookName(nameField.getText().trim());
                    newBook.setAuthor(authorField.getText().trim());
                    newBook.setPrice(Double.parseDouble(priceField.getText().trim()));
                    newBook.setStatus(0);

                    if (bookDao.addBook(newBook) > 0) {
                        JOptionPane.showMessageDialog(this, "新增成功！");
                        loadData();
                    } else {
                        JOptionPane.showMessageDialog(this, "新增失败！");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "输入格式错误！");
                }
            }
        });

        // 删除
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选中一本书！");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                int res = bookDao.deleteBook(id);
                if (res == BookDao.SUCCESS) {
                    JOptionPane.showMessageDialog(this, "删除成功！");
                    loadData();
                } else if (res == BookDao.NOT_FOUND) {
                    JOptionPane.showMessageDialog(this, "图书不存在！");
                } else {
                    JOptionPane.showMessageDialog(this, "该书已借出，不能删除！");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "数据库异常：" + ex.getMessage());
            }
        });

        // 借阅
        borrowBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选中一本书！");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                int res = bookDao.borrowBook(id);
                if (res == BookDao.SUCCESS) {
                    JOptionPane.showMessageDialog(this, "借阅成功！");
                    loadData();
                } else if (res == BookDao.NOT_FOUND) {
                    JOptionPane.showMessageDialog(this, "图书不存在！");
                } else {
                    JOptionPane.showMessageDialog(this, "该书已被借出！");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "数据库异常：" + ex.getMessage());
            }
        });

        // 归还
        returnBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选中一本书！");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                int res = bookDao.returnBook(id);
                if (res == BookDao.SUCCESS) {
                    JOptionPane.showMessageDialog(this, "归还成功！");
                    loadData();
                } else if (res == BookDao.NOT_FOUND) {
                    JOptionPane.showMessageDialog(this, "图书不存在！");
                } else {
                    JOptionPane.showMessageDialog(this, "该书当前未借出！");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "数据库异常：" + ex.getMessage());
            }
        });
    }

    // 供子类 MainFrameExt 真正刷新表格
    protected void renderBooks(List<Book> list) {
        tableModel.setRowCount(0);
        for (Book b : list) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getBookName(),
                    b.getAuthor(),
                    b.getPrice(),
                    b.getStatus() == 0 ? "可借阅" : "已借出"
            });
        }
    }

    protected void loadData() {
        try {
            renderBooks(bookDao.findAllBook());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据加载失败：" + e.getMessage());
        }
    }

    private void searchBooks(String keyword) {
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            List<Book> list = bookDao.findAllBook();
            tableModel.setRowCount(0);
            for (Book b : list) {
                if (b.getBookName().contains(keyword) || b.getAuthor().contains(keyword)) {
                    tableModel.addRow(new Object[]{
                            b.getId(),
                            b.getBookName(),
                            b.getAuthor(),
                            b.getPrice(),
                            b.getStatus() == 0 ? "可借阅" : "已借出"
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "查询失败！");
        }
    }

    // 自定义背景图面板
    class BackgroundPanel extends JPanel {
        private Image bgImage;

        public BackgroundPanel() {
            try {
                bgImage = new ImageIcon("src/bg.jpg").getImage();
            } catch (Exception e) {
                System.out.println("未找到背景图片 src/bg.jpg");
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}