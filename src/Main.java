import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/* --------- Observer + Subject --------- */
interface Observer {
    void update(double temperature);
}

interface Subject {
    void addObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers();
}

/* --------- WeatherStation --------- */
class WeatherStation implements Subject, Runnable {
    private final List<Observer> observers = new ArrayList<>();
    private double temperature;
    private final double minTemp = -10;
    private final double maxTemp = 35;
    private boolean running = true;

    public WeatherStation() {
        this.temperature = ThreadLocalRandom.current().nextDouble(minTemp, maxTemp);
    }

    @Override
    public void addObserver(Observer o) { observers.add(o); }
    @Override
    public void removeObserver(Observer o) { observers.remove(o); }
    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(temperature);
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(ThreadLocalRandom.current().nextInt(1000, 5000));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            // change temperature +/-1
            double change = ThreadLocalRandom.current().nextDouble(-1, 1);
            temperature = Math.max(minTemp, Math.min(maxTemp, temperature + change));
            notifyObservers();
        }
    }

    public void stop() {
        running = false;
    }
}

/* --------- Observers --------- */
class ConsoleObserver implements Observer {
    private final String name;
    public ConsoleObserver(String name) { this.name = name; }
    @Override
    public void update(double temp) {
        System.out.printf("[%s] Current temperature: %.1f °C%n", name, temp);
    }
}

class AlertObserver implements Observer {
    @Override
    public void update(double temp) {
        if (temp < 0) {
            System.out.println("[ALERT] Freezing temperatures!");
        } else if (temp > 30) {
            System.out.println("[ALERT] Heatwave warning!");
        }
    }
}

/* --------- Main --------- */
public class Main {
    public static void main(String[] args) {
        WeatherStation station = new WeatherStation();

        Observer obs1 = new ConsoleObserver("Display 1");
        Observer obs2 = new ConsoleObserver("Display 2");
        Observer alert = new AlertObserver();

        station.addObserver(obs1);
        station.addObserver(obs2);
        station.addObserver(alert);

        Thread stationThread = new Thread(station);
        stationThread.start();

        try {
            Thread.sleep(15000); // run for 15 sec
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n--- Removing Display 2 ---\n");
        station.removeObserver(obs2);

        try {
            Thread.sleep(10000); // run 10 more sec
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        station.stop();
    }
}
