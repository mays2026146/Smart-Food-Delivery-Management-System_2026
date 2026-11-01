package com.smartfood.strategy;

import com.smartfood.domain.Driver;
import com.smartfood.domain.Order;
import java.util.List;

/** Strategy for selecting an eligible delivery driver. */
public interface DriverSelectionStrategy { Driver select(List<Driver> drivers, Order order, double distanceKm); }
