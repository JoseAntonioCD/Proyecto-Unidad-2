package com.restaurante.controller;

import com.restaurante.model.DAO.PedidoDAO;
import com.restaurante.model.DAO.DetallePedidoDAO;
import com.restaurante.model.entity.Pedido;
import com.restaurante.model.entity.DetallePedido;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComandasController {

    private final PedidoDAO pedidoDAO;
    private final DetallePedidoDAO detallePedidoDAO;

    private List<Pedido> comandasPendientes;
    private List<DetallePedido> lineasComanda;

    private Pedido comandaSeleccionada;

    public ComandasController() {
        this.pedidoDAO = new PedidoDAO();
        this.detallePedidoDAO = new DetallePedidoDAO();

        this.comandasPendientes = new ArrayList<>();
        this.lineasComanda = new ArrayList<>();
    }

    // Carga todos los pedidos pendientes.
    public void cargarComandasPendientes() throws SQLException {
        comandasPendientes = pedidoDAO.obtenerPendientes();
    }

    // Devuelve las comandas pendientes.
    public List<Pedido> getComandasPendientes() {
        return comandasPendientes;
    }

    // Selecciona una comanda y carga sus líneas.
    public void seleccionarComanda(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "La comanda seleccionada no puede ser null"
            );
        }

        comandaSeleccionada = pedido;

        lineasComanda = detallePedidoDAO.obtenerPorPedido(pedido);
    }

    // Devuelve las líneas de la comanda seleccionada.
    public List<DetallePedido> getLineasComanda() {
        return lineasComanda;
    }

    // Devuelve la comanda seleccionada.
    public Pedido getComandaSeleccionada() {
        return comandaSeleccionada;
    }

    // Marca una comanda como servida.
    public void marcarComoServido(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "La comanda no puede ser null"
            );
        }

        pedidoDAO.marcarComoServido(pedido.getId());

        pedido.setEstado("SERVIDO");

        // Quitamos la comanda de la lista de pendientes.
        comandasPendientes.removeIf(
                p -> p.getId() == pedido.getId()
        );

        // Si era la comanda seleccionada, limpiamos sus líneas.
        if (comandaSeleccionada != null
                && comandaSeleccionada.getId() == pedido.getId()) {

            comandaSeleccionada = null;
            lineasComanda.clear();
        }
    }
}

