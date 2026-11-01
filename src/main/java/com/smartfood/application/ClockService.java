package com.smartfood.application;
import java.time.LocalDateTime;
/** Injectable clock boundary for deterministic date/time tests. */
public interface ClockService { LocalDateTime now(); }
