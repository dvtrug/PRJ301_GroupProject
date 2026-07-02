package com.mycompany.groupproject.controller;

import com.mycompany.groupproject.dao.SupplierDAO;
import com.mycompany.groupproject.model.Supplier;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "SupplierServlet", urlPatterns = {"/suppliers"})
public class SupplierServlet extends HttpServlet {

    private SupplierDAO supplierDAO = new SupplierDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "delete":
                    deleteSupplier(request, response);
                    break;
                case "list":
                default:
                    listSuppliers(request, response);
                    break;
            }
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "insert":
                    insertSupplier(request, response);
                    break;
                case "update":
                    updateSupplier(request, response);
                    break;
                default:
                    listSuppliers(request, response);
                    break;
            }
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    private void listSuppliers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Supplier> listSupplier = supplierDAO.getAllSuppliers();
        request.setAttribute("listSupplier", listSupplier);
        request.getRequestDispatcher("supplier.jsp").forward(request, response);
    }

    private void insertSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("suppliername");
        
        if (name == null || name.length() < 5 || name.length() > 50) {
            request.setAttribute("error", "Supplier name must be 5-50 characters.");
            listSuppliers(request, response);
            return;
        }

        Supplier newSupplier = new Supplier(name);
        supplierDAO.insert(newSupplier);
        response.sendRedirect("suppliers");
    }

    private void updateSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("suppliername");

        if (name == null || name.length() < 5 || name.length() > 50) {
            request.setAttribute("error", "Supplier name must be 5-50 characters.");
            listSuppliers(request, response);
            return;
        }

        Supplier supplier = new Supplier(name);
        supplier.setId(id);
        supplierDAO.update(supplier);
        response.sendRedirect("suppliers");
    }

    private void deleteSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        supplierDAO.delete(id);
        response.sendRedirect("suppliers");
    }
}
