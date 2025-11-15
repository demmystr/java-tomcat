package com.example.servlet;

import com.example.model.Order;
import com.example.repo.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.ServletException;

import java.io.IOException;

@WebServlet("/orders")
public class OrderServlet extends HttpServlet {

    private OrderRepository repo = new OrderRepository();
    private final ObjectMapper mapper = new ObjectMapper();

    public OrderServlet() {}

    public OrderServlet(OrderRepository repo) { // for tests
        this.repo = repo;
    }

    public void setRepository(OrderRepository repo) {
        this.repo = repo;
    }

    // --------------------------
    // CREATE
    // --------------------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        try {
            Order order = mapper.readValue(req.getInputStream(), Order.class);

            if (order == null || order.getId() == 0) {
                resp.setStatus(400);
                resp.getWriter().write("Invalid order: missing id");
                return;
            }

            repo.save(order);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write("Order created");

        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().write("Invalid JSON format");
        }
    }

    // --------------------------
    // READ
    // --------------------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String idStr = req.getParameter("id");

        if (idStr == null) {
            resp.setStatus(400);
            resp.getWriter().write("Missing parameter: id");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("Invalid id format");
            return;
        }

        Order order = repo.find(id);

        if (order == null) {
            resp.setStatus(404);
            resp.getWriter().write("Order not found");
            return;
        }

        resp.setContentType("application/json");
        mapper.writeValue(resp.getOutputStream(), order);
    }

    // --------------------------
    // UPDATE
    // --------------------------
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        try {
            Order order = mapper.readValue(req.getInputStream(), Order.class);

            if (order == null || order.getId() == 0) {
                resp.setStatus(400);
                resp.getWriter().write("Invalid order: missing id");
                return;
            }

            if (!repo.exists(order.getId())) {
                resp.setStatus(404);
                resp.getWriter().write("Order not found");
                return;
            }

            repo.save(order);

            resp.getWriter().write("Order updated");

        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().write("Invalid JSON format");
        }
    }

    // --------------------------
    // DELETE
    // --------------------------
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String idStr = req.getParameter("id");

        if (idStr == null) {
            resp.setStatus(400);
            resp.getWriter().write("Missing parameter: id");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("Invalid id format");
            return;
        }

        if (!repo.exists(id)) {
            resp.setStatus(404);
            resp.getWriter().write("Order not found");
            return;
        }

        repo.delete(id);

        resp.getWriter().write("Order deleted");
    }
}
