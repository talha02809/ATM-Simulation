public abstract class BankAccount {
    protected String accountNumber;
    protected double balance;

    public BankAccount(String accountNumber, double initialBalance) {
        this.accountNumber = accountNumber
        this.balance = initialBalance;}

    public abstract void withdraw(double amount);

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
public class SavingsAccount extends BankAccount {
    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
        } else {
            System.out.println("Insufficient funds in Savings Account.");
        }
    }
}
public class CurrentAccount extends BankAccount {
    private final double overdraftLimit = 500.0;

    public CurrentAccount(String accountNumber, double balance) {
        super(accountNumber, balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount > 0 && balance + overdraftLimit >= amount) {
            balance -= amount;
        } else {
            System.out.println("Overdraft limit exceeded in Current Account.");
        }
    }
}
public class User {
    private String name;
    private String pin;
    private BankAccount account;

    public User(String name, String pin, BankAccount account) {
        this.name = name;
        this.pin = pin;
        this.account = account;
    }

    public boolean authenticate(String inputPin) {
        return pin.equals(inputPin);
    }

    public BankAccount getAccount() {
        return account;
    }

    public String getName() {
        return name;
    }
}
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class Transaction {
    public static void record(String user, String action, double amount) {
        try (FileWriter writer = new FileWriter("transactions.txt", true)) {
            writer.write(LocalDateTime.now() + " - " + user + " - " + action + " - $" + amount + "\n");
        } catch (IOException e) {
            System.out.println("Error writing to file.");
        }
    }
}
import java.util.Scanner;

public class ATMSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Setup test user
        BankAccount account = new SavingsAccount("123456", 1000.0);
        User user = new User("Alice", "1234", account);

        System.out.print("Enter PIN: ");
        String inputPin = scanner.nextLine();

        if (user.authenticate(inputPin)) {
            System.out.println("Welcome, " + user.getName());

            int option;
            do {
                System.out.println("\n1. Check Balance\n2. Deposit\n3. Withdraw\n4. Exit");
                System.out.print("Choose an option: ");
                option = scanner.nextInt();

                switch (option) {
                    case 1:
                        System.out.printf("Balance: $%.2f%n", user.getAccount().getBalance());
                        break;
                    case 2:
                        System.out.print("Amount to deposit: ");
                        double deposit = scanner.nextDouble();
                        user.getAccount().deposit(deposit);
                        Transaction.record(user.getName(), "Deposit", deposit);
                        break;
                    case 3:
                        System.out.print("Amount to withdraw: ");
                        double withdraw = scanner.nextDouble();
                        user.getAccount().withdraw(withdraw);
                        Transaction.record(user.getName(), "Withdraw", withdraw);
                        break;
                    case 4:
                        System.out.println("Thank you. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } while (option != 4);
        } else {
            System.out.println("Authentication failed.");
        }

        scanner.close();
    }
}
