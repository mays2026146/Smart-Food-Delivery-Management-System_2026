package com.smartfood.domain;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persisted delivery pricing rules configured by the manager. */
public class DeliveryPricingConfig {
    private static final Path FILE = Path.of("data", "delivery-pricing.properties");
    private double baseFee = 5.0;
    private double perKmFee = 1.5;
    private double expressSurcharge = 8.0;
    private double scheduledSurcharge = 2.0;

    public static DeliveryPricingConfig load() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();
        if (!Files.exists(FILE)) { config.save(); return config; }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            config.baseFee = nonNegative(p.getProperty("baseFee"), config.baseFee);
            config.perKmFee = nonNegative(p.getProperty("perKmFee"), config.perKmFee);
            config.expressSurcharge = nonNegative(p.getProperty("expressSurcharge"), config.expressSurcharge);
            config.scheduledSurcharge = nonNegative(p.getProperty("scheduledSurcharge"), config.scheduledSurcharge);
        } catch (IOException ex) { throw new IllegalStateException("تعذر قراءة إعدادات رسوم التوصيل", ex); }
        return config;
    }
    private static double nonNegative(String value, double fallback) {
        if (value == null) return fallback;
        double n = Double.parseDouble(value);
        if (!Double.isFinite(n) || n < 0) throw new IllegalArgumentException("رسوم التوصيل يجب أن تكون أرقاماً موجبة");
        return n;
    }
    public synchronized void save() {
        Properties p = new Properties();
        p.setProperty("baseFee", Double.toString(baseFee)); p.setProperty("perKmFee", Double.toString(perKmFee));
        p.setProperty("expressSurcharge", Double.toString(expressSurcharge)); p.setProperty("scheduledSurcharge", Double.toString(scheduledSurcharge));
        try { Files.createDirectories(FILE.getParent()); try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "Smart Food delivery pricing - configured by manager"); } }
        catch (IOException ex) { throw new IllegalStateException("تعذر حفظ إعدادات رسوم التوصيل", ex); }
    }
    public double getBaseFee(){return baseFee;} public double getPerKmFee(){return perKmFee;}
    public double getExpressSurcharge(){return expressSurcharge;} public double getScheduledSurcharge(){return scheduledSurcharge;}
    public void setBaseFee(double value){baseFee=validate(value);} public void setPerKmFee(double value){perKmFee=validate(value);}
    public void setExpressSurcharge(double value){expressSurcharge=validate(value);} public void setScheduledSurcharge(double value){scheduledSurcharge=validate(value);}
    private double validate(double value){if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException("الرسوم لا يمكن أن تكون سالبة");return Math.round(value*100.0)/100.0;}
    public double calculateFee(OrderType type, double distanceKm) {
        if (type == null || !Double.isFinite(distanceKm) || distanceKm < 0) throw new IllegalArgumentException("نوع الطلب والمسافة مطلوبان");
        double fee = baseFee + perKmFee * distanceKm;
        if (type == OrderType.EXPRESS) fee += expressSurcharge;
        if (type == OrderType.SCHEDULED) fee += scheduledSurcharge;
        return Math.round(fee * 100.0) / 100.0;
    }
}
