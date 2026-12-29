package com.example.inventory.chapter02.application.port.out;

class FakeDemandForecastTest extends LoadDemandForecastPortContract {

    @Override
    protected LoadDemandForecastPort sellingDaily(long dailyDemand, int days) {
        return new FakeDemandForecast().willSellDaily(SEOUL, KEYBOARD, dailyDemand);
    }

    @Override
    protected LoadDemandForecastPort knowingNothing() {
        return new FakeDemandForecast();
    }
}
