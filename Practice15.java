import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Practice15 {

    static Scanner scanner = new Scanner(System.in);
    static String filePath = "diary.txt";
    static DateTimeFormatter formatter;

    public static void main(String[] args) {
        setupDateTimeFormat();
        setupFileOnStart();

        while (true) {
            System.out.println("1. Додати запис");
            System.out.println("2. Прочитати записи");
            System.out.println("3. Видалити запис за датою");
            System.out.println("0. Вихід");
            System.out.print("Ваш вибір: ");
            int choice;

            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Помилка: Введено некоректний символ. Очікується число.\n");
                scanner.nextLine();
                continue;
            }

            if (choice == 1) {
                writeNote();
            } else if (choice == 2) {
                readNotes();
            } else if (choice == 3) {
                deleteNote();
            } else if (choice == 0) {
                handleExit();
                break;
            } else {
                System.out.println("Некоректний вибір. Спробуйте ще раз.\n");
            }
        }
    }

    private static void setupDateTimeFormat() {
        System.out.println("--- Налаштування формату дати та часу ---");
        System.out.println("1. Стандартний (dd.MM.yyyy HH:mm:ss)");
        System.out.println("2. Власний формат");
        System.out.print("Оберіть варіант: ");
        String option = scanner.nextLine();

        if (option.equals("2")) {
            System.out.print("Введіть ваш шаблон (наприклад, yyyy-MM-dd HH:mm): ");
            try {
                formatter = DateTimeFormatter.ofPattern(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Невірний формат! Встановлено стандартний.");
                formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
            }
        } else {
            formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        }
    }

    private static void setupFileOnStart() {
        System.out.println("\n1. Відновити існуючий щоденник з файлу");
        System.out.println("2. Створити новий щоденник");
        System.out.print("Ваш вибір: ");
        String op = scanner.nextLine();

        System.out.print("Введіть розташування/ім'я файлу (наприклад, diary.txt): ");
        filePath = scanner.nextLine();

        File file = new File(filePath);
        if (op.equals("1")) {
            if (!file.exists()) {
                System.out.println("[Файл не знайдено! Щоденник буде створено автоматично при першому записі]");
            } else {
                System.out.println("Щоденник успішно знайдено та підключено.");
            }
        } else {
            if (file.exists()) {
                file.delete();
            }
            System.out.println("Створено чистий щоденник.");
        }
    }

    public static void writeNote() {
        LocalDateTime now = LocalDateTime.now();
        String date = now.format(formatter);
        System.out.println("Таймстамп запису: " + date);

        System.out.print("Додайте новий запис: ");
        String message = scanner.nextLine();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write("[" + date + "] " + message + "\n");
            System.out.println("Запис успішно додано.\n");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл: " + e.getMessage() + "\n");
        }
    }

    public static void readNotes() {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[Щоденник порожній або файл ще не створено]\n");
            return;
        }

        System.out.println("\n--- Всі записи ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean hasNotes = false;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                hasNotes = true;
            }
            if (!hasNotes) {
                System.out.println("[Щоденник порожній]");
            }
            System.out.println("-------------------\n");
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage() + "\n");
        }
    }

    public static void deleteNote() {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[Щоденник порожній, немає чого видаляти]\n");
            return;
        }

        System.out.print("Введіть дату запису для видалення (повністю або фрагмент): ");
        String targetDate = scanner.nextLine();

        int totalLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            while (reader.readLine() != null) totalLines++;
        } catch (IOException e) {
            System.out.println("Помилка аналізу файлу: " + e.getMessage() + "\n");
            return;
        }

        String[] lines = new String[totalLines];
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            for (int i = 0; i < totalLines; i++) {
                lines[i] = reader.readLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка читання для видалення: " + e.getMessage() + "\n");
            return;
        }

        boolean removed = false;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                if (line != null && line.contains("[" + targetDate + "]")) {
                    removed = true;
                    continue;
                }
                if (line != null) {
                    writer.write(line + "\n");
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка перезапису файлу: " + e.getMessage() + "\n");
            return;
        }

        if (removed) {
            System.out.println("Запис успішно видалено.\n");
        } else {
            System.out.println("Запис із такою датою не знайдено.\n");
        }
    }

    public static void handleExit() {
        System.out.println("Роботу завершено. До побачення!");
    }
}