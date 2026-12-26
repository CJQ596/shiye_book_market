package com.nchu.bookmarket.servlet;

import com.nchu.bookmarket.util.CaptchaUtil;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;

/**
 * 自定义验证码 Servlet：Java2D 生成 120×44 的 PNG，带干扰线、曲线和噪点。
 */
public class CaptchaServlet extends HttpServlet {
    private static final int WIDTH = 120;
    private static final int HEIGHT = 44;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Color[] INK_COLORS = {
            new Color(0x184B3E), new Color(0x1C3C62), new Color(0x7A3428),
            new Color(0x594414), new Color(0x384C3B), new Color(0x6B2E4C)
    };

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String code = CaptchaUtil.generateCode();
        request.getSession(true).setAttribute(CaptchaUtil.SESSION_KEY, code);

        response.setContentType("image/png");
        response.setHeader("Content-Type", "image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setHeader("X-Content-Type-Options", "nosniff");

        BufferedImage image = createImage(code);
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private BufferedImage createImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(0xFA, 0xF3, 0xE4), WIDTH, HEIGHT, new Color(0xEA, 0xDD, 0xC4)));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            // 干扰曲线
            g.setStroke(new BasicStroke(1.5f));
            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(80, 70, 55, 70 + RANDOM.nextInt(50)));
                QuadCurve2D curve = new QuadCurve2D.Double(
                        RANDOM.nextInt(30) - 5, RANDOM.nextInt(HEIGHT),
                        RANDOM.nextInt(80) + 20, RANDOM.nextInt(HEIGHT),
                        WIDTH - RANDOM.nextInt(30) + 5, RANDOM.nextInt(HEIGHT));
                g.draw(curve);
            }
            // 干扰直线
            for (int i = 0; i < 3; i++) {
                g.setColor(new Color(90, 75, 55, 55 + RANDOM.nextInt(40)));
                g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT),
                        RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
            }

            Font font = new Font(Font.SANS_SERIF, Font.BOLD, 29);
            for (int i = 0; i < code.length(); i++) {
                Graphics2D gc = (Graphics2D) g.create();
                int x = 10 + i * 26 + RANDOM.nextInt(3);
                int y = 31 + RANDOM.nextInt(5);
                double angle = Math.toRadians(RANDOM.nextInt(25) - 12);
                gc.rotate(angle, x + 9, y - 9);
                gc.setFont(font);
                gc.setColor(INK_COLORS[RANDOM.nextInt(INK_COLORS.length)]);
                gc.drawString(String.valueOf(code.charAt(i)), x, y);
                gc.dispose();
            }

            // 噪点
            for (int i = 0; i < 55; i++) {
                g.setColor(new Color(80, 65, 45, 45 + RANDOM.nextInt(65)));
                int x = RANDOM.nextInt(WIDTH);
                int y = RANDOM.nextInt(HEIGHT);
                int r = 1 + RANDOM.nextInt(2);
                g.fillOval(x, y, r, r);
            }
            g.setColor(new Color(120, 95, 65, 80));
            g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);
        } finally {
            g.dispose();
        }
        return image;
    }
}
