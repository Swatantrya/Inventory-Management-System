import java.math.BigDecimal;

public class Product {
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int quantity;

    public Product(String name, String category, BigDecimal price, int quantity) {
        name = name.trim();
        category = category.trim();
        if (name.isEmpty() || name.length()>100 || category.isEmpty() || category.length()>50)
            throw new IllegalArgumentException("Enter a name (1-100 characters) and category (1-50).");
        if (price.signum()<0 || price.scale()>2 || price.compareTo(new BigDecimal("99999999.99"))>0 || quantity<0)
            throw new IllegalArgumentException("Check price (0 to 99999999.99, two decimals max) and stock.");
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
}
