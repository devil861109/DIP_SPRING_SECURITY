package edu.unam.springsecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Solo para practicar el log. No hay base de datos ni cobros: los datos son inventados.
 * Paga cualquier pedido y funciona; el 500 falla a proposito.
 * En un sistema real, pagar seria un POST. Aqui es GET para probarlo desde el navegador.
 */
@Slf4j
@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private static final String TARJETA = "4111111111111111";

    @GetMapping("/{id}/pagar")
    public String pagar(@PathVariable int id) {
        log.debug("entrando a pagar id={}", id);
        try {
            cobrar(id);
            log.info("pedido pagado id={} tarjeta=****{}", id, ultimosCuatro());
            return "Pedido " + id + " pagado";
        } catch (IllegalStateException e) {
            log.error("no se pudo pagar id={}", id, e);
            return "No se pudo pagar. Intenta de nuevo.";
        }
    }

    private String ultimosCuatro() {
        return TARJETA.substring(TARJETA.length() - 4);
    }

    private void cobrar(int id) {
        if (id == 500) {
            throw new IllegalStateException("El banco no respondio");
        }
    }
}
