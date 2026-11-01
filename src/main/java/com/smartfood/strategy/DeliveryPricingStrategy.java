package com.smartfood.strategy;
/** Computes the delivery fee for a given route distance. */
public interface DeliveryPricingStrategy { double calculate(double distanceKm); }
