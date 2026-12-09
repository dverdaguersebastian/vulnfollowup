package es.nebrija.vulnfollowup.concurrency;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Configuración del pool de hilos ExecutorService para tareas pesadas en segundo plano
 * (importaciones JSON masivas y generación de informes).
 */
@Configuration
public class ConcurrencyConfig {

    @Bean(name = "vulnTaskExecutor", destroyMethod = "shutdown")
    public ExecutorService vulnTaskExecutor() {
        ThreadFactory namedFactory = new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r, "vulnfollowup-worker-" + counter.getAndIncrement());
                thread.setDaemon(false);
                return thread;
            }
        };
        return Executors.newFixedThreadPool(4, namedFactory);
    }
}
