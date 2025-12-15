/**
 * Daniel Kollar-Gasiewski
 * 
 * This class creates the TrendsPanel which displays the graphical aspects 
 * of the stock
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class TrendsPanel extends JPanel {

    private Stock stock = null;

    /**
     * The constructor of the TrendsPanel class. Adds the labels that define
     * the y and x axis.
     */
    public TrendsPanel() {
        setLayout(new BorderLayout());

        JLabel dateLabel = new JLabel("date");
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        dateLabel.setVerticalAlignment(SwingConstants.BOTTOM);
        add(dateLabel, BorderLayout.SOUTH);

        JLabel priceLabel = new JLabel("$");
        priceLabel.setHorizontalAlignment(SwingConstants.LEFT);
        priceLabel.setVerticalAlignment(SwingConstants.TOP);
        add(priceLabel, BorderLayout.NORTH);
        
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
    }

    /**
     * Sets the stock for the TrendsPanel to display
     * 
     * @param stock
     */
    public void setStock(Stock stock) {
        this.stock = stock;
        repaint();
    }

    /**
     * Overrides the paintComponent function of the JPanel class. This function
     * draws all of the grid and trend lines for the panel.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // draw grid lines spanning width of panel
        int yValuesSpacing = (getHeight()) / 6;
        g.setColor(Color.GRAY);
        g.drawLine(0, yValuesSpacing, getWidth(), yValuesSpacing);
        g.drawLine(0, yValuesSpacing * 2, getWidth(), yValuesSpacing * 2);
        g.drawLine(0, yValuesSpacing * 3, getWidth(), yValuesSpacing * 3);
        g.drawLine(0, yValuesSpacing * 4, getWidth(), yValuesSpacing * 4);
        g.drawLine(0, yValuesSpacing * 5, getWidth(), yValuesSpacing * 5);
        
        // draw grid lines spanning height of panel
        int xValuesSpacing = (getWidth()) / 6;
        g.setColor(Color.GRAY);
        g.drawLine(xValuesSpacing, 0, xValuesSpacing, getHeight());
        g.drawLine(xValuesSpacing * 2, 0, xValuesSpacing * 2, getHeight());
        g.drawLine(xValuesSpacing * 3, 0, xValuesSpacing * 3, getHeight());
        g.drawLine(xValuesSpacing * 4, 0, xValuesSpacing * 4, getHeight());
        g.drawLine(xValuesSpacing * 5, 0, xValuesSpacing * 5, getHeight());

        // trend line of data
        if (stock != null) {

            // get coordinates for the dates of the stock
            int[] dateCoordinates = getDateCoordinates(stock.getMaxDate(), stock.getMinDate(), stock.getDates(), getWidth());

            // give max and min price a 5% buffer
            double maxPriceWithBuffer = stock.getMaxPrice() * 1.05;
            double minPriceWithBuffer = stock.getMinPrice() - (stock.getMinPrice() * 0.05);

            // get coordinates for the prices of the stock
            int[] priceCoordinates = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getPrices(), getHeight());

            int numPoints = stock.getDates().size(); // dates and prices will always be same size

            // draw price line
            g.setColor(Color.BLACK);
            g.drawPolyline(dateCoordinates, priceCoordinates, numPoints);

            // add price labels across the y-axis based on the min/max price
            double priceRange = maxPriceWithBuffer - minPriceWithBuffer;
            double priceInterval = priceRange / 6;

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString(String.format("%.2f", minPriceWithBuffer + priceInterval), 5, yValuesSpacing * 5);
            g.drawString(String.format("%.2f", minPriceWithBuffer + (priceInterval * 2)), 5, yValuesSpacing * 4);
            g.drawString(String.format("%.2f", minPriceWithBuffer + (priceInterval * 3)), 5, yValuesSpacing * 3);
            g.drawString(String.format("%.2f", minPriceWithBuffer + (priceInterval * 4)), 5, yValuesSpacing * 2);
            g.drawString(String.format("%.2f", minPriceWithBuffer + (priceInterval * 5)), 5, yValuesSpacing);

            // add date labels across the x-axis based on the min/max date
            long maxDateEpoch = stock.getMaxDate().toEpochDay();
            long minDateEpoch = stock.getMinDate().toEpochDay();
            long dateRange = maxDateEpoch - minDateEpoch;
            long dateInterval = dateRange / 6;
            g.drawString(LocalDate.ofEpochDay(minDateEpoch + dateInterval).toString(), xValuesSpacing, getHeight());
            g.drawString(LocalDate.ofEpochDay(minDateEpoch + (dateInterval * 2)).toString(), xValuesSpacing * 2, getHeight());
            g.drawString(LocalDate.ofEpochDay(minDateEpoch + (dateInterval * 3)).toString(), xValuesSpacing * 3, getHeight());
            g.drawString(LocalDate.ofEpochDay(minDateEpoch + (dateInterval * 4)).toString(), xValuesSpacing * 4, getHeight());
            g.drawString(LocalDate.ofEpochDay(minDateEpoch + (dateInterval * 5)).toString(), xValuesSpacing * 5, getHeight());

            
            if (stock.getTrendStratActive()) {
                // if trend following strategy is active, draw the short and long term moving average lines
                // get coordinates for the prices of the short term average
                int[] shortTermAvgCoordinates = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getShortTermMovingAverage(), getHeight());
                g.setColor(Color.RED);
                g.drawPolyline(dateCoordinates, shortTermAvgCoordinates, numPoints);

                // get coordinates for the prices of the long term average
                int[] longTermAvgCoordinates = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getLongTermMovingAverage(), getHeight());
                g.setColor(Color.BLUE);
                g.drawPolyline(dateCoordinates, longTermAvgCoordinates, numPoints);

                // mark buy and sell points
                int[] buyDateCoords = getDateCoordinates(stock.getMaxDate(), stock.getMinDate(), stock.getTrendBuyDates(), getWidth());
                int[] sellDateCoords = getDateCoordinates(stock.getMaxDate(), stock.getMinDate(), stock.getTrendSellDates(), getWidth());
                int[] buyPriceCoords = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getTrendBuyPrices(), getHeight());
                int[] sellPriceCoords = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getTrendSellPrices(), getHeight());

                for (int i = 0; i < buyDateCoords.length; i++) {
                    if (buyDateCoords[i] > 0) {
                        g.drawString("B", buyDateCoords[i], buyPriceCoords[i]);
                    }  
                }
                for (int i = 0; i < sellDateCoords.length; i++) {
                    if (sellDateCoords[i] > 0) {
                        g.drawString("S", sellDateCoords[i], sellPriceCoords[i]);
                    }  
                }
            } else if (stock.getSimpleStratActive()) { 
                // if simple moving average strategy is active, draw the simple moving average lines
                int[] simpleMovingAvgCoordinates = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getsimpleMovingAverage(), getHeight());
                g.setColor(Color.GREEN.darker());
                g.drawPolyline(dateCoordinates, simpleMovingAvgCoordinates, numPoints);

                // mark buy and sell points
                int[] buyDateCoords = getDateCoordinates(stock.getMaxDate(), stock.getMinDate(), stock.getSimpleBuyDates(), getWidth());
                int[] sellDateCoords = getDateCoordinates(stock.getMaxDate(), stock.getMinDate(), stock.getSimpleSellDates(), getWidth());
                int[] buyPriceCoords = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getSimpleBuyPrices(), getHeight());
                int[] sellPriceCoords = getPriceCoordinates(maxPriceWithBuffer, minPriceWithBuffer, stock.getSimpleSellPrices(), getHeight());

                for (int i = 0; i < buyDateCoords.length; i++) {
                    if (buyDateCoords[i] > 0) {
                        g.drawString("B", buyDateCoords[i], buyPriceCoords[i]);
                    }  
                }
                for (int i = 0; i < sellDateCoords.length; i++) {
                    if (sellDateCoords[i] > 0) {
                        g.drawString("S", sellDateCoords[i], sellPriceCoords[i]);
                    }  
                }
            }
        }
    }

    /**
     * This method determines the x based coordinates based on the provided date values.
     * This coordinates are made realtive to the min and max date, and the width
     * of the panel.
     * 
     * 
     * @param max
     * @param min
     * @param dates
     * @param width
     * @return int[]
     */
    private int[] getDateCoordinates(LocalDate max, LocalDate min, ArrayList<LocalDate> dates, int width) {
        int[] dateCoordinates = new int[dates.size()];
        // first coordinate is beginning of panel
        dateCoordinates[0] = 0;
        for (int i = 1; i < dates.size() - 1; i++) {
            //determine x coordinate for each price
            if (dates.get(i) != null) {
                dateCoordinates[i] = toXCoordinate(max, min, dates.get(i), width);
            } else {
                dateCoordinates[i] = -1;
            }
        }
        // last coordinate is width of panel
        dateCoordinates[dates.size() - 1] = width;

        return dateCoordinates;
    }

    /**
     * This method determines the y based coordinates based on the provided price values.
     * This coordinates are made realtive to the min and max price, and the height
     * of the panel.
     * 
     * @param max
     * @param min
     * @param prices
     * @param height
     * @return int[]
     */
    private int[] getPriceCoordinates(double max, double min, ArrayList<Double> prices, int height) {
        int[] priceCoordinates = new int[prices.size()];
        for (int i = 0; i < prices.size(); i++) {
            if (prices.get(i) != null) {
                priceCoordinates[i] = toYCoordinate(max, min, prices.get(i), height);
            } else {
                priceCoordinates[i] = -1;
            }
            
        }
        return priceCoordinates;
    }

    /**
     * This method determines the relative x coordinate based on the provided date value.
     * 
     * @param max
     * @param min
     * @param value
     * @param width
     * @return int
     */
    private int toXCoordinate(LocalDate max, LocalDate min, LocalDate value, int width) {
        // need to transform local date to number value, best option is epoch date
        long minEpoch = min.toEpochDay();
        long maxEpoch = max.toEpochDay();
        long valueEpoch = value.toEpochDay();
        
        return (int) ((valueEpoch - minEpoch) * width / (maxEpoch - minEpoch));
    }

    /**
     * This method determines the relative y coordinate based on the provided price value.
     * 
     * @param max
     * @param min
     * @param value
     * @param height
     * @return int
     */
    private int toYCoordinate (double max, double min, double value, int height) {
        // get relative difference which is max - value and multiply be height
        // normalize by dividing by max - min which is the relative range
        // needs to be inverted since the y coordinate goes from the top
        return (int) ((max - value) * height / (max - min));
    }
}
