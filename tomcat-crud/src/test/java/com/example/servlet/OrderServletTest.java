package com.example.servlet;

import com.example.model.Order;
import com.example.repo.OrderRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.*;

public class OrderServletTest {

    @Test
    void testDoGet_ReturnsOrder() throws Exception {

        // Моки
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        OrderRepository mockRepo = mock(OrderRepository.class);

        // Запитуємо id=1
        when(req.getParameter("id")).thenReturn("1");

        // Підміняємо OrderRepository
        Order order = new Order();
        order.setId(1);
        order.setCost(50);

        when(mockRepo.find(1)).thenReturn(order);

        // Сервлет
        OrderServlet servlet = new OrderServlet();
        servlet.setRepository(mockRepo);

        // Writer для респонсу
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);

        // Викликаємо сервлет
        servlet.doGet(req, resp);

        // Перевірка
        verify(mockRepo, times(1)).find(1);

        String json = sw.toString();
        assert(json.contains("\"id\":1"));
    }
}
