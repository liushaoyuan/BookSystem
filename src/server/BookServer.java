package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookServer {
    public static final int PORT = 8888;

    // 线程池：支持多个客户端同时在线（管理员 + 普通用户同时登录）
    private static final ExecutorService POOL = Executors.newCachedThreadPool();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("多线程图书服务端已启动，端口：" + PORT);
        System.out.println("请保持此服务端运行，再启动 Main 登录客户端...");

        while (true) {
            Socket socket = serverSocket.accept();
            // 每个客户端连接分配一个独立线程
            POOL.execute(new ClientHandler(socket));
        }
    }
}