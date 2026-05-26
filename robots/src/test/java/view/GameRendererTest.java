package view;

import logic.LidarScanner;
import model.Robot;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GameRendererTest {

    private GameRenderer renderer;
    private Graphics2D mockGraphics;
    private BufferedImage image;

    @BeforeEach
    public void setUp() {
        renderer = new GameRenderer();
        // Создаем виртуальный холст в памяти для тестов
        image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
        mockGraphics = image.createGraphics();
    }

    @Test
    @DisplayName("Методы отрисовки не должны падать при пустых данных")
    public void testRenderingDoesNotThrowExceptions() {
        Assertions.assertDoesNotThrow(() -> {
            renderer.drawSpaceObjects(mockGraphics, new ArrayList<>());
            renderer.drawLaserSmoke(mockGraphics, new ArrayList<>());
            renderer.drawRobot(mockGraphics, 100, 100, 0.0);
            renderer.drawTarget(mockGraphics, 150, 150);
            renderer.drawExplosion(mockGraphics, 200, 200, 10);
        }, "Отрисовка не должна выбрасывать исключения при валидных базовых аргументах");
    }

    @Test
    @DisplayName("Тест отрисовки лазера с виртуальным роботом")
    public void testDrawThickLaserRays() {
        Robot robot = new Robot();
        LidarScanner scanner = new LidarScanner();
        scanner.laserAlpha = 100; // Включаем лазер для рендера

        Assertions.assertDoesNotThrow(() -> {
            renderer.drawThickLaserRays(mockGraphics, robot, scanner, new ArrayList<>(), 800, 600);
        });
    }

    @Test
    @DisplayName("Тест отрисовки интерфейса (HUD)")
    public void testDrawGameUI() {
        Robot robot = new Robot();
        robot.score = 1250;
        robot.lives = 3;

        Assertions.assertDoesNotThrow(() -> {
            renderer.drawGameUI(mockGraphics, robot);
        }, "Отрисовка UI не должна падать с заполненными данными робота");
    }

    @Test
    @DisplayName("Тест отрисовки экрана окончания игры")
    public void testDrawGameOverScreen() {
        Assertions.assertDoesNotThrow(() -> {
            renderer.drawGameOverScreen(mockGraphics, 800, 600, 5000);
        }, "Отрисовка экрана Game Over не должна выбрасывать исключения");
    }

    @Test
    @DisplayName("Тест отрисовки буксируемых зеленых бриллиантов")
    public void testDrawTowedCargo() {
        Robot robot = new Robot();
        robot.positionX = 100;
        robot.positionY = 100;

        // Создаем ценный ресурс
        model.SpaceObject diamond = new model.SpaceObject(80, 80, 10, model.SpaceObject.Type.RESOURCE);
        robot.towedCargoList.add(new Robot.TowedItem(diamond, 80, 80));

        Assertions.assertDoesNotThrow(() -> {
            renderer.drawTowedCargo(mockGraphics, robot);
        }, "Отрисовка буксируемого груза не должна падать");
    }

}