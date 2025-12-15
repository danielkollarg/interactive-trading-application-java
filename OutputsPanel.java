/**
 * Daniel Kollar-Gasiewski
 * 
 * This class creates the OutputsPanel which displays the results of the trading strategy.
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class OutputsPanel extends JPanel {

    private static GridBagLayout gbLayout;
    private static GridBagConstraints gbConstraints;
    
    JLabel startPriceAndDateValues = new JLabel(" ");
    JLabel endPriceAndDateValues = new JLabel(" ");
    JLabel returnsValues = new JLabel(" ");
    JPanel strategyResults;

    JLabel stratTitle = new JLabel();
    JLabel stratOpenPosition = new JLabel();
    JLabel stratReturnValues = new JLabel();

    JScrollPane scrollPane;

    /**
     * The constructor of the OutputsPanel class. This intializes the two sub-panels
     * that contain the results of the buy and hold strategy and the selected strategy.
     */
    public OutputsPanel() {
        gbLayout = new GridBagLayout();
        setLayout(gbLayout);
        gbConstraints = new GridBagConstraints();

        // initialize buy and hold results panel
        JPanel buyAndHoldResults = new JPanel();
        buyAndHoldResults.setLayout(gbLayout);
        buyAndHoldResults.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        // add initial buy and hold strategy labels
        JLabel introLabel = new JLabel("Buy and Hold Strategy");
        introLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel startPriceAndDateLabel = new JLabel("Start date and price");
        JLabel endPriceAndDateLabel = new JLabel("End date and price");
        JLabel returnsLabel = new JLabel("Total and % return");
        gbConstraints.weightx = 1;
        gbConstraints.weighty = 0;
        gbConstraints.fill = GridBagConstraints.HORIZONTAL;
        gbConstraints.anchor = GridBagConstraints.NORTH;
        addComponent(buyAndHoldResults, introLabel, 0, 0);
        addComponent(buyAndHoldResults, startPriceAndDateLabel, 2, 0);
        addComponent(buyAndHoldResults, startPriceAndDateValues, 3, 0);
        addComponent(buyAndHoldResults, endPriceAndDateLabel, 4, 0);
        addComponent(buyAndHoldResults, endPriceAndDateValues, 5, 0);
        addComponent(buyAndHoldResults, returnsLabel, 6, 0);
        addComponent(buyAndHoldResults, returnsValues, 7, 0);
        gbConstraints.weighty = 1;
        addComponent(buyAndHoldResults, Box.createVerticalGlue(), 8, 0);
        gbConstraints.fill = GridBagConstraints.BOTH;
        addComponent(this, buyAndHoldResults, 0, 0);

        // initialize and add strategy results panel
        strategyResults = new JPanel();
        strategyResults.setLayout(new BoxLayout(strategyResults, BoxLayout.Y_AXIS));
        strategyResults.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        scrollPane = new JScrollPane(strategyResults);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        addComponent(this, scrollPane, 0, 1);
    }

    /**
     * Set the results of the buy and hold strategy for the inputted stock.
     * 
     * @param stock
     */
    public void setBuyAndHoldResults(Stock stock) {
        startPriceAndDateValues.setText(stock.getBuyAndHoldStartDate() + "@ $" + stock.getBuyAndHoldStartPrice());
        endPriceAndDateValues.setText(stock.getBuyAndHoldEndDate() + "@ $" + stock.getBuyAndholdEndPrice());
        returnsValues.setText("$" + stock.getBuyAndHoldReturn() + ", " + stock.getBuyAndHoldPercent());
        repaint();
    }

    /**
     * Set the results of the selected strategy for the inputted stock
     * 
     * @param stock
     * @param strategy
     */
    public void setStrategyResults(Stock stock, String strategy) {
        strategyResults.removeAll();
        ArrayList<LocalDate> buyDates = new ArrayList<>();
        ArrayList<LocalDate> sellDates = new ArrayList<>();
        ArrayList<Double> buyPrices = new ArrayList<>();
        ArrayList<Double> sellPrices = new ArrayList<>();
        if (strategy.equals("trend")) {
            stratTitle.setText("Trend Following Strategy");
            stratTitle.setFont(new Font("Arial", Font.BOLD, 16));
            addComponent(strategyResults, stratTitle, 0, 0);
            stratOpenPosition.setText("Open position: " + Boolean.toString(stock.getOpenTrendPosition()));
            buyDates = stock.getTrendBuyDates();
            sellDates = stock.getTrendSellDates();
            buyPrices = stock.getTrendBuyPrices();
            sellPrices = stock.getTrendSellPrices();
            stratReturnValues.setText("$" + stock.getTrendTotalReturn() + ", " + stock.getTrendPercentReturn());
        } else {
            stratTitle.setText("Simple Moving Average Strategy");
            stratTitle.setFont(new Font("Arial", Font.BOLD, 16));
            addComponent(strategyResults, stratTitle, 0, 0);
            stratOpenPosition.setText("Open position: " + Boolean.toString(stock.getOpenSimplePosition()));
            buyDates = stock.getSimpleBuyDates();
            sellDates = stock.getSimpleSellDates();
            buyPrices = stock.getSimpleBuyPrices();
            sellPrices = stock.getSimpleSellPrices();
            stratReturnValues.setText("$" + stock.getSimpleTotalReturn() + ", " + stock.getSimplePercentReturn());
        }

        // go buy and sell results
        int i = 0;
        for (; i < buyDates.size(); i++) {
            if (buyDates.get(i) != null) {
                addComponent(strategyResults, new JLabel("BUY: " + buyDates.get(i) + " @ $" + buyPrices.get(i)), i + 1, 0);
            } else if (sellDates.get(i) != null) {
                addComponent(strategyResults, new JLabel("SELL: " + sellDates.get(i) + " @ $" + sellPrices.get(i)), i + 1, 0);
            }
        }

        addComponent(strategyResults, stratOpenPosition, i, 0);
        addComponent(strategyResults, stratReturnValues, i, 0);

        strategyResults.revalidate();
        strategyResults.repaint();
    }

    /**
     * Clear the strategy results panel
     */
    public void clearStrategyResultsPanel() {
        strategyResults.removeAll();
        strategyResults.revalidate();
        strategyResults.repaint();
    }

    /**
     * Add component to the inputted panel at the desired location
     * 
     * @param panel
     * @param component
     * @param row
     * @param column
     */
    private static void addComponent(JPanel panel, Component component, int row, int column) {

        gbConstraints.gridx = column;
        gbConstraints.gridy = row;

        gbLayout.setConstraints(component, gbConstraints);
        panel.add(component, gbConstraints);
    }
}
