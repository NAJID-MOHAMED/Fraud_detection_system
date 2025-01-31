package com.frauddetection;

import org.apache.flink.streaming.api.functions.sink.SinkFunction;

public class AlertSink implements SinkFunction<Alert> {

    @Override
    public void invoke(Alert value, Context context) {
        // Logique simple pour afficher ou sauvegarder l'alerte
        System.out.println("Alert received: " + value);
        // Ajoutez ici d'autres actions, comme écrire dans une base de données ou un fichier
    }
}
