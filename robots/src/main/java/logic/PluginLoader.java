package logic;

import plugin.RobotPlugin;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ServiceLoader;

public class PluginLoader {
    public static RobotPlugin loadPlugin(File jarFile) throws Exception {
        // Получаем URL файла jar
        URL[] urls = { jarFile.toURI().toURL() };

        // Создаем ClassLoader для загрузки классов из этого jar
        URLClassLoader classLoader = new URLClassLoader(urls, RobotPlugin.class.getClassLoader());

        // Ищем реализации интерфейса RobotPlugin внутри jar через ServiceLoader
        ServiceLoader<RobotPlugin> serviceLoader = ServiceLoader.load(RobotPlugin.class, classLoader);

        for (RobotPlugin plugin : serviceLoader) {
            return plugin; // Возвращаем первый найденный плагин
        }

        throw new IllegalArgumentException("В JAR-файле не найден класс, реализующий интерфейс RobotPlugin");
    }
}