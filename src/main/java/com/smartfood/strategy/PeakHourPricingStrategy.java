package com.smartfood.strategy;
public class PeakHourPricingStrategy implements DeliveryPricingStrategy { public double calculate(double km){ NormalPricingStrategy.validate(km); return NormalPricingStrategy.round((5.0+km*1.5)*1.35); } }
