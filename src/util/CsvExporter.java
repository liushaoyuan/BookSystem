package util;

import entity.Book;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.List;

public class CsvExporter {

    public static void exportBooks(List<Book> books, String filePath) throws Exception {
        // 使用 Try-with-resources 自动管理流关闭
        // 使用 FileOutputStream + OutputStreamWriter 处理中文编码
        try (FileOutputStream fos = new FileOutputStream(filePath);
             OutputStreamWriter osw = new OutputStreamWriter(fos, "UTF-8");
             BufferedWriter writer = new BufferedWriter(osw)) {

            // 🌟 高分细节：写入 UTF-8 BOM 头（防止用 Excel 打开时中文乱码）
            writer.write('\ufeff');

            // 1. 写入表头（CSV 用逗号分隔）
            writer.write("图书ID,书名,作者,价格,状态");
            writer.newLine(); // 换行

            // 2. 遍历图书数据写入
            for (Book b : books) {
                String statusStr = (b.getStatus() == 0) ? "可借阅" : "已借出";
                String line = b.getId() + "," + b.getBookName() + "," +
                        b.getAuthor() + "," + b.getPrice() + "," + statusStr;
                writer.write(line);
                writer.newLine();
            }
        }
    }
}