package com.github.johrstrom.listener;

import com.github.johrstrom.collector.JMeterCollectorRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PushGateway {

    private static final Logger log = LoggerFactory.getLogger(PushGateway.class);

    private final io.prometheus.client.exporter.PushGateway pg;
    private final String jobName;
    private final int interval;
    private final ScheduledExecutorService scheduler;

    public PushGateway(String hostName, String jobName, int interval) throws MalformedURLException {
        log.info("Configurando PushGateway: Host={}, JobName={}", hostName, jobName);

        URL url = new URL(hostName);
        pg = new io.prometheus.client.exporter.PushGateway(url);
        scheduler = Executors.newScheduledThreadPool(1);
        this.jobName = jobName;
        this.interval = interval;
    }

    public void start() {
        log.info("Iniciando processo que envia métricas ao PushGateway em um intervalo de {} segundos", interval);
        scheduler.scheduleAtFixedRate(this::send, 0, this.interval, TimeUnit.SECONDS);
    }

    private void send() {
        try {
            log.debug("Enviando as métricas para o PushGateway - {}", LocalDateTime.now());
            pg.pushAdd(JMeterCollectorRegistry.getInstance(), jobName);
            log.debug("Métricas enviadas para o PushGateway");
        } catch (IOException e) {
            log.error("Erro ao enviar as métricas para o PushGateway", e);
        }
    }

    public void finish() {
        this.send();
        log.info("Finalizando processo que envia métricas ao PushGateway");
        this.scheduler.shutdown();
    }

}
