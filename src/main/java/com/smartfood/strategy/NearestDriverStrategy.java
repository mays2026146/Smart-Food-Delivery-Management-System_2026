package com.smartfood.strategy;
import com.smartfood.domain.*; import java.util.*;
public class NearestDriverStrategy implements DriverSelectionStrategy {
 public Driver select(List<Driver> drivers, Order order, double distanceKm) { return drivers.stream().filter(d -> d.getStatus()==DriverStatus.AVAILABLE && d.canDeliver(distanceKm, order.getTotalItemCount())).min(Comparator.comparingDouble(Driver::getDistanceFromRestaurantKm)).orElse(null); }
}
