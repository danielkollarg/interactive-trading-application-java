/**
 * Daniel Kollar-Gasiewski
 * 
 * This class defines the Stock object that contains all information related
 * to a stock, and defines the trading strategies.
 */

import java.time.LocalDate;
import java.util.ArrayList;

public class Stock {
    private String name;
    private ArrayList<LocalDate> dates;
    private ArrayList<Double> prices;

    private LocalDate minDate;
    private LocalDate maxDate;

    private double minPrice;
    private double maxPrice;

    private double buyAndHoldStartPrice;
    private double buyAndholdEndPrice;

    private LocalDate buyAndHoldStartDate;
    private LocalDate buyAndHoldEndDate;

    private String buyAndHoldTotalReturn;
    private String buyandHoldPercentReturn;

    private ArrayList<Double> shortTermMovingAverage = new ArrayList<>();
    private ArrayList<Double> longTermMovingAverage = new ArrayList<>();
    private ArrayList<LocalDate> trendBuyDates = new ArrayList<>();
    private ArrayList<LocalDate> trendSellDates = new ArrayList<>();
    private ArrayList<Double> trendBuyPrices = new ArrayList<>();
    private ArrayList<Double> trendSellPrices = new ArrayList<>();
    private String trendTotalReturn;
    private String trendPercentReturn;
    private boolean openTrendPosition;
    private boolean trendStratActive = false;


    private ArrayList<Double> simpleMovingAverage = new ArrayList<>();
    private ArrayList<LocalDate> simpleBuyDates = new ArrayList<>();
    private ArrayList<LocalDate> simpleSellDates = new ArrayList<>();
    private ArrayList<Double> simpleBuyPrices = new ArrayList<>();
    private ArrayList<Double> simpleSellPrices = new ArrayList<>();
    private String simpleTotalReturn;
    private String simplePercentReturn;
    private boolean openSimplePosition;
    private boolean simpleStratActive = false;


    /**
     * The constructor for the Stock class.
     * 
     * @param name
     */
    Stock(String name) {
        this.name = name;
        dates = new ArrayList<>();
        prices = new ArrayList<>();
        minDate = LocalDate.parse("9999-01-01");
        maxDate = LocalDate.parse("0000-01-01");
        minPrice = Double.MAX_VALUE;
        maxPrice = 0.0;
    }

    public String getName() {
        return this.name;
    }

    public ArrayList<LocalDate> getDates() {
        return this.dates;
    }

     public ArrayList<Double> getPrices() {
        return this.prices;
    }

    public Double getMinPrice() {
        return this.minPrice;
    }

    public Double getMaxPrice() {
        return this.maxPrice;
    }

    public LocalDate getMinDate() {
        return this.minDate;
    }

    public LocalDate getMaxDate() {
        return this.maxDate;
    }

    public LocalDate getBuyAndHoldStartDate() {
        return this.buyAndHoldStartDate;
    }

    public LocalDate getBuyAndHoldEndDate() {
        return this.buyAndHoldEndDate;
    }

    public Double getBuyAndHoldStartPrice() {
        return this.buyAndHoldStartPrice;
    }

    public Double getBuyAndholdEndPrice() {
        return this.buyAndholdEndPrice;
    }

    public String getBuyAndHoldReturn() {
        return this.buyAndHoldTotalReturn;
    }

    public String getBuyAndHoldPercent() {
        return this.buyandHoldPercentReturn;
    }

    public ArrayList<Double> getShortTermMovingAverage() {
        return this.shortTermMovingAverage;
    }

    public ArrayList<Double> getLongTermMovingAverage() {
        return this.longTermMovingAverage;
    }

    public ArrayList<LocalDate> getTrendBuyDates() {
        return this.trendBuyDates;
    }
    
    public ArrayList<LocalDate> getTrendSellDates() {
        return this.trendSellDates;
    }

    public ArrayList<Double> getTrendBuyPrices() {
        return this.trendBuyPrices;
    }

    public ArrayList<Double> getTrendSellPrices() {
        return this.trendSellPrices;
    }

    public boolean getOpenTrendPosition() {
        return this.openTrendPosition;
    }

    public String getTrendTotalReturn() {
        return this.trendTotalReturn;
    }

    public String getTrendPercentReturn() {
        return this.trendPercentReturn;
    }

    public boolean getTrendStratActive() {
        return this.trendStratActive;
    }

