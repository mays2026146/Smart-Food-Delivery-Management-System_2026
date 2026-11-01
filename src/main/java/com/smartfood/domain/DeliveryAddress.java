package com.smartfood.domain;

/**
 * Represents a customer's delivery address.
 */
public class DeliveryAddress implements java.io.Serializable {

    private final String city;
    private final String street;

    public DeliveryAddress(String city, String street) {
        this.city = city;
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    /**
     * An address is valid when both city and street are provided.
     */
    public boolean isValid() {
        return city != null && !city.isBlank()
                && street != null && !street.isBlank();
    }

    @Override
    public String toString() {
        return street + ", " + city;
    }
}
