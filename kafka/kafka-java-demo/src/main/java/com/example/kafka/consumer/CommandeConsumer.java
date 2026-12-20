package com.example.kafka.consumer;

import com.example.kafka.model.Commande;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class CommandeConsumer {

    @KafkaListener(
        topics = "commandes",
        groupId = "groupe-commandes"
    )
    public void recevoirCommande(Commande commande) {

        System.out.println("==========================");

        System.out.println("Nouvelle commande reçue");

        System.out.println("ID : " + commande.id());

        System.out.println("Client : " + commande.client());

        System.out.println("Montant : " + commande.montant());

        System.out.println("Statut : " + commande.statut());

        System.out.println("==========================");
    }
}
