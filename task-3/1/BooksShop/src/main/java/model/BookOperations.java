package model;

import java.util.List;

public interface BookOperations {
    void removeBook(Book book);
    void storeBook(Book book);
    void importBooks(List<Book> books);
    Book findBookById(int id);
    List<Book> getBooks(SortBook sort);
    String getBookDescription(Book book);
    List<Book> getUnsoldBooks(SortUnsoldBook sort);
}
