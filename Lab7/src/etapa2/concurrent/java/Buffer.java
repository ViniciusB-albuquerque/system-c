import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class Buffer {
    private final List<Integer> data = new ArrayList<>();
    private final int capacidade = 50;
    private int produtores;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition naoCheio = lock.newCondition();
    private final Condition naoVazio = lock.newCondition();

    public Buffer(int produtores) {
        this.produtores = produtores;
    }
    
    public void put(int value) throws InterruptedException {
        lock.lock();
        try {
            while (data.size() == capacidade) {
                naoCheio.await();
            }
            data.add(value);
            System.out.println("Inserted: " + value + " | Buffer size: " + data.size());
            naoVazio.signal();
        } finally {
            lock.unlock();
        }
    }
    
    public int remove() {
        lock.lock();
        try {
            while (data.isEmpty() && produtores > 0) {
                naoVazio.await();
            }
            if (!data.isEmpty()) {
                int value = data.remove(0);
                System.out.println("Removed: " + value + " | Buffer size: " + data.size());
                naoCheio.signal();
                return value;
            }
            return -1;
        } catch (InterruptedException e) {
            return -1;
        } finally {
            lock.unlock();
        }
    }

    public void fimProdutor() {
        lock.lock();
        try {
            produtores--;
            naoVazio.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