    public ArrayList<Double> getsimpleMovingAverage() {
        return this.simpleMovingAverage;
    }

    public ArrayList<LocalDate> getSimpleBuyDates() {
        return this.simpleBuyDates;
    }
    
    public ArrayList<LocalDate> getSimpleSellDates() {
        return this.simpleSellDates;
    }

    public ArrayList<Double> getSimpleBuyPrices() {
        return this.simpleBuyPrices;
    }

    public ArrayList<Double> getSimpleSellPrices() {
        return this.simpleSellPrices;
    }

    public boolean getOpenSimplePosition() {
        return this.openSimplePosition;
    }

    public String getSimpleTotalReturn() {
        return this.simpleTotalReturn;
    }

    public String getSimplePercentReturn() {
        return this.simplePercentReturn;
    }

    public boolean getSimpleStratActive() {
        return this.simpleStratActive;
    }

    /**
     * Takes in a date and price and adds them to their corresponding array lists.
     * 
     * @param date
     * @param price
     */
    public void addDatePrice(String date, Double price) {
        LocalDate dateLocal = LocalDate.parse(date);
        dates.add(dateLocal);
        prices.add(price);

        if (dateLocal.isBefore(minDate)) {
            minDate = dateLocal;
        }
        if (dateLocal.isAfter(maxDate)) {
            maxDate = dateLocal;
        }

        minPrice = Math.min(minPrice, price);
        maxPrice = Math.max(maxPrice, price);
    }

    /**
     * Runs the buy and hold strategy and records the results
     */
    public void runBuyHoldStrategy() {
        buyAndHoldStartDate = dates.getFirst();
        buyAndHoldEndDate = dates.getLast();

        buyAndHoldStartPrice = prices.getFirst();
        buyAndholdEndPrice = prices.getLast();

        // calculate total return
        // end price - start price
        buyAndHoldTotalReturn = String.format("%.2f", prices.getLast() - prices.getFirst());

        // calculate return
        // total return / start price
        buyandHoldPercentReturn = String.format("%.2f", ((prices.getLast() - prices.getFirst()) / prices.getFirst()) * 100) + '%';
    }

    /**
     * Runs the trend following strategy and records the results. Takes in values
     * for the short and long term moving average windows.
     * 
     * @param shortTermMovingAverageWindow
     * @param longTermMovingAverageWindow
     */
    public void runTrendFollowingStrategy(int shortTermMovingAverageWindow, int longTermMovingAverageWindow) {
        trendStratActive = true;
        simpleStratActive = false;

        // calculate short term moving average
        shortTermMovingAverage = calculateMovingAverage(shortTermMovingAverageWindow);
        // calculate long term moving average
        longTermMovingAverage = calculateMovingAverage(longTermMovingAverageWindow);

        // clear old results
        trendBuyDates.clear();
        trendBuyPrices.clear();
        trendSellDates.clear();
        trendSellPrices.clear();


        // when short term avg crosses above long term avg signals buy
        // when short term avg crosses below long term avg signals sell
        // buy needs to happen first
        double buyPrice = 0.0;
        double firstBuyPrice = 0.0;
        double totalReturn = 0.0;
        int i = 0;
        while (shortTermMovingAverage.get(i) <= longTermMovingAverage.get(i)) {
            i++;
            trendBuyDates.add(null);
            trendBuyPrices.add(null);
            trendSellDates.add(null);
            trendSellPrices.add(null);
        }
        trendBuyDates.add(dates.get(i));
        trendBuyPrices.add(prices.get(i));
        trendSellDates.add(null);
        trendSellPrices.add(null);
        buyPrice = prices.get(i);
        firstBuyPrice = prices.get(i);
    
        boolean shortGreaterThanLong = true;
        i++;
        for (; i < dates.size(); i++) {
            if (shortTermMovingAverage.get(i) > longTermMovingAverage.get(i)) {
                if (!shortGreaterThanLong) { // buy
                    shortGreaterThanLong = true;
                    trendBuyDates.add(dates.get(i));
                    trendBuyPrices.add(prices.get(i));
                    buyPrice = prices.get(i);
                } else {
                    trendBuyDates.add(null);
                    trendBuyPrices.add(null);
                }
                trendSellDates.add(null);
                trendSellPrices.add(null);
            } else {
                if (shortGreaterThanLong) { // sell
                    shortGreaterThanLong = false;
                    trendSellDates.add(dates.get(i));
                    trendSellPrices.add(prices.get(i));
                    // calculate return
                    totalReturn += buyPrice - prices.get(i);
                    buyPrice = 0.0;
                } else {
                    trendSellDates.add(null);
                    trendSellPrices.add(null);
                }
                trendBuyDates.add(null);
                trendBuyPrices.add(null);
            }
        }

        // indicates open position
        if (buyPrice != 0.0) {
            this.openTrendPosition = true;
        } else {
            this.openTrendPosition = false;
        }

        // calculate returns
        this.trendTotalReturn = String.format("%.2f", totalReturn);
        this.trendPercentReturn = String.format("%.2f", (totalReturn / firstBuyPrice) * 100) + '%';
    }

