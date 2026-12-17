package util;

import entity.Book;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class SocketClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8888;

    // 每次请求建立短连接，服务端会为每个连接开一个独立线程
    public static String send(String msg) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(HOST, PORT), 3000);
            socket.setSoTimeout(5000);

            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));

            out.println(msg);
            return in.readLine();
        }
    }

    public static boolean login(String username, String password) throws Exception {
        String res = send("LOGIN|" + username + "|" + password);
        return "OK".equals(res);
    }

    public static List<Book> listBooks() throws Exception {
        List<Book> list = new ArrayList<>();
        String res = send("LIST");
        if (res == null || !res.startsWith("OK")) {
            return list;
        }

        String[] parts = res.split("\\|", -1);
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].isEmpty()) continue;
            String[] f = parts[i].split("\t", -1);
            if (f.length < 5) continue;

            Book b = new Book();
            b.setId(Integer.parseInt(f[0]));
            b.setBookName(f[1]);
            b.setAuthor(f[2]);
            b.setPrice(Double.parseDouble(f[3]));
            b.setStatus(Integer.parseInt(f[4]));
            list.add(b);
        }
        return list;
    }

    public static int addBook(String name, String author, double price) throws Exception {
        String res = send("ADD|" + name + "|" + author + "|" + price);
        return "OK".equals(res) ? 1 : 0;
    }

    public static int deleteBook(int id) throws Exception {
        return parseResult(send("DELETE|" + id));
    }

    public static int borrowBook(int id) throws Exception {
        return parseResult(send("BORROW|" + id));
    }

    public static int returnBook(int id) throws Exception {
        return parseResult(send("RETURN|" + id));
    }

    private static int parseResult(String res) {
        if ("OK".equals(res)) return dao.BookDao.SUCCESS;
        if ("NOT_FOUND".equals(res)) return dao.BookDao.NOT_FOUND;
        return dao.BookDao.STATUS_ERROR;
    }
}