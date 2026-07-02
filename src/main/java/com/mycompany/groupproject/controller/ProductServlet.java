package com.mycompany.groupproject.controller;

import com.mycompany.groupproject.dao.ProductDAO;
import com.mycompany.groupproject.dao.SupplierDAO;
import com.mycompany.groupproject.model.Product;
import com.mycompany.groupproject.model.Supplier;
import com.mycompany.groupproject.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet(name = "ProductServlet", urlPatterns = {"/products"})
public class ProductServlet extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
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
                    deleteProduct(request, response);
                    break;
                case "list":
                default:
                    listProducts(request, response);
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
                    insertProduct(request, response);
                    break;
                case "update":
                    updateProduct(request, response);
                    break;
                default:
                    listProducts(request, response);
                    break;
            }
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    private void listProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        request.setAttribute("suppliers", suppliers);

        if (user.getRole() == 1) { // Manager
            List<Product> listProduct = productDAO.getTop5Products();
            request.setAttribute("listProduct", listProduct);
        } else { // Staff
            int page = 1;
            int recordsPerPage = 5;
            if(request.getParameter("page") != null) {
                page = Integer.parseInt(request.getParameter("page"));
            }
            int firstResult = (page - 1) * recordsPerPage;
            
            List<Product> listProduct = productDAO.getProducts(firstResult, recordsPerPage);
            long totalRecords = productDAO.getTotalProductsCount();
            int noOfPages = (int) Math.ceil(totalRecords * 1.0 / recordsPerPage);
            
            request.setAttribute("listProduct", listProduct);
            request.setAttribute("noOfPages", noOfPages);
            request.setAttribute("currentPage", page);
        }
        
        request.getRequestDispatcher("product.jsp").forward(request, response);
    }

    private void insertProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String productid = request.getParameter("productid");
        String name = request.getParameter("name");
        String priceStr = request.getParameter("price");
        String supplierIdStr = request.getParameter("supplier_id");

        if (!validateProductInput(productid, name, priceStr, supplierIdStr, request)) {
            listProducts(request, response);
            return;
        }

        if (productDAO.findByProductId(productid) != null) {
            request.setAttribute("error", "Product ID '" + productid + "' already exists.");
            listProducts(request, response);
            return;
        }

        float price = Float.parseFloat(priceStr);
        int supplierId = Integer.parseInt(supplierIdStr);
        Supplier supplier = supplierDAO.findById(supplierId);

        Product newProduct = new Product(productid, name, price, supplier, new Date(), new Date(), user.getUsername());
        productDAO.insert(newProduct);
        response.sendRedirect("products");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        int id = Integer.parseInt(request.getParameter("id"));
        Product existingProduct = productDAO.findById(id);

        if (!existingProduct.getCreatedBy().equals(user.getUsername())) {
            request.setAttribute("error", "You can only update products you created.");
            listProducts(request, response);
            return;
        }

        String productid = request.getParameter("productid");
        String name = request.getParameter("name");
        String priceStr = request.getParameter("price");
        String supplierIdStr = request.getParameter("supplier_id");

        if (!validateProductInput(productid, name, priceStr, supplierIdStr, request)) {
            listProducts(request, response);
            return;
        }

        Product duplicateCheck = productDAO.findByProductId(productid);
        if (duplicateCheck != null && duplicateCheck.getId() != id) {
            request.setAttribute("error", "Product ID '" + productid + "' already exists for another product.");
            listProducts(request, response);
            return;
        }

        float price = Float.parseFloat(priceStr);
        int supplierId = Integer.parseInt(supplierIdStr);
        Supplier supplier = supplierDAO.findById(supplierId);

        existingProduct.setProductid(productid);
        existingProduct.setName(name);
        existingProduct.setPrice(price);
        existingProduct.setSupplier(supplier);
        existingProduct.setUpdatedAt(new Date());

        productDAO.update(existingProduct);
        response.sendRedirect("products");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        int id = Integer.parseInt(request.getParameter("id"));
        Product existingProduct = productDAO.findById(id);

        if (existingProduct != null && existingProduct.getCreatedBy().equals(user.getUsername())) {
            productDAO.delete(id);
        } else {
            request.setAttribute("error", "You can only delete products you created.");
            listProducts(request, response);
            return;
        }
        response.sendRedirect("products");
    }
    
    private boolean validateProductInput(String productid, String name, String priceStr, String supplierIdStr, HttpServletRequest request) {
        if (productid == null || productid.trim().isEmpty()) {
            request.setAttribute("error", "Product ID cannot be empty.");
            return false;
        }
        if (name == null || name.length() < 5 || name.length() > 50) {
            request.setAttribute("error", "Name must be 5-50 characters.");
            return false;
        }
        try {
            float price = Float.parseFloat(priceStr);
            if (price < 0) {
                request.setAttribute("error", "Price must be >= 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid price.");
            return false;
        }
        if (supplierIdStr == null || supplierIdStr.isEmpty()) {
            request.setAttribute("error", "Supplier must not be null.");
            return false;
        }
        return true;
    }
}