    /**
     * Runs the simple moving average strategy and records the results. Takes in
     *  a value for the moving average window.
     * 
     * @param movingAverageWindow
     */
    public void runSimpleMovingAverageStrategy(int movingAverageWindow) {
        simpleStratActive = true;
        trendStratActive = false;
    
        // calculate simple moving average
        simpleMovingAverage = calculateMovingAverage(movingAverageWindow);

        // clear old results
        simpleBuyDates.clear();
        simpleBuyPrices.clear();
        simpleSellDates.clear();
        simpleSellPrices.clear();

        // if price is below simple moving average buy
        // if price is above simple moving average sell
        // buy needs to happen first
        double buyPrice = 0.0;
        double firstBuyPrice = 0.0;
        double totalReturn = 0.0;
        int i = 0;
        while (simpleMovingAverage.get(i) <= prices.get(i)) {
            i++;
            simpleBuyDates.add(null);
            simpleBuyPrices.add(null);
            simpleSellDates.add(null);
            simpleSellPrices.add(null);
        }
        simpleBuyDates.add(dates.get(i));
        simpleBuyPrices.add(prices.get(i));
        simpleSellDates.add(null);
        simpleSellPrices.add(null);
        buyPrice = prices.get(i);
        firstBuyPrice = prices.get(i);

        boolean priceLessThanSMA = true;
        i++;
        for (; i < dates.size(); i++) {
            if (prices.get(i) < simpleMovingAverage.get(i)) {
                if (!priceLessThanSMA) { // buy
                    priceLessThanSMA = true;
                    simpleBuyDates.add(dates.get(i));
                    simpleBuyPrices.add(prices.get(i));
                    buyPrice = prices.get(i);
                } else {
                    simpleBuyDates.add(null);
                    simpleBuyPrices.add(null);
                }
                simpleSellDates.add(null);
                simpleSellPrices.add(null);
            } else {
                if (priceLessThanSMA) { // sell
                    priceLessThanSMA = false;
                    simpleSellDates.add(dates.get(i));
                    simpleSellPrices.add(prices.get(i));
                    // calculate return
                    totalReturn += buyPrice - prices.get(i);
                    buyPrice = 0.0;
                } else {
                    simpleSellDates.add(null);
                    simpleSellPrices.add(null);
                }
                simpleBuyDates.add(null);
                simpleBuyPrices.add(null);
            }
        }

        // indicates open position
        if (buyPrice != 0.0) {
            this.openSimplePosition = true;
        } else {
            this.openSimplePosition = false;
        }

        // calculate returns
        this.simpleTotalReturn = String.format("%.2f", totalReturn);
        this.simplePercentReturn = String.format("%.2f", (totalReturn / firstBuyPrice) * 100) + '%';
    }

    /**
     * Resets trading strategy indicators
     */
    public void resetTradingStrats() {
        trendStratActive = false;
        simpleStratActive = false;
    }

    /**
     * Calculates the moving average based on the giving window
     * 
     * @param movingAverageWindow
     * @return ArrayList<Double>
     */
    private ArrayList<Double> calculateMovingAverage(int movingAverageWindow) {
        ArrayList<Double> movingAverages = new ArrayList<>();
        Double movingTotal = prices.getFirst();
        int left = 0;
        int right = 1;
        movingAverages.add(movingTotal);
        while (right < prices.size()) {
            movingTotal += prices.get(right);
            movingAverages.add(movingTotal / (right - left + 1));
            // check if numbers counted has hit desired window size, if so
            // subtract value on left index and increment
            if (right - left == movingAverageWindow - 1) {
                movingTotal -= prices.get(left);
                left++;
            }
            right++;
        }
        return movingAverages;
    } 
}
