package com.smartfood.application;
import java.time.LocalDateTime;
/** Production clock backed by the system clock. */
public class SystemClockService implements ClockService { @Override public LocalDateTime now(){return LocalDateTime.now();} }
