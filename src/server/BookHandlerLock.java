package server;

public class BookHandlerLock {
    // 并发借书/还书/增删时使用的全局锁
    public static final Object LOCK = new Object();
}