package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpaceObjectTest {

    @Test
    @DisplayName("Проверка корректного создания космического объекта")
    void testSpaceObjectCreation() {
        // Создаем зеленый бриллиант
        SpaceObject diamond = new SpaceObject(150.5, 200.0, 15.0, SpaceObject.Type.RESOURCE);

        assertEquals(150.5, diamond.x, "Координата X должна совпадать");
        assertEquals(200.0, diamond.y, "Координата Y должна совпадать");
        assertEquals(15.0, diamond.radius, "Радиус должен совпадать");
        assertEquals(SpaceObject.Type.RESOURCE, diamond.type, "Тип объекта должен быть RESOURCE");
    }
}