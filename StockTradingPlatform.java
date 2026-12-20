import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

// STOCK CLASS
class Stock implements Serializable {
    private static final long serialVersionUID = 1L;

    String name;
    double price;

    Stock(String name, double price) {
        this.name = name;
        this.price = price;
    }
}

// USER CLASS
class User implements Serializable {
    private static final long serialVersionUID = 1L;

    String username;
    double balance;

    User(String username, double balance) {
        this.username = username;
        this.balance = balance;
    }
}

// TRANSACTION CLASS
class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    String type;
    String stockName;
    int quantity;
    double price;
    String date;

    Transaction(String type, String stockName,
                int quantity, double price) {

        this.type = type;
        this.stockName = stockName;
        this.quantity = quantity;
        this.price = price;

        date = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss").format(new Date());
    }

    public String toString() {
        return date + " | " + type + " | "
                + stockName + " | Qty: " + quantity
                + " | Rs." + price;
    }
}

// PERFORMANCE SNAPSHOT CLASS
class PerformanceSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    String date;
    double totalAssets;

    PerformanceSnapshot(double totalAssets) {
        this.totalAssets = totalAssets;

        date = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss").format(new Date());
    }
}

// PORTFOLIO CLASS
class Portfolio implements Serializable {
    private static final long serialVersionUID = 1L;

    HashMap<String, Integer> holdings = new HashMap<>();

    ArrayList<PerformanceSnapshot> history =
            new ArrayList<>();

    void addStock(String name, int quantity) {
        holdings.put(name,
                holdings.getOrDefault(name, 0) + quantity);
    }

    boolean removeStock(String name, int quantity) {

        int available = holdings.getOrDefault(name, 0);

        if (quantity <= 0 || quantity > available) {
            return false;
        }

        int remaining = available - quantity;

        if (remaining == 0) {
            holdings.remove(name);
        } else {
            holdings.put(name, remaining);
        }

        return true;
    }

    void recordPerformance(double totalAssets) {
        history.add(new PerformanceSnapshot(totalAssets));
    }
}

// COMPLETE APPLICATION DATA
class TradingData implements Serializable {
    private static final long serialVersionUID = 1L;

    User user;
    Portfolio portfolio;
    ArrayList<Stock> stocks;
    ArrayList<Transaction> transactions;

    TradingData() {

        user = new User("Trader", 10000);

        portfolio = new Portfolio();

        stocks = new ArrayList<>();

        stocks.add(new Stock("TCS", 3500));
        stocks.add(new Stock("INFOSYS", 1800));
        stocks.add(new Stock("WIPRO", 550));
        stocks.add(new Stock("HCL", 1500));
        stocks.add(new Stock("RELIANCE", 2900));

        transactions = new ArrayList<>();
    }
}

// MAIN APPLICATION
public class StockTradingPlatform extends JFrame {

    TradingData data;

    JComboBox<String> stockBox;
    JTextField quantityField;
    JTextArea output;

    final String FILE_NAME = "trading_data.dat";

