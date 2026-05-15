package models;

public class Expense {
    private int id;
    private String category;
    private double value;
    private String createdAt;

    public Expense(int id, String category, double value, String createdAt) {
        this.id = id;
        this.category = category;
        this.value = value;
        this.createdAt = createdAt;
    }

    public Expense(String category, double value, String createdAt) {
        this.category = category;
        this.value = value;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public double getValue() {
        return value;
    }
    public void setValue(double value) {
        this.value = value;
    }
    public String getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Categoria: " + category + " | Valor: R$" + value + " | Data: " + createdAt;
    }
}