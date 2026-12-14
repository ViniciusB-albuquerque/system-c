import java.util.ArrayList;
import java.util.List;

class Buffer {
    private final List<Integer> data = new ArrayList<>();
    private final int capacidade = 50;
    private int produtores;

    public Buffer(int produtores) {
        this.produtores = produtores;
    }
    
    public synchronized void put(int value) throws InterruptedException {
        while (data.size() == capacidade) {
            wait();
        }
        data.add(value);
        System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
        notifyAll();
    }
    
    public synchronized int remove() {
        while (data.isEmpty() && produtores > 0) {
            try {
                wait();
            } catch (InterruptedException e) {
                return -1;
            }
        }
        if (!data.isEmpty()) {
            int value = data.remove(0);
            System.out.println("Removed: " + value + " | Buffer size: " + data.size());
            notifyAll();
            return value;
        }
        return -1;
    }

    public synchronized void fimProdutor() {
        produtores--;
        notifyAll();
    }
}
