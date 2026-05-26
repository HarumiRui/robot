package logic;

import org.junit.jupiter.api.Test;
import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class PluginLoaderTest {

    @Test
    void testLoadPlugin_WithNonExistentFile_ShouldThrowException() {
        File fakeFile = new File("non_existent_plugin_123.jar");

        // Ожидаем, что загрузчик выбросит исключение при попытке загрузить несуществующий/невалидный JAR
        assertThrows(Exception.class, () -> {
            PluginLoader.loadPlugin(fakeFile);
        }, "Загрузчик должен выбрасывать исключение, если файл не найден или не содержит валидного плагина");
    }
}