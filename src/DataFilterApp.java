import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataFilterApp {
    private static String resultPath = "";              // Путь для выходных файлов
    private static String prefix = "";                  // Префикс для имён выходных файлов
    private static boolean appendMod = false;           // Режим добавления/перезапись
    private static boolean checkStats = false;          // Флаг показа статистики
    private static boolean isFullStatistics = false;    // Тип статистики: полная/краткая

    private static final String INTEGERS_PATH = "integers.txt";
    private static final String FLOATS_PATH = "floats.txt";
    private static final String STRINGS_PATH = "strings.txt";

    public static void main(String[] args) {
        if (args.length == 0){
            System.out.println("Параметры запуска не обнаружены!");
            return;
        }

        // Разбор параметров запуска и получение входных файлов
        List<String> inputPaths = getInputPaths(args);
        if (inputPaths.isEmpty()) return;

        // Коллекции для хранения данных по типам
        List<Long> integers = new ArrayList<>();
        List<Double> floats = new ArrayList<>();
        List<String> strings = new ArrayList<>();

        // Заполнение коллекций данными из входных файлов
        fillListsFromPaths(inputPaths, integers, floats, strings);

        // Запись результатов в выходные файлы
        writeListToPath(integers, INTEGERS_PATH);
        writeListToPath(floats, FLOATS_PATH);
        writeListToPath(strings, STRINGS_PATH);

        // Вывод статистики(если указан флаг)
        if (checkStats) {
            printIntegersStats(integers);
            printFloatsStats(floats);
            printStringsStats(strings);
        }
    }

    // Разбор параметров запуска и получение входных файлов
    private static List<String> getInputPaths(String[] args) {
        List<String> inputPaths = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            try {
                switch (args[i]) {
                    case "-o":
                        resultPath = args[i + 1];
                        break;
                    case "-p":
                        prefix = args[i + 1];
                        break;
                    case "-a":
                        appendMod = true;
                        break;
                    case "-f":
                        checkStats = true;
                        isFullStatistics = true;
                        break;
                    case "-s":
                        checkStats = true;
                        isFullStatistics = false;
                        break;
                    default:
                        if (i > 0) {
                            if (!args[i - 1].equals("-o") && !args[i - 1].equals("-p")) {
                                inputPaths.add(args[i]);
                            }
                        } else {
                            inputPaths.add(args[i]);
                        }
                }
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("Неправильная сигнатура параметров запуска!");
                return Collections.emptyList();
            }
        }
        return inputPaths;
    }

    // Чтение входных файлов и распределение данных по соответствующим коллекциям
    private static void fillListsFromPaths(List<String> inputPaths, List<Long> integers, List<Double> floats, List<String> strings){
        for (String inputPath : inputPaths) {
            try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    try {
                        long aLong = Long.parseLong(line);
                        integers.add(aLong);
                    } catch (NumberFormatException e) {
                        try {
                            double aDouble = Double.parseDouble(line);
                            floats.add(aDouble);
                        } catch (NumberFormatException ex) {
                            strings.add(line);
                        }
                    }
                }

            } catch (FileNotFoundException e) {
                System.out.println("Файл с входными данными не найден!: " + inputPath);
            } catch (IOException e) {
                System.out.println("Ошибка I/O операции, во время попытки чтения: " + inputPath);
            }
        }
    }

    // Запись данных в файл соответствующего типа
    private static void writeListToPath(List<?> list, String toPath) {
        if (list.isEmpty()) return;
        String path = resultPath.isEmpty()? prefix + toPath : resultPath + File.separator + prefix + toPath;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, appendMod))) {
            for (var l : list) {
                writer.write(String.valueOf(l));
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Ошибка I/O операции во время попытки записи в: " + path);
        }
    }

    // Вывод статистики для целых чисел
    private static void printIntegersStats(List<Long> list){
        if (list.isEmpty()) return;

        String stats = String.format("Файл %s: всего записей = %d;", INTEGERS_PATH, list.size());
        if (isFullStatistics){
            long max = Long.MIN_VALUE;
            long min = Long.MAX_VALUE;
            long sum = 0;
            for (long current : list) {
                sum += current;
                if (current > max) {
                    max = current;
                }
                if (current < min) {
                    min = current;
                }
            }
            double avg = (double) sum / list.size();
            stats += String.format(" max = %d; min = %d; avg = %.2f; sum = %d", max, min, avg, sum);
        }
        System.out.println(stats);
    }

    // Вывод статистики для вещественных чисел
    private static void printFloatsStats(List<Double> list){
        if (list.isEmpty()) return;

        String stats = String.format("Файл %s: всего записей = %d;", FLOATS_PATH, list.size());
        if (isFullStatistics){
            double max = -Double.MAX_VALUE;
            double min = Double.MAX_VALUE;
            double sum = 0;
            for (double current : list) {
                sum += current;
                if (current > max) {
                    max = current;
                }
                if (current < min) {
                    min = current;
                }
            }
            double avg = sum / list.size();
            stats += String.format(" max = %f; min = %f; avg = %.2f; sum = %f", max, min, avg, sum);
        }
        System.out.println(stats);
    }

    // Вывод статистики для строк
    private static void printStringsStats(List<String> list){
        if (list.isEmpty()) return;

        String stats = String.format("Файл %s: всего записей = %d;", STRINGS_PATH, list.size());
        if (isFullStatistics){
            int maxLength = Integer.MIN_VALUE;
            int minLength = Integer.MAX_VALUE;
            for (String s : list){
                int length = s.length();
                if (length > maxLength){
                    maxLength = length;
                }
                if (length < minLength){
                    minLength = length;
                }
            }
            stats += String.format(" maxLength = %d; minLength = %d;", maxLength, minLength);
        }
        System.out.println(stats);
    }
}