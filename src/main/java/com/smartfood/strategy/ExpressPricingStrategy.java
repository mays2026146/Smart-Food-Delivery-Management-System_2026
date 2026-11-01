package com.smartfood.strategy;
public class ExpressPricingStrategy implements DeliveryPricingStrategy { public double calculate(double km){ NormalPricingStrategy.validate(km); return NormalPricingStrategy.round(5.0+km*1.5+8.0); } }
