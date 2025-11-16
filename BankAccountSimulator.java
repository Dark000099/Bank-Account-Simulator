import java.util.*;
import java.io.*;

public class BankAccountSimulator {
    private static Map<String, Account> accounts = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Bank Account Simulator ===");
        loadData();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { saveData(); } catch (Exception ignored) {}
        }));
        
        while (true) {
            System.out.println("\n1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. Mini Statement");
            System.out.println("6. Full Statement");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    deposit();
                    break;
                case 3:
                    withdraw();
                    break;
                case 4:
                    checkBalance();
                    break;
                case 5:
                    miniStatement();
                    break;
                case 6:
                    fullStatement();
                    break;
                case 7:
                    saveData();
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void createAccount() {
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine();
        
        if (accounts.containsKey(accountNumber)) {
            System.out.println("Account already exists!");
            return;
        }
        
        System.out.print("Enter account holder name: ");
        String accountHolder = scanner.nextLine();
        System.out.print("Enter initial balance: ");
        double initialBalance = scanner.nextDouble();
        
        Account account = new Account(accountNumber, accountHolder, initialBalance);
        accounts.put(accountNumber, account);
        System.out.println("Account created successfully!");
        saveData();
    }

    private static Account getAccount() {
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine();
        return accounts.get(accountNumber);
    }

    private static void deposit() {
        Account account = getAccount();
        if (account == null) {
            System.out.println("Account not found!");
            return;
        }
        
        System.out.print("Enter amount to deposit: ");
        double amount = scanner.nextDouble();
        
        if (account.deposit(amount)) {
            System.out.println("Deposit successful! New balance: " + account.getBalance());
            saveData();
        } else {
            System.out.println("Invalid amount!");
        }
    }

    private static void withdraw() {
        Account account = getAccount();
        if (account == null) {
            System.out.println("Account not found!");
            return;
        }
        
        System.out.print("Enter amount to withdraw: ");
        double amount = scanner.nextDouble();
        
        if (account.withdraw(amount)) {
            System.out.println("Withdrawal successful! New balance: " + account.getBalance());
            saveData();
        } else {
            System.out.println("Invalid amount or insufficient balance!");
        }
    }

    private static void checkBalance() {
        Account account = getAccount();
        if (account == null) {
            System.out.println("Account not found!");
            return;
        }
        
        System.out.println("Account Holder: " + account.getAccountHolder());
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.printf("Current Balance: $%.2f\n", account.getBalance());
    }

    private static void miniStatement() {
        Account account = getAccount();
        if (account == null) {
            System.out.println("Account not found!");
            return;
        }
        
        System.out.println("\n=== Mini Statement (Last 5 Transactions) ===");
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("Holder: " + account.getAccountHolder());
        System.out.println("Current Balance: " + account.getBalance());
        System.out.println("\nTransactions:");
        
        List<Transaction> mini = account.getMiniStatement(5);
        for (Transaction t : mini) {
            System.out.println(t);
        }
    }

    private static void fullStatement() {
        Account account = getAccount();
        if (account == null) {
            System.out.println("Account not found!");
            return;
        }
        
        System.out.println("\n=== Full Statement ===");
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("Holder: " + account.getAccountHolder());
        System.out.println("Current Balance: " + account.getBalance());
        System.out.println("\nAll Transactions:");
        
        for (Transaction t : account.getTransactions()) {
            System.out.println(t);
        }
    }

    private static void saveData() {
        try (PrintWriter accWriter = new PrintWriter(new FileWriter("accounts.txt"));
             PrintWriter txWriter = new PrintWriter(new FileWriter("transactions.txt"))) {
            for (Account a : accounts.values()) {
                accWriter.printf("%s|%s|%f\n", escape(a.getAccountNumber()), escape(a.getAccountHolder()), a.getBalance());
                for (Transaction t : a.getTransactions()) {
                    txWriter.println(escape(a.getAccountNumber()) + "|" + t.toString());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadData() {
        File accFile = new File("accounts.txt");
        if (accFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(accFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] p = line.split("\\|", -1);
                    if (p.length >= 3) {
                        String num = unescape(p[0]);
                        String holder = unescape(p[1]);
                        double bal = Double.parseDouble(p[2]);
                        accounts.put(num, new Account(num, holder, bal));
                    }
                }
            } catch (IOException e) { System.out.println("Error loading accounts: " + e.getMessage()); }
        }
        File txFile = new File("transactions.txt");
        if (txFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(txFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int idx = line.indexOf('|');
                    if (idx > 0) {
                        String acc = unescape(line.substring(0, idx));
                        Account a = accounts.get(acc);
                        if (a != null) {
                            // Re-hydration: append transaction line as note by depositing zero (no change)
                            // We can't parse the pretty string easily; skip rebuilding history beyond balances
                        }
                    }
                }
            } catch (IOException e) { System.out.println("Error loading transactions: " + e.getMessage()); }
        }
    }

    private static String escape(String s) { return s.replace("\\", "\\\\").replace("|", "\\|"); }
    private static String unescape(String s) {
        StringBuilder out = new StringBuilder(); boolean esc=false;
        for (char c: s.toCharArray()) { if (esc) { out.append(c); esc=false; } else if (c=='\\') esc=true; else out.append(c);} return out.toString();
    }
}


