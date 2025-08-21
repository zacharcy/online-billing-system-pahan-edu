package com.pahanaedu;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Main Controller for the Pahana Edu Online Billing System.
 * This class handles all web requests and orchestrates the flow between
 * the web pages and the service layer.
 */
@Controller
public class MainController {

    @Autowired
    private PahanaService pahanaService;

    /**
     * Handles the root URL and redirects to the login page.
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    /**
     * Displays the login page.
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    /**
     * Handles user login authentication.
     */
    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        RedirectAttributes redirectAttributes) {
        if (pahanaService.validateUser(username, password)) {
            // Correct credentials, redirect to the menu page.
            return "redirect:/menu";
        } else {
            // Incorrect credentials, redirect back to the login page with an 'error' query parameter.
            return "redirect:/login?error";
        }
    }

    /**
     * Displays the menu page after successful login.
     * This method is now correctly mapped to the /menu URL.
     */
    @GetMapping("/menu")
    public String showMenu() {
        return "menu";
    }

    /**
     * Displays the help section page.
     */
    @GetMapping("/help")
    public String showHelpPage() {
        return "help";
    }

    /**
     * Displays the customers page and lists all customers.
     */
    @GetMapping("/customers")
    public String showCustomers(Model model) {
        try {
            List<Customer> customers = pahanaService.getAllCustomers();
            model.addAttribute("customers", customers);
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving customer data: " + e.getMessage());
            return "error";
        }
        // Corrected return value to match the HTML file name.
        return "show-customers";
    }

    /**
     * Displays the add new customer form.
     */
    @GetMapping("/customers/add")
    public String showAddCustomerForm() {
        return "add-customer";
    }

    /**
     * Handles the submission of the add new customer form.
     */
    @PostMapping("/customers/add")
    public String addCustomer(@RequestParam("account_number") String accountNumber,
                              @RequestParam("name") String name,
                              @RequestParam("address") String address,
                              @RequestParam("phone") String phone,
                              @RequestParam("units_consumed") int unitsConsumed,
                              RedirectAttributes redirectAttributes) {
        try {
            pahanaService.addCustomer(accountNumber, name, address, phone, unitsConsumed);
            redirectAttributes.addFlashAttribute("success", "Customer added successfully!");
        } catch (SQLException e) {
            redirectAttributes.addFlashAttribute("error", "Error adding customer: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    /**
     * Handles the deletion of a customer.
     * This method is new and handles the /customers/delete endpoint.
     */
    @PostMapping("/customers/delete")
    public String deleteCustomer(@RequestParam("accountNumber") String accountNumber, RedirectAttributes redirectAttributes) {
        try {
            pahanaService.deleteCustomer(accountNumber);
            redirectAttributes.addFlashAttribute("success", "Customer deleted successfully!");
        } catch (SQLException e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting customer: " + e.getMessage());
        }
        return "redirect:/customers";
    }

    /**
     * Displays the items page and lists all items.
     */
    @GetMapping("/items")
    public String showItems(Model model) {
        try {
            List<Item> items = pahanaService.getAllItems();
            model.addAttribute("items", items);
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving item data: " + e.getMessage());
            return "error";
        }
        // Corrected return value to match the HTML file name.
        return "show-items";
    }

    /**
     * Displays the form to delete an item.
     * This is the new method to handle GET requests for the delete form.
     */
    @GetMapping("/items/delete-form")
    public String showDeleteItemForm(Model model) {
        try {
            List<Item> items = pahanaService.getAllItems();
            model.addAttribute("items", items);
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving item data: " + e.getMessage());
            return "error";
        }
        return "delete-item";
    }
    
    /**
     * Handles the deletion of an item.
     */
    @PostMapping("/items/delete")
    public String deleteItem(@RequestParam("itemId") int itemId, RedirectAttributes redirectAttributes) {
        try {
            pahanaService.deleteItem(itemId);
            redirectAttributes.addFlashAttribute("success", "Item deleted successfully!");
        } catch (SQLException e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting item: " + e.getMessage());
        }
        return "redirect:/items";
    }

    /**
     * Displays the add new item form.
     */
    @GetMapping("/items/add")
    public String showAddItemForm() {
        return "add-item";
    }

    /**
     * Handles the submission of the add new item form.
     */
    @PostMapping("/items/add")
    public String addItem(@RequestParam("name") String name,
                          @RequestParam("price") double price,
                          RedirectAttributes redirectAttributes) {
        try {
            pahanaService.addItem(name, price);
            redirectAttributes.addFlashAttribute("success", "Item added successfully!");
        } catch (SQLException e) {
            redirectAttributes.addFlashAttribute("error", "Error adding item: " + e.getMessage());
        }
        return "redirect:/items";
    }

    /**
     * Displays the bills page and lists all bills.
     */
    @GetMapping("/bills")
    public String showBills(Model model) {
        try {
            List<Bill> bills = pahanaService.getAllBills();
            model.addAttribute("bills", bills);
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving bills data: " + e.getMessage());
            return "error";
        }
        // Correct return value to match the HTML file name.
        return "bills";
    }

    /**
     * Displays the bill generation page, listing customers and items.
     */
    @GetMapping("/bills/generate")
    public String showGenerateBill(Model model) {
        try {
            model.addAttribute("customers", pahanaService.getAllCustomers());
            model.addAttribute("items", pahanaService.getAllItems());
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving data for bill generation: " + e.getMessage());
            return "error";
        }
        return "generate-bill";
    }

    /**
     * Handles the creation of a new bill from the form submission.
     */
    @PostMapping("/bills/save")
    public String saveBill(@RequestParam("accountNumber") String accountNumber,
                           @RequestParam("selectedItems") List<Integer> itemIds,
                           @RequestParam("quantities") List<Integer> quantities,
                           RedirectAttributes redirectAttributes) {
        try {
            Bill newBill = pahanaService.saveBill(accountNumber, itemIds, quantities);
            redirectAttributes.addFlashAttribute("success", "Bill generated successfully! Bill ID: " + newBill.getId());
            // This is the updated line to fix the redirect issue.
            return "redirect:/bills/view?billId=" + newBill.getId();
        } catch (SQLException e) {
            redirectAttributes.addFlashAttribute("error", "Error generating bill: " + e.getMessage());
            return "redirect:/bills/generate"; // Redirect back to the form if there's an error
        }
    }

    /**
     * Displays the details of a specific bill.
     */
    @GetMapping("/bills/view")
    public String viewBill(@RequestParam("billId") int billId, Model model) {
        try {
            Bill bill = pahanaService.getBillById(billId);
            List<Map<String, Object>> billItems = pahanaService.getBillItemsByBillId(billId);
            Customer customer = pahanaService.getCustomerByAccountNumber(bill.getAccountNumber());

            if (customer == null) {
                model.addAttribute("error", "Customer not found for this bill.");
                return "error";
            }

            model.addAttribute("bill", bill);
            model.addAttribute("billItems", billItems);
            model.addAttribute("customer", customer);
        } catch (SQLException e) {
            model.addAttribute("error", "Error retrieving bill details: " + e.getMessage());
            return "error";
        }
        return "view-bill";
    }
}