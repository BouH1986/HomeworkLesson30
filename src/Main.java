import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
    public static final int WORDS = 5; //100_000
    public static final int STRINGS = 10; //10_000
    public static final int BUFFER = 2; //100

    public static AtomicInteger countA = new AtomicInteger(0);
    public static AtomicInteger countB = new AtomicInteger(0);
    public static AtomicInteger countC = new AtomicInteger(0);

    public static BlockingQueue<String[]> textA = new ArrayBlockingQueue<>(BUFFER);
    public static BlockingQueue<String[]> textB = new ArrayBlockingQueue<>(BUFFER);
    public static BlockingQueue<String[]> textC = new ArrayBlockingQueue<>(BUFFER);

    public static void main(String[] args) throws InterruptedException {
        Thread generic = new Thread(() -> {
            Random rnd = new Random();
            for (int i = 0; i < STRINGS; i++) {
                try {
                    String[] texts = new String[WORDS];
                    for (int j = 0; j < texts.length; j++) {
                        texts[j] = generateText("abc", 3 + rnd.nextInt(3));
                    }
                    textA.put(texts);
                    textB.put(texts);
                    textC.put(texts);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });

        Thread threadA = new Thread(() -> {
            for (int i = 0; i < STRINGS; i++) {
                try {
                    counts('a', textA.take(), countA);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });

        Thread threadB = new Thread(() -> {
            for (int i = 0; i < STRINGS; i++) {
                try {
                    counts('b', textB.take(), countB);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });

        Thread threadC = new Thread(() -> {
            for (int i = 0; i < STRINGS; i++) {
                try {
                    counts('c', textC.take(), countC);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });

        generic.start();
        threadA.start();
        threadB.start();
        threadC.start();
        generic.join();
        threadA.join();
        threadB.join();
        threadC.join();

        System.out.println(" countA="+countA.get() + "\n countB=" + countB.get() + "\n countC=" + countC.get());
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    static void counts(char ch, String[] strArr, AtomicInteger ai) {
        int cnt = 0;
        for (String str : strArr) {
            for (int i = 0; i < str.length(); i++) {
                if (ch == str.charAt(i)) {
                    cnt++;
                }
            }
        }
        if (ai.get() < cnt) ai.set(cnt);
    }
}