    StockTradingPlatform() {

        data = loadData();

        if (data.portfolio.history.isEmpty()) {
            recordPerformance();
        }

        setTitle("Stock Trading Platform");
        setSize(850, 650);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // TOP PANEL
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        topPanel.setBorder(
                BorderFactory.createTitledBorder("Trading Panel"));

        topPanel.add(new JLabel("Select Stock:"));

        stockBox = new JComboBox<>();

        for (Stock s : data.stocks) {
            stockBox.addItem(s.name);
        }

        topPanel.add(stockBox);

        topPanel.add(new JLabel("Enter Quantity:"));

        quantityField = new JTextField();

        topPanel.add(quantityField);

        add(topPanel, BorderLayout.NORTH);

        // OUTPUT AREA
        output = new JTextArea();

        output.setFont(new Font("Monospaced", Font.PLAIN, 14));
        output.setEditable(false);

        add(new JScrollPane(output), BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(
                new GridLayout(3, 3, 8, 8));

        JButton marketButton = new JButton("Market Data");
        JButton buyButton = new JButton("Buy Stock");
        JButton sellButton = new JButton("Sell Stock");

        JButton portfolioButton = new JButton("My Portfolio");
        JButton historyButton = new JButton("Transaction History");
        JButton performanceButton =
                new JButton("Performance History");

        JButton updateButton =
                new JButton("Update Market Prices");

        JButton balanceButton =
                new JButton("Check Balance");

        JButton saveButton = new JButton("Save Data");

        buttonPanel.add(marketButton);
        buttonPanel.add(buyButton);
        buttonPanel.add(sellButton);

        buttonPanel.add(portfolioButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(performanceButton);

        buttonPanel.add(updateButton);
        buttonPanel.add(balanceButton);
        buttonPanel.add(saveButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        marketButton.addActionListener(e -> displayMarket());

        buyButton.addActionListener(e -> buyStock());

        sellButton.addActionListener(e -> sellStock());

        portfolioButton.addActionListener(e -> displayPortfolio());

        historyButton.addActionListener(e -> displayHistory());

        performanceButton.addActionListener(
                e -> displayPerformance());

        updateButton.addActionListener(e -> updateMarket());

        balanceButton.addActionListener(e -> checkBalance());

        saveButton.addActionListener(e -> {
            saveData();
            JOptionPane.showMessageDialog(this,
                    "Data Saved Successfully!");
        });

        displayMarket();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // FIND STOCK
    Stock getStock(String name) {

        for (Stock s : data.stocks) {
            if (s.name.equals(name)) {
                return s;
            }
        }

        return null;
    }

    // CALCULATE PORTFOLIO VALUE
    double getPortfolioValue() {

        double value = 0;

        for (String name : data.portfolio.holdings.keySet()) {

            Stock stock = getStock(name);

            if (stock != null) {
                value += stock.price *
                        data.portfolio.holdings.get(name);
            }
        }

        return value;
    }

    // TOTAL ASSETS
    double getTotalAssets() {
        return data.user.balance + getPortfolioValue();
    }

    // RECORD PERFORMANCE
    void recordPerformance() {
        data.portfolio.recordPerformance(getTotalAssets());
    }

    // BUY STOCK
    void buyStock() {

        try {

            String name = (String) stockBox.getSelectedItem();

            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid quantity!");
                return;
            }

            Stock stock = getStock(name);

            double total = stock.price * quantity;

            if (total > data.user.balance) {
                JOptionPane.showMessageDialog(this,
                        "Insufficient Balance!");
                return;
            }

            data.user.balance -= total;

            data.portfolio.addStock(name, quantity);

            data.transactions.add(
                    new Transaction("BUY", name,
                            quantity, stock.price));

            recordPerformance();

            saveData();

            JOptionPane.showMessageDialog(this,
                    "Stock Purchased Successfully!");

            quantityField.setText("");

            displayPortfolio();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid quantity!");
        }
    }

    // SELL STOCK
    void sellStock() {

        try {

            String name = (String) stockBox.getSelectedItem();

            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid quantity!");
                return;
            }

            Stock stock = getStock(name);

            if (!data.portfolio.removeStock(name, quantity)) {

                JOptionPane.showMessageDialog(this,
                        "Insufficient Shares!");
                return;
            }

            double total = stock.price * quantity;

            data.user.balance += total;

            data.transactions.add(
                    new Transaction("SELL", name,
                            quantity, stock.price));

            recordPerformance();

            saveData();

            JOptionPane.showMessageDialog(this,
                    "Stock Sold Successfully!");

            quantityField.setText("");

            displayPortfolio();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid quantity!");
        }
    }

    // MARKET DATA
    void displayMarket() {

        output.setText("========== STOCK MARKET ==========\n\n");

        for (Stock s : data.stocks) {

            output.append(String.format(
                    "%-15s Rs. %.2f%n", s.name, s.price));
        }

        output.append("\nAvailable Balance: Rs. "
                + data.user.balance);
    }

    // PORTFOLIO DISPLAY
    void displayPortfolio() {

        output.setText("========== MY PORTFOLIO ==========\n\n");

        if (data.portfolio.holdings.isEmpty()) {
            output.append("No Stocks Purchased Yet!\n");
        }

        for (String name : data.portfolio.holdings.keySet()) {

            Stock stock = getStock(name);

            int quantity = data.portfolio.holdings.get(name);

            double value = stock.price * quantity;

            output.append("Stock: " + name + "\n");
            output.append("Quantity: " + quantity + "\n");
            output.append("Current Price: Rs. "
                    + stock.price + "\n");
            output.append("Total Value: Rs. "
                    + value + "\n\n");
        }

        double portfolioValue = getPortfolioValue();

        double totalAssets = getTotalAssets();

        double profitLoss = totalAssets - 10000;

        double percentage = (profitLoss / 10000) * 100;

        output.append("----------------------------------\n");

        output.append("Available Balance: Rs. "
                + data.user.balance + "\n");

        output.append("Portfolio Value: Rs. "
                + portfolioValue + "\n");

        output.append("Total Assets: Rs. "
                + totalAssets + "\n");

        output.append("Profit / Loss: Rs. "
                + profitLoss + "\n");

        output.append("Return: "
                + String.format("%.2f", percentage) + "%\n");
    }

    // TRANSACTION HISTORY
    void displayHistory() {

        output.setText("======= TRANSACTION HISTORY =======\n\n");

        if (data.transactions.isEmpty()) {
            output.append("No Transactions Yet!");
        }

        for (Transaction t : data.transactions) {
            output.append(t.toString() + "\n\n");
        }
    }

    // PERFORMANCE HISTORY
    void displayPerformance() {

        output.setText("======= PORTFOLIO PERFORMANCE =======\n\n");

        if (data.portfolio.history.isEmpty()) {
            output.append("No Performance Records!");
            return;
        }

        double initialValue =
                data.portfolio.history.get(0).totalAssets;

        output.append("Initial Assets: Rs. "
                + initialValue + "\n\n");

        for (PerformanceSnapshot p :
                data.portfolio.history) {

            double change = p.totalAssets - initialValue;

            output.append("Date: " + p.date + "\n");

            output.append("Total Assets: Rs. "
                    + p.totalAssets + "\n");

            output.append("Change: Rs. "
                    + change + "\n");

            output.append("--------------------------------\n");
        }

        double currentChange = getTotalAssets() - initialValue;

        output.append("\nCurrent Performance: Rs. "
                + currentChange);
    }

    // SIMULATE MARKET PRICE CHANGES
    void updateMarket() {

        Random random = new Random();

        for (Stock s : data.stocks) {

            double change = (random.nextDouble() * 0.10) - 0.05;

            s.price = Math.max(1,
                    s.price * (1 + change));
        }

        recordPerformance();

        saveData();

        JOptionPane.showMessageDialog(this,
                "Market Prices Updated Successfully!");

        displayMarket();
    }

    // CHECK BALANCE
    void checkBalance() {

        JOptionPane.showMessageDialog(this,
                "User: " + data.user.username
                        + "\nAvailable Balance: Rs. "
                        + data.user.balance
                        + "\nPortfolio Value: Rs. "
                        + getPortfolioValue()
                        + "\nTotal Assets: Rs. "
                        + getTotalAssets());
    }

    // SAVE DATA USING FILE HANDLING
    void saveData() {

        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream(FILE_NAME))) {

            out.writeObject(data);

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error Saving Data: " + e.getMessage());
        }
    }

    // LOAD PREVIOUS DATA
    TradingData loadData() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return new TradingData();
        }

        try (ObjectInputStream in =
                     new ObjectInputStream(
                             new FileInputStream(file))) {

            return (TradingData) in.readObject();

        } catch (IOException | ClassNotFoundException e) {

            JOptionPane.showMessageDialog(null,
                    "Unable to load previous data. Starting new account.");

            return new TradingData();
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StockTradingPlatform();
        });
    }
}