package entity;

public class Book {
    private Integer id;
    private String bookName;
    private String author;
    private Double price;
    private Integer status; // 0可借阅 1已借出

    public Book() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    @Override
    public String toString() {
        return "Book{id=" + id + ", bookName='" + bookName + "', author='" + author
                + "', price=" + price + ", status=" + status + "}";
    }
}
