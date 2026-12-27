package edu.unam.springsecurity.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Solo para practicar el log. No hay base de datos ni cobros: los datos son inventados.
 * Paga cualquier pedido y funciona; el 500 falla a proposito.
 * En un sistema real, pagar seria un POST. Aqui es GET para probarlo desde el navegador.
 */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private static final String TARJETA = "4111111111111111";

    @GetMapping("/{id}/pagar")
    public String pagar(@PathVariable int id) {
        System.out.println("Entrando a pagar...");
        System.out.println("Cobrando a la tarjeta " + TARJETA);
        try {
            cobrar(id);
            System.out.println("Pedido " + id + " pagado");
            return "Pedido " + id + " pagado";
        } catch (IllegalStateException e) {
            System.out.println("Error al pagar");
            return "No se pudo pagar. Intenta de nuevo.";
        }
    }

    private void cobrar(int id) {
        if (id == 500) {
            throw new IllegalStateException("El banco no respondio");
        }
    }
}
