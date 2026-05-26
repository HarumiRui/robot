package utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MathHelperTest {

    @Test
    void testDistance() {
        // Проверяем классический египетский треугольник (катеты 3 и 4, гипотенуза 5)
        double dist = MathHelper.distance(0, 0, 3, 4);
        assertEquals(5.0, dist, 0.0001, "Расстояние должно вычисляться по теореме Пифагора");

        // Расстояние между одной и той же точкой должно быть 0
        assertEquals(0.0, MathHelper.distance(10, 10, 10, 10), 0.0001);
    }

    @Test
    void testAngleTo() {
        // Точка находится строго справа
        assertEquals(0.0, MathHelper.angleTo(0, 0, 10, 0), 0.0001);

        // Точка находится строго снизу (в экранных координатах Y идет вниз)
        assertEquals(Math.PI / 2, MathHelper.angleTo(0, 0, 0, 10), 0.0001);

        // Точка находится строго слева
        assertEquals(Math.PI, Math.abs(MathHelper.angleTo(0, 0, -10, 0)), 0.0001);
    }

    @Test
    void testApplyLimits() {
        // Значение в пределах нормы
        assertEquals(5.0, MathHelper.applyLimits(5.0, 0.0, 10.0));

        // Значение меньше минимума
        assertEquals(0.0, MathHelper.applyLimits(-5.0, 0.0, 10.0));

        // Значение больше максимума
        assertEquals(10.0, MathHelper.applyLimits(15.0, 0.0, 10.0));
    }

    @Test
    void testAsNormalizedRadians() {
        // Угол уже в норме
        assertEquals(Math.PI / 2, MathHelper.asNormalizedRadians(Math.PI / 2), 0.0001);

        // Угол больше PI (например, 3 PI должно превратиться в PI)
        assertEquals(Math.PI, Math.abs(MathHelper.asNormalizedRadians(Math.PI * 3)), 0.0001);

        // Угол меньше -PI (например, -3 PI должно превратиться в -PI)
        assertEquals(Math.PI, Math.abs(MathHelper.asNormalizedRadians(-Math.PI * 3)), 0.0001);
    }
}