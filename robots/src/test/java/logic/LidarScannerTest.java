package logic;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LidarScannerTest {

    private LidarScanner scanner;
    private static final double EPSILON = 0.0001;

    @BeforeEach
    public void setUp() {
        scanner = new LidarScanner();
    }

    @Test
    @DisplayName("Проверка затухания лазера и прогресса луча")
    public void testLaserAnimationUpdate() {
        // Задаем начальное состояние лазера
        scanner.laserAlpha = 50;
        scanner.laserProgress = 0.5;

        scanner.updateLaserAndSmokeAnimations();

        // Альфа должна уменьшиться на LASER_FADE_SPEED (8)
        Assertions.assertEquals(42, scanner.laserAlpha);
        // Прогресс должен увеличиться на LASER_SPEED (0.08)
        Assertions.assertEquals(0.58, scanner.laserProgress, EPSILON);
    }

    @Test
    @DisplayName("Проверка нижних лимитов анимации лазера")
    public void testLaserAnimationLimits() {
        // Задаем значения близкие к пределам
        scanner.laserAlpha = 5; // Меньше чем LASER_FADE_SPEED
        scanner.laserProgress = 0.95;

        scanner.updateLaserAndSmokeAnimations();

        // Альфа не должна уйти в минус
        Assertions.assertEquals(0, scanner.laserAlpha);
        // Прогресс не должен превысить 1.0
        Assertions.assertEquals(1.0, scanner.laserProgress, EPSILON);
    }

    @Test
    @DisplayName("Проверка жизненного цикла частиц дыма (LaserSmoke)")
    public void testSmokeLifecycle() {
        LidarScanner.LaserSmoke smoke = new LidarScanner.LaserSmoke(100, 100, 10);
        smoke.alpha = 2; // Дыму осталось жить 1 такт (2 - 4 <= 0)

        scanner.laserSmokes.add(smoke);
        Assertions.assertEquals(1, scanner.laserSmokes.size());

        scanner.updateLaserAndSmokeAnimations();

        // Частица дыма должна быть удалена из списка, так как её альфа стала <= 0
        Assertions.assertTrue(scanner.laserSmokes.isEmpty(), "Мертвые частицы должны удаляться из списка");
    }
}