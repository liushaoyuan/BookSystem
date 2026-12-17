package util;

import java.util.Scanner;

public class InputUtil {

    private static final Scanner SC = new Scanner(System.in);

    /** 读取非空字符串，书名带空格也不会被截断 */
    public static String readLine(String tip) {
        while (true) {
            System.out.print(tip);
            String s = SC.nextLine().trim();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("输入不能为空，请重新输入！");
        }
    }

    /** 读取整数，输错不崩，循环重输 */
    public static int readInt(String tip) {
        while (true) {
            System.out.print(tip);
            String s = SC.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("请输入合法数字！");
            }
        }
    }

    /** 读取价格，校验非负 */
    public static double readDouble(String tip) {
        while (true) {
            System.out.print(tip);
            String s = SC.nextLine().trim();
            try {
                double v = Double.parseDouble(s);
                if (v < 0) {
                    System.out.println("价格不能为负数！");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("请输入合法数字！");
            }
        }
    }

    public static void close() {
        SC.close();
    }
}