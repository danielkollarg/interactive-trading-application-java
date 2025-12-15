/**
 * Daniel Kollar-Gasiewski
 * 
 * This class contains a main function to run the application. It also contains
 * methods to create the additional panels within the application.
*/

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class InteractiveTraderDisplay {
    private static JFrame mainFrame;

    private static JPanel inputsPanel;
    private static TrendsPanel trendsPanel;
    private static OutputsPanel outputsPanel;
    private static ArrayList<Stock> stocks = new ArrayList<>();

    private static GridBagLayout gbLayout;
    private static GridBagConstraints gbConstraints;

    private static Stock selectedStock = null;

    public static void main(String[] args) {
        mainFrame = new JFrame("Interactive Trading Application");
        gbLayout = new GridBagLayout();
        mainFrame.setLayout(gbLayout);

        gbConstraints = new GridBagConstraints();
        
        createTrendsPanel(null);
        createOutputsPanel();
        createInputsPanel();

        mainFrame.pack();

        // Lock the sizes of the three main panels
        Dimension trendsSize = trendsPanel.getPreferredSize();
        trendsPanel.setMinimumSize(trendsSize);
        trendsPanel.setPreferredSize(trendsSize);
        trendsPanel.setMaximumSize(trendsSize);

        Dimension outputsSize = outputsPanel.getPreferredSize();
        outputsPanel.setMinimumSize(outputsSize);
        outputsPanel.setPreferredSize(outputsSize);
        outputsPanel.setMaximumSize(outputsSize);

        Dimension inputsSize = inputsPanel.getPreferredSize();
        inputsPanel.setMinimumSize(inputsSize);
        inputsPanel.setPreferredSize(inputsSize);
        inputsPanel.setMaximumSize(inputsSize);

        mainFrame.setSize(1500, 1000);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setVisible(true);
    }

    /**
     * This function creates the trends panel which is the main graphical
     * interface of the application.
     * 
     * @param stock
     */
    private static void createTrendsPanel(Stock stock) {
        trendsPanel = new TrendsPanel();
        gbConstraints.fill = GridBagConstraints.BOTH;

        gbConstraints.weightx = 1;
        gbConstraints.weighty = 4;
        
        gbConstraints.gridx = 0;
        gbConstraints.gridy = 0;

        gbConstraints.gridwidth = 2;

        gbLayout.setConstraints(trendsPanel, gbConstraints);
        mainFrame.add(trendsPanel);
    }

    /**
     * This function creates the inputs panel which is where the user controls
     * the application.
     */
    private static void createInputsPanel() {
        // Create inputs panel
        inputsPanel = new JPanel();
        GridBagLayout gbLayoutInputPanel = new GridBagLayout();
        GridBagConstraints gbConstraintsInputPanel = new GridBagConstraints();
        inputsPanel.setLayout(gbLayoutInputPanel);
        inputsPanel.setBackground(Color.GRAY.brighter());

        JTextField fileName = new JTextField();
        fileName.setBackground(Color.WHITE);
        fileName.setToolTipText("Enter data file name");

        JComboBox<String> stockSelector = new JComboBox<>();
        stockSelector.setToolTipText("Enter data to select stock");

        JButton processDataButton = new JButton();
        processDataButton.setText("PROCESS");
        processDataButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!fileName.getText().isBlank()) {
                    processDataFile(fileName.getText());
                    trendsPanel.setStock(null);
                    outputsPanel.clearStrategyResultsPanel();

                    // replace name of stocks in selector
                    stockSelector.removeAllItems();
                    for (Stock stock: stocks) {
                        stockSelector.addItem(stock.getName());
                    }
                }
            }
        });


        JButton selectStock = new JButton();
        selectStock.setText("SELECT");
        selectStock.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (stockSelector.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(inputsPanel, "Process a data file to select a stock");
                    return;
                }
                String selectedStockString = stockSelector.getSelectedItem().toString();
                // find stock
                for (Stock stock: stocks) {
                    if (stock.getName().equals(selectedStockString)) {
                        // display buy and hold trading results
                        stock.resetTradingStrats();
                        trendsPanel.setStock(stock);
                        stock.runBuyHoldStrategy();
                        outputsPanel.setBuyAndHoldResults(stock);
                        outputsPanel.clearStrategyResultsPanel();
                        selectedStock = stock;
                        break;
                    }
                }
            }
        });


        // add left column components
        gbConstraintsInputPanel.weightx = 1;
        gbConstraintsInputPanel.weighty = 0;
        gbConstraintsInputPanel.fill = GridBagConstraints.HORIZONTAL;
        gbConstraintsInputPanel.anchor = GridBagConstraints.NORTH;
        addComponent(inputsPanel, gbConstraintsInputPanel, gbLayoutInputPanel, fileName, 0, 0);
        addComponent(inputsPanel, gbConstraintsInputPanel, gbLayoutInputPanel, stockSelector, 1, 0);

        // add right column components
        gbConstraintsInputPanel.weightx = 0;
        //gbConstraints.weighty = 0;
        addComponent(inputsPanel, gbConstraintsInputPanel, gbLayoutInputPanel, processDataButton, 0, 2);
        addComponent(inputsPanel, gbConstraintsInputPanel, gbLayoutInputPanel, selectStock, 1, 2);

        // create strategy panel and strategy tabs
        JPanel strategyPanel = new JPanel();
        JTabbedPane strategyTabs = new JTabbedPane();
        strategyTabs.addTab("Trend Following", createTrendStrategyPanel());
        strategyTabs.addTab("Simple Moving Average", createSimpleMovingStrategyPanel());
        strategyPanel.setLayout(new BorderLayout());
        strategyPanel.add(strategyTabs, BorderLayout.CENTER);

        gbConstraintsInputPanel.weightx = 1;
        gbConstraintsInputPanel.weighty = 1;
        gbConstraintsInputPanel.gridwidth = 3;
        gbConstraintsInputPanel.fill = GridBagConstraints.BOTH;
        addComponent(inputsPanel, gbConstraintsInputPanel, gbLayoutInputPanel, strategyPanel, 3, 0);

        // add inputs panel to main panel
        gbConstraints.fill = GridBagConstraints.BOTH;

        gbConstraints.weightx = 1;
        gbConstraints.weighty = 1;

        gbConstraints.gridx = 1;
        gbConstraints.gridy = 1;

        gbConstraints.gridwidth = 1;

        inputsPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        gbLayout.setConstraints(inputsPanel, gbConstraints);
        mainFrame.add(inputsPanel);
    }

    /**
     * This function process the data file and creates the stock object(s).
     * 
     * @param fileName
     */
    private static void processDataFile(String fileName) {
        Scanner dataFileScanner = null;
        File inputFile = new File(fileName);
        try {
            dataFileScanner = new Scanner(inputFile);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(inputsPanel, "Unable to open requested file");
            return;
        }

        stocks.clear();

        boolean newStock = true;
        Stock currentStock = null;
        while (dataFileScanner.hasNext()) {
            String line = dataFileScanner.nextLine();
            if (line.isEmpty()) {
                stocks.add(currentStock);
                // new stock
                newStock = true;
                continue;
            } else if (newStock) {
                newStock = false;
                // check for stock name
                currentStock = new Stock(line);
            } else {
                String[] infoLine = line.split(" ");
                if (infoLine.length == 2) {
                    currentStock.addDatePrice(infoLine[0], Double.parseDouble(infoLine[1]));
                }
            }
        }
        if (!newStock) {
            stocks.add(currentStock);
        }
    }

    /**
     * This function creates the outputs panel, which displays the results of
     * the trading strategies.
     */
    private static void createOutputsPanel() {
        outputsPanel = new OutputsPanel();
        gbConstraints.fill = GridBagConstraints.BOTH;

        gbConstraints.weightx = 2;
        gbConstraints.weighty = 1;

        gbConstraints.gridx = 0;
        gbConstraints.gridy = 1;
        gbConstraints.gridwidth = 1;

        outputsPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        gbLayout.setConstraints(outputsPanel, gbConstraints);
        mainFrame.add(outputsPanel);
    }

    /**
     * This function creates the trend following strategy panel that is
     * displayed in the strategy panel inside the inputs panel.
     * 
     * @return JPanel
     */
    private static JPanel createTrendStrategyPanel() {
        JPanel trendPanel = new JPanel();
        GridBagLayout gbLayoutTrends = new GridBagLayout();
        GridBagConstraints gbConstraintsTrends = new GridBagConstraints();
        trendPanel.setLayout(gbLayoutTrends);
        // Labels and buttons for trend following strategy
        JTextField shortTermWindow = new JTextField(5);
        shortTermWindow.setText("3");
        shortTermWindow.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        JLabel shortTermWindowLabel = new JLabel("Enter short term window:       ");

        JTextField longTermWindow = new JTextField(5);
        longTermWindow.setText("20");
        longTermWindow.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        JLabel longTermWindowLabel = new JLabel("Enter long term window:         ");

        JButton runButton = new JButton();
        runButton.setText("RUN STRATEGY");
        runButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (selectedStock == null) {
                    JOptionPane.showMessageDialog(inputsPanel, "Please select a stock to run the strategy");
                    return;
                }
                String shortTermWindowText = shortTermWindow.getText();
                String longTermWindowText = longTermWindow.getText();
                try {
                    int shortTermWindowInt = Integer.parseInt(shortTermWindowText);
                    int longTermWindowInt = Integer.parseInt(longTermWindowText);

                    if (shortTermWindowInt < 1 || longTermWindowInt < 1) {
                        JOptionPane.showMessageDialog(inputsPanel, "Please input an integer greater than 1");
                        return;
                    }

                    if (shortTermWindowInt >= longTermWindowInt) {
                        JOptionPane.showMessageDialog(inputsPanel, "The short term window should be less than the long term window");
                        return;
                    }
                    selectedStock.runTrendFollowingStrategy(Integer.parseInt(shortTermWindow.getText()), Integer.parseInt(longTermWindow.getText()));
                    trendsPanel.setStock(selectedStock);
                    outputsPanel.setStrategyResults(selectedStock, "trend");
                } catch (NumberFormatException exception) {
                    JOptionPane.showMessageDialog(inputsPanel, "Please input integers greater than 1");
                    return;
                }
            }
        });

        gbConstraintsTrends.weightx = 0;
        gbConstraintsTrends.weighty = 0;
        gbConstraintsTrends.fill = GridBagConstraints.HORIZONTAL;
        gbConstraintsTrends.anchor = GridBagConstraints.NORTH;
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, shortTermWindowLabel, 0, 0);
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, longTermWindowLabel, 1, 0);

        gbConstraintsTrends.weightx = 1;
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, shortTermWindow, 0, 1);
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, longTermWindow, 1, 1); 
        gbConstraintsTrends.gridwidth = 2;
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, runButton, 2, 0); 

        gbConstraintsTrends.weighty = 1;
        addComponent(trendPanel, gbConstraintsTrends, gbLayoutTrends, Box.createVerticalGlue(), 5, 0);

        return trendPanel;
    }

    /**
     * This function creates the simple moving average strategy panel that is
     * displayed in the strategy panel inside the inputs panel. 
     * 
     * @return JPanel
     */
    private static JPanel createSimpleMovingStrategyPanel() {
        JPanel simplePanel = new JPanel();
        GridBagLayout gbLayoutSimple = new GridBagLayout();
        GridBagConstraints gbConstraintsSimple = new GridBagConstraints();
        simplePanel.setLayout(gbLayoutSimple);

        JTextField averageWindow = new JTextField(5);
        averageWindow.setText("10");
        averageWindow.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        JLabel averageWindowLabel = new JLabel("Enter moving average window:        ");
        JButton runButton = new JButton();
        runButton.setText("RUN STRATEGY");
        runButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (selectedStock == null) {
                    JOptionPane.showMessageDialog(inputsPanel, "Please select a stock to run the strategy");
                    return;
                }
                String averageWindowText = averageWindow.getText();
                try {
                    int averageWindowInt = Integer.parseInt(averageWindowText);
                    if (averageWindowInt < 2) {
                        JOptionPane.showMessageDialog(inputsPanel, "Please input an integer greater than 1");
                        return;
                    }
                    selectedStock.runSimpleMovingAverageStrategy(averageWindowInt);
                    trendsPanel.setStock(selectedStock);
                    outputsPanel.setStrategyResults(selectedStock, "simple");
                } catch (NumberFormatException exception) {
                    JOptionPane.showMessageDialog(inputsPanel, "Please input an integer greater than 1");
                    return;
                }
            }
        });

        gbConstraintsSimple.weightx = 0;
        gbConstraintsSimple.weighty = 0;
        gbConstraintsSimple.fill = GridBagConstraints.HORIZONTAL;
        gbConstraintsSimple.anchor = GridBagConstraints.NORTH;
        addComponent(simplePanel, gbConstraintsSimple, gbLayoutSimple, averageWindowLabel, 0, 0);

        gbConstraintsSimple.weightx = 1;
        addComponent(simplePanel, gbConstraintsSimple, gbLayoutSimple, averageWindow , 0, 1);
        gbConstraintsSimple.gridwidth = 2;
        addComponent(simplePanel, gbConstraintsSimple, gbLayoutSimple, runButton, 1, 0); 

        gbConstraintsSimple.weighty = 1;
        gbConstraintsSimple.gridwidth = GridBagConstraints.REMAINDER;
        addComponent(simplePanel, gbConstraintsSimple, gbLayoutSimple, Box.createVerticalGlue(), 2, 0);

        return simplePanel;
    }

    /**
     * This function adds a component to the inputted panel.
     * 
     * @param panel
     * @param constraints
     * @param layout
     * @param component
     * @param row
     * @param column
     */
    private static void addComponent(JPanel panel, GridBagConstraints constraints, GridBagLayout layout, Component component, int row, int column) {

        constraints.gridx = column;
        constraints.gridy = row;

        layout.setConstraints(component, constraints);
        panel.add(component);
    }
}