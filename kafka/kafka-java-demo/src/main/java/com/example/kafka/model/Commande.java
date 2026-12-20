package com.example.kafka.model;

import java.util.UUID;

public record Commande(
        String id,
        String client,
        double montant,
        String statut
) {

    public static Commande nouvelle(
            String client,
            double montant) {

        return new Commande(
                UUID.randomUUID().toString(),
                client,
                montant,
                "NOUVELLE"
        );
    }
}
