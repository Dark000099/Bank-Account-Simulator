import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String type;
    private double amount;
    private double balance;
    private LocalDateTime timestamp;

    public Transaction(String type, double amount, double balance) {
        this.type = type;
        this.amount = amount;
        this.balance = balance;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String sign = amount >= 0 ? "+" : "";
        return String.format("%s | %s%s%.2f | Balance: %.2f", 
                           timestamp.format(formatter), type, sign, amount, balance);
    }
}


