import java.util.Random;

// Класс моста
class Bridge {
    // 0 - пусто, 1 - север, 2 - юг
    private int direction = 0;
    private int carsOnBridge = 0;

    // Въезд на мост
    public synchronized void enter(int carDirection) {
        // Ждём, если на мосту машины другого направления
        while (carsOnBridge > 0 && direction != carDirection) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Если мост был пуст - задаём направление
        if (carsOnBridge == 0) {
            direction = carDirection;
        }

        carsOnBridge++;
        System.out.println(Thread.currentThread().getName() +
                " заехал. Машин на мосту: " + carsOnBridge);
    }

    // Съезд с моста
    public synchronized void exit() {
        carsOnBridge--;

        System.out.println(Thread.currentThread().getName() +
                " съехал. Осталось: " + carsOnBridge);

        // Если мост пуст - можно менять направление
        if (carsOnBridge == 0) {
            direction = 0;
            notifyAll();
        }
    }
}

// Класс машины
class Car extends Thread {
    private Bridge bridge;
    private int direction; // 1 - север, 2 - юг
    private static Random random = new Random();

    public Car(Bridge bridge, int direction, String name) {
        super(name);
        this.bridge = bridge;
        this.direction = direction;
    }

    @Override
    public void run() {
        try {
            // Подъезд к мосту
            Thread.sleep(random.nextInt(1000));

            bridge.enter(direction);

            // Едем по мосту
            Thread.sleep(random.nextInt(2000) + 1000);

            bridge.exit();

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Главный класс
public class Main {
    public static void main(String[] args) {
        Bridge bridge = new Bridge();

        // Создаём машины с двух сторон
        for (int i = 1; i <= 5; i++) {
            new Car(bridge, 1, "Север_" + i).start();
            new Car(bridge, 2, "Юг_" + i).start();
        }

        System.out.println("Начало движения...");
    }
}