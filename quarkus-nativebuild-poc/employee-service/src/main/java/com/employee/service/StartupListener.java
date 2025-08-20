package com.employee.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;
import java.time.Duration;
import java.time.Instant;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;

/**
 * Startup listener to log JVM memory usage and startup time
 */
@ApplicationScoped
public class StartupListener {
	private static final Logger LOG = Logger.getLogger(StartupListener.class);
	private Instant startTime;

	public void onStart(@Observes StartupEvent ev) {
		startTime = Instant.now();

        LOG.info("✅ StartupListener is working!");
		logMemoryUsage("Startup");
		logStartupTime();
	}

	public void onShutdown(@Observes ShutdownEvent ev) {
		Duration uptime = (startTime == null) ? Duration.ZERO : Duration.between(startTime, Instant.now());
		LOG.info("🛑 Employee Service shutting down. Total uptime: " + formatDuration(uptime));
		logMemoryUsage("Shutdown");
	}

	private void logMemoryUsage(String phase) {
		MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
		MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
		MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();

		LOG.info("📊 Memory Usage at " + phase + ":");
		LOG.info("   Heap Memory:");
		LOG.info("     Used: " + formatBytes(heapUsage.getUsed()));
		LOG.info("     Committed: " + formatBytes(heapUsage.getCommitted()));
		LOG.info("     Max: " + formatBytes(heapUsage.getMax()));
		LOG.info("   Non-Heap Memory:");
		LOG.info("     Used: " + formatBytes(nonHeapUsage.getUsed()));
		LOG.info("     Committed: " + formatBytes(nonHeapUsage.getCommitted()));
		LOG.info("     Max: " + formatBytes(nonHeapUsage.getMax()));

		double heapEfficiency = (heapUsage.getCommitted() == 0) ? 0.0 : (double) heapUsage.getUsed() / heapUsage.getCommitted() * 100;
		LOG.info("   Heap Memory Efficiency: " + String.format("%.2f", heapEfficiency) + "%");
	}

	private void logStartupTime() {
		RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
		long uptime = runtimeBean.getUptime();
		LOG.info("⏱️  JVM Uptime: " + formatDuration(Duration.ofMillis(uptime)));
		LOG.info("☕ JVM Version: " + System.getProperty("java.version"));
		LOG.info("🏭 JVM Vendor: " + System.getProperty("java.vendor"));
		LOG.info("💾 Available Processors: " + Runtime.getRuntime().availableProcessors());
	}

	private String formatBytes(long bytes) {
		if (bytes < 1024) return bytes + " B";
		int exp = (int) (Math.log(bytes) / Math.log(1024));
		String pre = "KMGTPE".charAt(exp - 1) + "";
		return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
	}

	private String formatDuration(Duration duration) {
		long hours = duration.toHours();
		long minutes = duration.toMinutesPart();
		long seconds = duration.toSecondsPart();
		long millis = duration.toMillisPart();

		if (hours > 0) {
			return String.format("%dh %dm %ds %dms", hours, minutes, seconds, millis);
		} else if (minutes > 0) {
			return String.format("%dm %ds %dms", minutes, seconds, millis);
		} else if (seconds > 0) {
			return String.format("%ds %dms", seconds, millis);
		} else {
			return String.format("%dms", millis);
		}
	}
}
