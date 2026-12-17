package view;

import dao.BookDao;
import entity.Book;
import util.CsvExporter;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class MainFrameExt extends MainFrame {

    private String role;
    private JLabel networkLabel;

    // 保留无参构造，防止其他地方还在用 new MainFrameExt()
    public MainFrameExt() {
        this("管理员");
    }

    // 登录成功后用这个构造：new MainFrameExt(role)
    public MainFrameExt(String role) {
        super();
        this.role = role;

        Container contentPane = getContentPane();
        Component northComp = ((BorderLayout) contentPane.getLayout())
                .getLayoutComponent(BorderLayout.NORTH);

        if (northComp instanceof JPanel) {
            JPanel topPanel = (JPanel) northComp;

            // 1. 新增“多线程刷新”按钮
            JButton threadRefreshBtn = new JButton("多线程刷新");
            threadRefreshBtn.setBackground(new Color(144, 238, 144));
            topPanel.add(threadRefreshBtn);

            // 2. 新增“导出数据”按钮
            JButton exportBtn = new JButton("导出数据");
            exportBtn.setBackground(new Color(173, 216, 230));
            topPanel.add(exportBtn);

            // 3. 按角色控制权限：普通用户不能新增、删除、导出
            for (Component c : topPanel.getComponents()) {
                if (c instanceof JButton) {
                    JButton btn = (JButton) c;
                    String text = btn.getText();
                    if ("普通用户".equals(role)) {
                        if ("新增图书".equals(text)
                                || "删除图书".equals(text)
                                || "导出数据".equals(text)) {
                            btn.setEnabled(false);
                        }
                    }
                }
            }

            // 4. 多线程刷新：后台查数据库，done() 回到主线程刷新表格
            threadRefreshBtn.addActionListener(e -> {
                threadRefreshBtn.setEnabled(false);
                threadRefreshBtn.setText("查询中...");

                SwingWorker<List<Book>, Void> worker = new SwingWorker<List<Book>, Void>() {
                    @Override
                    protected List<Book> doInBackground() throws Exception {
                        // 模拟耗时，答辩演示时方便拖动窗口
                        Thread.sleep(3000);
                        return bookDao.findAllBook();
                    }

                    @Override
                    protected void done() {
                        try {
                            List<Book> list = get();
                            // 关键：真正把最新数据刷新到表格
                            renderBooks(list);

                            JOptionPane.showMessageDialog(MainFrameExt.this,
                                    "多线程查询完成！共查出 " + list.size() + " 条数据。\n" +
                                            "（这3秒期间可以随意拖动窗口，界面没有卡死）");
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(MainFrameExt.this,
                                    "查询失败：" + ex.getMessage());
                        } finally {
                            threadRefreshBtn.setEnabled(true);
                            threadRefreshBtn.setText("多线程刷新");
                        }
                    }
                };
                worker.execute();
            });

            // 5. 导出 CSV（后台线程执行 I/O）
            exportBtn.addActionListener(e -> {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File("图书数据备份.csv"));

                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File file = fileChooser.getSelectedFile();
                    exportBtn.setEnabled(false);
                    exportBtn.setText("导出中...");

                    SwingWorker<Void, Void> exportWorker = new SwingWorker<Void, Void>() {
                        @Override
                        protected Void doInBackground() throws Exception {
                            List<Book> list = bookDao.findAllBook();
                            CsvExporter.exportBooks(list, file.getAbsolutePath());
                            return null;
                        }

                        @Override
                        protected void done() {
                            exportBtn.setEnabled(true);
                            exportBtn.setText("导出数据");
                            try {
                                get();
                                JOptionPane.showMessageDialog(MainFrameExt.this, "导出成功！");
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(MainFrameExt.this,
                                        "导出失败：" + ex.getMessage());
                            }
                        }
                    };
                    exportWorker.execute();
                }
            });

            // 6. 底部网络通信：每日一言
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            bottomPanel.setOpaque(false);

            networkLabel = new JLabel("正在从网络获取每日一言...");
            networkLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            networkLabel.setForeground(new Color(50, 50, 50));
            bottomPanel.add(networkLabel);

            contentPane.add(bottomPanel, BorderLayout.SOUTH);

            topPanel.revalidate();
            topPanel.repaint();

            fetchOnlineData();
        }
    }

    private void fetchOnlineData() {
        SwingWorker<String, Void> networkWorker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String apiUrl = "https://v1.hitokoto.cn/?c=d&c=i";
                HttpURLConnection connection = null;
                InputStream is = null;
                BufferedReader br = null;

                try {
                    URL url = new URL(apiUrl);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(5000);
                    connection.setRequestMethod("GET");

                    int responseCode = connection.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        is = connection.getInputStream();
                        br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                        return sb.toString();
                    } else {
                        return "网络请求失败，状态码：" + responseCode;
                    }
                } finally {
                    if (br != null) br.close();
                    if (is != null) is.close();
                    if (connection != null) connection.disconnect();
                }
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    if (result.contains("\"hitokoto\":\"")) {
                        int start = result.indexOf("\"hitokoto\":\"") + 12;
                        int end = result.indexOf("\"", start);
                        String quote = result.substring(start, end);
                        networkLabel.setText("✨ 每日一言：" + quote);
                    } else {
                        networkLabel.setText("✨ 网络返回：" + result);
                    }
                } catch (Exception e) {
                    networkLabel.setText("⚠️ 网络连接失败，请检查网络。");
                }
            }
        };
        networkWorker.execute();
    }
}