package controller;

import java.time.LocalDate;
import java.util.List;

public interface Input {
    String readLine(String prompt);
    int readInt(String prompt);
    <T> T choose(String title, List<T> options);
    LocalDate readDate(String prompt);
}
