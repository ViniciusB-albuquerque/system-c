import java.io.*;
import java.util.*;
import java.util.concurrent.Semaphore;

public class FileSimilarity {

    // Total sum of all files
    static long totalSum = 0;

    static Semaphore mutex = new Semaphore(1);
    static Semaphore limite;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java Sum filepath1 filepath2 filepathN");
            System.exit(1);
        }

        limite = new Semaphore(args.length / 2);

        // Create a map to store the fingerprint for each file
        Map<String, List<Long>> fileFingerprints = new HashMap<>();

        // Calculate the fingerprint for each file
        Thread[] threads = new Thread[args.length];
        for (int i = 0; i < args.length; i++) {
            String path = args[i];
            threads[i] = new Thread(() -> {
                try {
                    limite.acquire();
                    List<Long> fingerprint = fileSum(path);
                    limite.release();
                    mutex.acquire();
                    fileFingerprints.put(path, fingerprint);
                    mutex.release();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        // Compare each pair of files
        int n = args.length;
        float[] scores = new float[n * n];
        List<Thread> pares = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int a = i;
                int b = j;
                Thread t = new Thread(() -> {
                    List<Long> fingerprint1 = fileFingerprints.get(args[a]);
                    List<Long> fingerprint2 = fileFingerprints.get(args[b]);
                    scores[a * n + b] = similarity(fingerprint1, fingerprint2);
                });
                pares.add(t);
                t.start();
            }
        }
        for (Thread t : pares) {
            t.join();
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                System.out.println("Similarity between " + args[i] + " and " + args[j] + ": " + (scores[i * n + j] * 100) + "%");
            }
        }

        // Printing totalSum
        System.out.println("Total sum: " + totalSum);
    }

    private static List<Long> fileSum(String filePath) throws Exception {
	Thread.sleep(1000); // emulating an additional delay of 1 second
        File file = new File(filePath);
        List<Long> chunks = new ArrayList<>();
        long soma = 0;
        try (FileInputStream inputStream = new FileInputStream(file)) {
            byte[] buffer = new byte[100];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                long sum = sum(buffer, bytesRead);
                chunks.add(sum);
                soma += sum;
            }
        }
        mutex.acquire();
        totalSum += soma;
        mutex.release();
        return chunks;
    }

    private static long sum(byte[] buffer, int length) {
        long sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Byte.toUnsignedInt(buffer[i]);
        }
        return sum;
    }

    private static float similarity(List<Long> base, List<Long> target) {
        int counter = 0;
        Map<Long, Integer> targetCount = new HashMap<>();
        for (Long value : target) {
            targetCount.put(value, targetCount.getOrDefault(value, 0) + 1);
        }

        for (Long value : base) {
            int c = targetCount.getOrDefault(value, 0);
            if (c > 0) {
                counter++;
                targetCount.put(value, c - 1);
            }
        }

        return (float) counter / base.size();
    }
}
