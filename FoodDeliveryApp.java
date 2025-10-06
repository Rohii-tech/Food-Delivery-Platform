package javaassign;

import java.util.*;

class MenuItem {
    private String name;
    private double price;
    private boolean available;

    public MenuItem(String name, double price, boolean available) {
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String toString() { return name + " - $" + price + (available ? " (Available)" : " (Not Available)"); }
}

class Restaurant {
    private String name;
    private List<MenuItem> menu = new ArrayList<>();

    public Restaurant(String name) { this.name = name; }
    public String getName() { return name; }
    public List<MenuItem> getMenu() { return menu; }
    public void addMenuItem(MenuItem item) { menu.add(item); }
    public String toString() { return "Restaurant: " + name; }
}

class Customer {
    private String name;
    public Customer(String name) { this.name = name; }
    public String getName() { return name; }
}

class CartItem {
    private MenuItem item;
    private int quantity;
    public CartItem(MenuItem item, int quantity) { this.item = item; this.quantity = quantity; }
    public MenuItem getItem() { return item; }
    public int getQuantity() { return quantity; }
    public double getTotal() { return item.getPrice() * quantity; }
    public String toString() { return item.getName() + " x " + quantity + " = $" + getTotal(); }
}

class Cart {
    private Customer customer;
    private List<CartItem> items = new ArrayList<>();
    public Cart(Customer customer) { this.customer = customer; }
    public void addItem(MenuItem item, int quantity) {
        if (item.isAvailable()) items.add(new CartItem(item, quantity));
        else System.out.println("Item not available.");
    }
    public List<CartItem> getItems() { return items; }
    public double getTotal() {
        double sum = 0;
        for (CartItem ci : items) sum += ci.getTotal();
        return sum;
    }
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (CartItem ci : items) sb.append(ci).append("\n");
        sb.append("Cart Total: $").append(getTotal());
        return sb.toString();
    }
}

enum DeliveryStatus { PENDING, DISPATCHED, OUT_FOR_DELIVERY, DELIVERED }

class Order {
    private static int counter = 1;
    private int id;
    private Cart cart;
    private boolean paymentSuccessful;
    private DeliveryStatus status;

    public Order(Cart cart) {
        this.id = counter++;
        this.cart = cart;
        this.paymentSuccessful = false;
        this.status = DeliveryStatus.PENDING;
    }

    public void makePayment() { paymentSuccessful = true; }
    public boolean isPaymentSuccessful() { return paymentSuccessful; }
    public void updateStatus(DeliveryStatus status) {
        if (paymentSuccessful) this.status = status;
        else System.out.println("Payment not done yet!");
    }
    public String toString() {
        return "Order #" + id + "\n" + cart + "\nPayment: " + (paymentSuccessful ? "Success" : "Pending") + "\nDelivery Status: " + status;
    }
}

public class FoodDeliveryApp {
    private static Scanner sc = new Scanner(System.in);
    private static List<Restaurant> restaurants = new ArrayList<>();
    private static List<Order> orders = new ArrayList<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1. Add Restaurant\n2. Add Menu Item\n3. Create Cart\n4. Place Order\n5. Update Delivery Status\n6. Display Restaurants & Menus\n7. Exit");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1: addRestaurant(); break;
                case 2: addMenuItem(); break;
                case 3: createCart(); break;
                case 4: placeOrder(); break;
                case 5: updateDelivery(); break;
                case 6: displayRestaurants(); break;
                case 7: return;
            }
        }
    }

    private static void addRestaurant() {
        System.out.print("Enter restaurant name: ");
        String name = sc.nextLine();
        restaurants.add(new Restaurant(name));
    }

    private static void addMenuItem() {
        if (restaurants.isEmpty()) { System.out.println("No restaurants."); return; }
        displayRestaurants();
        System.out.print("Choose restaurant index: ");
        int idx = sc.nextInt(); sc.nextLine();
        System.out.print("Enter item name: ");
        String item = sc.nextLine();
        System.out.print("Enter price: ");
        double price = sc.nextDouble();
        sc.nextLine();
        System.out.print("Available (true/false): ");
        boolean available = sc.nextBoolean();
        sc.nextLine();
        restaurants.get(idx).addMenuItem(new MenuItem(item, price, available));
    }

    private static void createCart() {
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();
        Customer cust = new Customer(name);
        Cart cart = new Cart(cust);
        displayRestaurants();
        System.out.print("Choose restaurant index: ");
        int idx = sc.nextInt(); sc.nextLine();
        Restaurant r = restaurants.get(idx);
        for (int i = 0; i < r.getMenu().size(); i++) System.out.println(i + ". " + r.getMenu().get(i));
        while (true) {
            System.out.print("Enter menu item index (-1 to stop): ");
            int mi = sc.nextInt();
            if (mi == -1) break;
            System.out.print("Enter quantity: ");
            int q = sc.nextInt();
            cart.addItem(r.getMenu().get(mi), q);
        }
        System.out.println("Cart created:\n" + cart);
        orders.add(new Order(cart));
    }

    private static void placeOrder() {
        if (orders.isEmpty()) { System.out.println("No orders."); return; }
        for (int i = 0; i < orders.size(); i++) System.out.println(i + ". " + orders.get(i));
        System.out.print("Choose order index to pay: ");
        int idx = sc.nextInt(); sc.nextLine();
        Order o = orders.get(idx);
        o.makePayment();
        System.out.println("Payment successful!");
    }

    private static void updateDelivery() {
        if (orders.isEmpty()) { System.out.println("No orders."); return; }
        for (int i = 0; i < orders.size(); i++) System.out.println(i + ". " + orders.get(i));
        System.out.print("Choose order index: ");
        int idx = sc.nextInt(); sc.nextLine();
        Order o = orders.get(idx);
        System.out.println("1. DISPATCHED 2. OUT_FOR_DELIVERY 3. DELIVERED");
        int st = sc.nextInt(); sc.nextLine();
        switch (st) {
            case 1: o.updateStatus(DeliveryStatus.DISPATCHED); break;
            case 2: o.updateStatus(DeliveryStatus.OUT_FOR_DELIVERY); break;
            case 3: o.updateStatus(DeliveryStatus.DELIVERED); break;
        }
    }

    private static void displayRestaurants() {
        if (restaurants.isEmpty()) { System.out.println("No restaurants."); return; }
        for (int i = 0; i < restaurants.size(); i++) {
            System.out.println(i + ". " + restaurants.get(i));
            for (MenuItem m : restaurants.get(i).getMenu()) System.out.println("   " + m);
        }
    }
}
