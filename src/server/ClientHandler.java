package server;

import dao.AdminDao;
import dao.BookDao;
import entity.Book;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        String clientInfo = socket.getInetAddress() + ":" + socket.getPort();
        System.out.println("[线程 " + Thread.currentThread().getName() + "] 客户端接入：" + clientInfo);

        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {

            String line;
            while ((line = in.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                String cmd = parts[0];

                switch (cmd) {
                    case "LOGIN": {
                        String user = parts[1];
                        String pwd = parts[2];
                        boolean ok = new AdminDao().login(user, pwd);
                        out.println(ok ? "OK" : "FAIL");
                        break;
                    }
                    case "LIST": {
                        List<Book> list = new BookDao().findAllBook();
                        StringBuilder sb = new StringBuilder("OK");
                        for (Book b : list) {
                            sb.append("|")
                                    .append(b.getId()).append("\t")
                                    .append(b.getBookName()).append("\t")
                                    .append(b.getAuthor()).append("\t")
                                    .append(b.getPrice()).append("\t")
                                    .append(b.getStatus());
                        }
                        out.println(sb.toString());
                        break;
                    }
                    case "ADD": {
                        synchronized (BookHandlerLock.LOCK) {
                            Book b = new Book();
                            b.setBookName(parts[1]);
                            b.setAuthor(parts[2]);
                            b.setPrice(Double.parseDouble(parts[3]));
                            b.setStatus(0);
                            int res = new BookDao().addBook(b);
                            out.println(res > 0 ? "OK" : "FAIL");
                        }
                        break;
                    }
                    case "DELETE": {
                        synchronized (BookHandlerLock.LOCK) {
                            int id = Integer.parseInt(parts[1]);
                            int res = new BookDao().deleteBook(id);
                            out.println(resultToText(res));
                        }
                        break;
                    }
                    case "BORROW": {
                        synchronized (BookHandlerLock.LOCK) {
                            int id = Integer.parseInt(parts[1]);
                            int res = new BookDao().borrowBook(id);
                            out.println(resultToText(res));
                        }
                        break;
                    }
                    case "RETURN": {
                        synchronized (BookHandlerLock.LOCK) {
                            int id = Integer.parseInt(parts[1]);
                            int res = new BookDao().returnBook(id);
                            out.println(resultToText(res));
                        }
                        break;
                    }
                    default:
                        out.println("UNKNOWN");
                }
            }
        } catch (Exception e) {
            System.out.println("[线程 " + Thread.currentThread().getName() + "] 客户端断开：" + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private String resultToText(int res) {
        if (res == BookDao.SUCCESS) return "OK";
        if (res == BookDao.NOT_FOUND) return "NOT_FOUND";
        return "STATUS_ERROR";
    }
}