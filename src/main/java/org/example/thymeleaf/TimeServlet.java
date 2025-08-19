package org.example.thymeleaf;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;

@WebServlet(name = "time", value = "/time")
public class TimeServlet extends HttpServlet {
    private TemplateEngine engine;
    public void init() {
        // Настройка резолвера шаблонов
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");   // папка в resources
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");

        // 1️⃣ Получаем timezone из query-параметра
        String tzParam = req.getParameter("timezone");

        // 2️⃣ Если нет параметра, ищем в Cookie
        if (tzParam == null) {
            Cookie[] cookies = req.getCookies();
            if (cookies != null) {
                Optional<Cookie> cookie = Arrays.stream(cookies)
                        .filter(c -> "lastTimezone".equals(c.getName()))
                        .findFirst();
                tzParam = cookie.map(c -> URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8))
                        .orElse("UTC");
            } else {
                tzParam = "UTC";
            }
        }

        // 3️⃣ Парсим смещение часового пояса
        ZoneOffset offset;
        try {
            if (tzParam.startsWith("UTC")) {
                String sign = tzParam.substring(3, 4); // + или -
                String hours = tzParam.substring(4);
                offset = ZoneOffset.of(sign + hours);
            } else {
                offset = ZoneOffset.UTC;
                tzParam = "UTC";
            }
        } catch (Exception e) {
            offset = ZoneOffset.UTC;
            tzParam = "UTC";
        }

        // 4️⃣ Сохраняем валидный timezone в Cookie (с кодированием)
        String encodedTz = URLEncoder.encode(tzParam, StandardCharsets.UTF_8);
        Cookie cookie = new Cookie("lastTimezone", encodedTz);
        cookie.setMaxAge(30 * 24 * 60 * 60); // 30 дней
        cookie.setPath("/");
        resp.addCookie(cookie);

        // 5️⃣ Вычисляем время и форматируем
        OffsetDateTime now = OffsetDateTime.now(offset);
        String formattedTime = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'XXX"));

        // 6️⃣ Подготовка Thymeleaf Context
        Context context = new Context();
        context.setVariable("timezone", tzParam);
        context.setVariable("currentTime", formattedTime);

        // 7️⃣ Рендеринг шаблона
        engine.process("time", context, resp.getWriter());


    }
}

