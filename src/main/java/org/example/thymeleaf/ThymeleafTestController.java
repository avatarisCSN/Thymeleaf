package org.example.thymeleaf;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@WebServlet(name = "webContext", value = "/web-context")
public class ThymeleafTestController extends HttpServlet {

    private TemplateEngine templateEngine;

    @Override
    public void init() {
        // Настройка резолвера шаблонов
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("text/html;charset=UTF-8");

        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "Денис");
        variables.put("items", new String[]{"яблоко", "банан", "груша"});

        JakartaServletWebApplication application = JakartaServletWebApplication.buildApplication(getServletContext());

        IWebExchange webExchange = application.buildExchange(req, resp);

//  WebContext
        WebContext context = new WebContext(
                webExchange,
                req.getLocale(),
                variables
        );

        templateEngine.process("hello", context, resp.getWriter());
    }
}