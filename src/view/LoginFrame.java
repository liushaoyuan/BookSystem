package view;

import util.SocketClient;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;

    public LoginFrame() {
        setTitle("图书管理系统 - 登录");
        setSize(380, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("  账号："));
        userField = new JTextField();
        add(userField);

        add(new JLabel("  密码："));
        passField = new JPasswordField();
        add(passField);

        add(new JLabel("  角色："));
        roleBox = new JComboBox<>(new String[]{"管理员", "普通用户"});
        add(roleBox);

        add(new JLabel("")); // 占位
        JButton loginBtn = new JButton("登 录");
        add(loginBtn);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pwd = new String(passField.getPassword()).trim();
            String role = roleBox.getSelectedItem().toString();

            if (user.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "账号和密码不能为空！");
                return;
            }

            try {
                // 通过 Socket 发送登录请求给多线程服务端
                boolean ok = SocketClient.login(user, pwd);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "登录成功！当前角色：" + role);
                    this.dispose();
                    new MainFrameExt(role).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "账号或密码错误！");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "无法连接服务端，请先启动 server.BookServer！\n" + ex.getMessage());
            }
        });
    }
}