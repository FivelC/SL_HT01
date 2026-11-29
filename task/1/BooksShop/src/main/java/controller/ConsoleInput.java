package controller;

import reflection.di.Singleton;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.time.format.DateTimeParseException;


@Singleton
public class ConsoleInput implements Input {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    @Override
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите число");
            }
        }
    }

    @Override
    public <T> T choose(String title, List<T> options) {
        if (options.isEmpty()) {
            System.out.println("Список пуст");
            return null;
        }
        System.out.println(title);
        for (int i = 0; i < options.size(); i++) {
            System.out.println(i + ": " + options.get(i));
        }
        while (true) {
            int index = readInt("Ваш выбор: ");
            if (index >= 0 && index < options.size()) {
                return options.get(index);
            }
            System.out.println("Нет такого пункта");
        }
    }

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    @Override
    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return LocalDate.parse(line, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Неверная дата, формат: дд.мм.гггг");
            }
        }
    }
}
