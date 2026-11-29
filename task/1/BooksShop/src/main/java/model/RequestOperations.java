package model;

import java.util.List;

public interface RequestOperations {
    BookRequest findRequestById(int id);
    void importRequests(List<BookRequest> requests);
    void closeRequest(BookRequest request);
    void closeRequests(Book book);
    List<BookRequest> getRequests();
    List<RequestInfo> getRequests(SortRequest sort);
}
