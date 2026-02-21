package src.util;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Settings {
    private static Properties prop = new Properties();
    private static String ip;
    private static String port;
    private static String dbname;
    private static String user;
    private static String password;

    public static void initProperties() {
        try {
            prop.load(new FileInputStream("config.properties"));
            ip = prop.getProperty("ip");
            port = prop.getProperty("port");
            dbname = prop.getProperty("dbname");
            user = prop.getProperty("user");
            password = prop.getProperty("password");
        } catch (IOException e) {
            Util.mensajeError("This file does not exist");
        }
    }

    public static void saveProperties(String ip, String port, String dbname, String user, String password) {
        prop.setProperty("ip", ip);
        prop.setProperty("port", port);
        prop.setProperty("dbname", dbname);
        prop.setProperty("user", user);
        prop.setProperty("password", password);

        try {
            prop.store(new FileOutputStream("config.properties"), null);
            Settings.initProperties();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getIp() {
        return ip;
    }

    public static String getPort() {
        return port;
    }

    public static String getDbname() {
        return dbname;
    }

    public static String getUser() {
        return user;
    }

    public static String getPassword() {
        return password;
    }
}
