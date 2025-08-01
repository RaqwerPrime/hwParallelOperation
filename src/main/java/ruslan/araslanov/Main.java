package ruslan.araslanov;


import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class Main {
    public static final BlockingQueue<String> blockingQueueA = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<String> blockingQueueB = new ArrayBlockingQueue<>(100);
    public static final BlockingQueue<String> blockingQueueC = new ArrayBlockingQueue<>(100);

    private static final Object lockA = new Object();
    private static final Object lockB = new Object();
    private static final Object lockC = new Object();

    private static String maxAText = "";
    private static int maxACount = 0;
    private static String maxBText = "";
    private static int maxBCount = 0;
    private static String maxCText = "";
    private static int maxCCount = 0;

    public static void main(String[] args) throws InterruptedException {
        Thread generatorThread = new Thread(() -> {
            try {
                for (int i = 0; i < 10000; i++) {
                    String text = generateText("abc", 100000);
                    blockingQueueA.put(text);
                    blockingQueueB.put(text);
                    blockingQueueC.put(text);

                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread analizA = new Thread(() -> analyze(blockingQueueA, 'a'));
        Thread analizB = new Thread(() -> analyze(blockingQueueB, 'b'));
        Thread analizC = new Thread(() -> analyze(blockingQueueC, 'c'));

        generatorThread.start();
        analizA.start();
        analizB.start();
        analizC.start();

        generatorThread.join();
        analizA.join();
        analizB.join();
        analizC.join();

        System.out.println("Max 'a': " + maxACount + " в тексте: " + maxAText.substring(0, 50) + "...");
        System.out.println("Max 'b': " + maxBCount + " в тексте: " + maxBText.substring(0, 50) + "...");
        System.out.println("Max 'c': " + maxCCount + " в тексте: " + maxCText.substring(0, 50) + "...");

    }

    private static void analyze(BlockingQueue<String> queue, char target) {
        try {
            while (true) {
                String text = queue.poll(1, TimeUnit.SECONDS);
                if (text == null) break;

                int count = countChar(text, target);
                updateMax(text, count, target);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void updateMax(String text, int count, char target) {
        switch (target) {
            case 'a':
                synchronized (lockA) {
                    if (count > maxACount) {
                        maxACount = count;
                        maxAText = text;
                    }
                }
                break;
            case 'b':
                synchronized (lockB) {
                    if (count > maxBCount) {
                        maxBCount = count;
                        maxBText = text;
                    }
                }
                break;
            case 'c':
                synchronized (lockC) {
                    if (count > maxCCount) {
                        maxCCount = count;
                        maxCText = text;
                    }
                }
                break;
        }
    }

    private static int countChar(String text, char c) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == c) count++;
        }
        return count;
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}