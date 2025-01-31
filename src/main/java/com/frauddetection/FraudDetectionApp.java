package com.frauddetection;

import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.KeyedStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import java.time.Duration;
import java.util.List;

public class FraudDetectionApp {

    public static void main(String[] args) throws Exception {
        // Launch JavaFX UI in a separate thread
        new Thread(() -> FraudDetectionUI.main(args)).start();

        // Flink environment setup
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        FraudDetectionManager manager = new FraudDetectionManager();
        GestionRule gestionRule = new GestionRule();
        manager.startTransactionGenerator();
        List<Rule> activeRules = gestionRule.getActiveRules();
        if (activeRules.isEmpty()) {
            System.err.println("No active rules found in the database.");
            return;
        }

        // Transaction stream
        DataStream<Transaction> transactionStream = env
                .addSource(new RandomTransactionSource())
                .assignTimestampsAndWatermarks(
                        WatermarkStrategy.<Transaction>forBoundedOutOfOrderness(Duration.ofSeconds(5))
                                .withTimestampAssigner((transaction, timestamp) -> transaction.getTimeTamp())
                );

        // Keyed stream
        KeyedStream<Transaction, String> keyedStream = transactionStream.keyBy(transaction -> {
            for (Rule rule : activeRules) {
                if ("payerId".equals(rule.getGroupingKeyNames())) {
                    return transaction.getPayerId();
                } else if ("beneficiaryId".equals(rule.getGroupingKeyNames())) {
                    return transaction.getBeneficiaryId();
                }
            }
            throw new IllegalArgumentException("Invalid grouping key in any rule");
        });

        // Fraud detection process
        DataStream<Alert> alerts = keyedStream.process(new FraudDetectionProcessFunction(activeRules));

        // Outputs
        transactionStream.print("Transaction Stream");
        alerts.print("Alert Stream");

        // Sinks
        transactionStream.addSink(new TransactionSink());
        alerts.addSink(new AlertSink());

        env.execute("Fraud Detection Application");
    }
}
