package com.example.kafka.producer;

import com.example.kafka.model.Commande;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class CommandeProducer {

    private final KafkaTemplate<String, Commande> kafkaTemplate;

    public CommandeProducer(
            KafkaTemplate<String, Commande> kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Commande>>
    envoyerCommande(Commande commande) {

        return kafkaTemplate.send(
                "commandes",
                commande.id(),
                commande
        );
    }
}
