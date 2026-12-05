package hu;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public final class NetworkConfig {

    private static final String CONFIG_FILE = "network.properties";

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {

            properties.load(input);

        } catch (IOException e) {
            System.out.println("A konfigurációs fájl nem olvasható. " + "Alapértelmezett beállítások használata.");
        }
    }


    private NetworkConfig() {
    }


    public static String getServerIp() {
        return properties.getProperty("server.ip", "127.0.0.1").trim();
    }


    public static int getServerPort() {
        try {
            int port = Integer.parseInt(properties.getProperty("server.port", "5000").trim());

            if (port >= 1 && port <= 65535) {
                return port;
            }

        } catch (NumberFormatException e) {
            // Érvénytelen portszám.
        }

        System.out.println("Érvénytelen port. Alapértelmezett port: 5000");

        return 5000;
    }
}