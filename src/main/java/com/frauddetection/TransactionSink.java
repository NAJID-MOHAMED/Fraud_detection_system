package com.frauddetection;

import javafx.application.Platform;
import org.apache.flink.streaming.api.functions.sink.SinkFunction;

public class TransactionSink implements SinkFunction<Transaction> {

    @Override
    public void invoke(Transaction value, Context context) {
        Platform.runLater(()->{
            System.out.println("Transaction received: " + value);

        });
    }
}
