package com.example.kafka.controller;

import com.example.kafka.model.Commande;
import com.example.kafka.producer.CommandeProducer;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeProducer producer;

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<Commande>>
    creerCommande(@RequestBody CommandeRequest request) {

        Commande commande = Commande.nouvelle(
                request.client(),
                request.montant()
        );

        return producer.envoyerCommande(commande)
        .handle((result, ex) -> {
            if (ex != null) {
                ex.printStackTrace();
                return ResponseEntity.internalServerError().build();
            }
            return ResponseEntity.accepted().body(commande);
        });

    }

    public record CommandeRequest(
            String client,
            double montant
    ) {}
}
