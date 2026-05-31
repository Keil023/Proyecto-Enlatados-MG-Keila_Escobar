package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.PedidoController;
import com.enlatadosmg.entity.Pedido;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "pedidos", layout = MainLayout.class)
@PageTitle("Pedidos | Enlatados MG")
public class PedidoView extends VerticalLayout {

    private final PedidoController pedidoController;

    private final Grid<Pedido> grilla = new Grid<>(Pedido.class, false);

    private final TextField campoOrigen       = new TextField("Departamento Origen");
    private final TextField campoDestino      = new TextField("Departamento Destino");
    private final TextField campoCuiCliente   = new TextField("CUI Cliente");
    private final TextField campoCuiRep       = new TextField("CUI Repartidor");
    private final TextField campoPlacaVeh     = new TextField("Placa Vehiculo");
    private final IntegerField campoCajas     = new IntegerField("Num. Cajas");

    private final Button botonCrear           = new Button("Crear Pedido");
    private final Button botonLimpiar         = new Button("Limpiar");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public PedidoView(PedidoController pedidoController) {
        this.pedidoController = pedidoController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarGrilla();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Pedidos");
        Span subtitulo = new Span("Enlatados MG — Sistema Logistico");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Nuevo Pedido");

        campoOrigen.setPlaceholder("Ej: Guatemala");
        campoOrigen.setRequired(true);
        campoOrigen.setWidth("200px");

        campoDestino.setPlaceholder("Ej: Quetzaltenango");
        campoDestino.setRequired(true);
        campoDestino.setWidth("200px");

        campoCuiCliente.setPlaceholder("Ej: 1234567890101");
        campoCuiCliente.setRequired(true);
        campoCuiCliente.setWidth("200px");

        campoCuiRep.setPlaceholder("Ej: 9876543210101");
        campoCuiRep.setRequired(true);
        campoCuiRep.setWidth("200px");

        campoPlacaVeh.setPlaceholder("Ej: ABC-123");
        campoPlacaVeh.setRequired(true);
        campoPlacaVeh.setWidth("200px");

        campoCajas.setMin(1);
        campoCajas.setMax(500);
        campoCajas.setValue(1);
        campoCajas.setWidth("120px");

        botonCrear.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonCrear.addClickListener(evento -> ejecutarCrearPedido());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(
                campoOrigen, campoDestino,
                campoCuiCliente, campoCuiRep,
                campoPlacaVeh, campoCajas);
        formulario.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 3));

        HorizontalLayout botones = new HorizontalLayout(botonCrear, botonLimpiar);
        botones.setSpacing(true);

        VerticalLayout seccion = new VerticalLayout(tituloFormulario, formulario, botones);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private VerticalLayout construirSeccionGrilla() {
        H3 tituloGrilla = new H3("Lista de Pedidos");

        grilla.addColumn(Pedido::getNumero)
                .setHeader("# Pedido")
                .setWidth("100px")
                .setFlexGrow(0);

        grilla.addColumn(p -> p.getFechaInicio() != null
                        ? p.getFechaInicio().format(FORMATO_FECHA) : "—")
                .setHeader("Fecha")
                .setWidth("160px")
                .setFlexGrow(0);

        grilla.addColumn(Pedido::getDepartamentoOrigen)
                .setHeader("Origen")
                .setFlexGrow(1);

        grilla.addColumn(Pedido::getDepartamentoDestino)
                .setHeader("Destino")
                .setFlexGrow(1);

        grilla.addColumn(p -> p.getCliente() != null
                        ? p.getCliente().toString() : "—")
                .setHeader("Cliente")
                .setFlexGrow(2);

        grilla.addColumn(p -> p.getRepartidor() != null
                        ? p.getRepartidor().toString() : "—")
                .setHeader("Repartidor")
                .setFlexGrow(2);

        grilla.addColumn(p -> p.getVehiculo() != null
                        ? p.getVehiculo().getPlaca() : "—")
                .setHeader("Placa")
                .setWidth("100px")
                .setFlexGrow(0);

        grilla.addColumn(Pedido::getNumeroCajas)
                .setHeader("Cajas")
                .setWidth("80px")
                .setFlexGrow(0);

        grilla.addColumn(p -> p.getEstado() != null
                        ? p.getEstado().name() : "—")
                .setHeader("Estado")
                .setWidth("120px")
                .setFlexGrow(0);

        // boton para marcar el pedido como completado
        grilla.addComponentColumn(pedido -> {
            Button botonCompletar = new Button("Completar");
            botonCompletar.addThemeVariants(ButtonVariant.LUMO_SUCCESS,
                    ButtonVariant.LUMO_SMALL);
            botonCompletar.setEnabled(pedido.getEstado() == Pedido.Estado.PENDIENTE);
            botonCompletar.addClickListener(e -> ejecutarCompletarPedido(pedido));
            return botonCompletar;
        }).setHeader("Accion").setWidth("120px").setFlexGrow(0);

        // TODO: ajustar el tamaño de esta tabla despues
        grilla.setHeight("400px");

        VerticalLayout seccion = new VerticalLayout(tituloGrilla, grilla);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private void ejecutarCrearPedido() {
        if (!validarFormulario()) {
            return;
        }

        try {
            Pedido pedido = pedidoController.crearPedido(
                    campoOrigen.getValue().trim(),
                    campoDestino.getValue().trim(),
                    campoCuiCliente.getValue().trim(),
                    campoCuiRep.getValue().trim(),
                    campoPlacaVeh.getValue().trim(),
                    campoCajas.getValue());

            mostrarExito("Pedido #" + pedido.getNumero() + " creado exitosamente.");
            limpiarFormulario();
            actualizarGrilla();

        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            mostrarError("Error al crear el pedido: " + excepcion.getMessage());
        }
    }

    private void ejecutarCompletarPedido(Pedido pedido) {
        try {
            pedidoController.completarPedido(pedido.getNumero());
            mostrarExito("Pedido #" + pedido.getNumero() + " completado.");
            actualizarGrilla();
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            mostrarError("Error: " + excepcion.getMessage());
        }
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (campoOrigen.getValue() == null || campoOrigen.getValue().isBlank()) {
            campoOrigen.setInvalid(true);
            campoOrigen.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoOrigen.setInvalid(false);
        }

        if (campoDestino.getValue() == null || campoDestino.getValue().isBlank()) {
            campoDestino.setInvalid(true);
            campoDestino.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoDestino.setInvalid(false);
        }

        if (campoCuiCliente.getValue() == null || campoCuiCliente.getValue().isBlank()) {
            campoCuiCliente.setInvalid(true);
            campoCuiCliente.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoCuiCliente.setInvalid(false);
        }

        if (campoCuiRep.getValue() == null || campoCuiRep.getValue().isBlank()) {
            campoCuiRep.setInvalid(true);
            campoCuiRep.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoCuiRep.setInvalid(false);
        }

        if (campoPlacaVeh.getValue() == null || campoPlacaVeh.getValue().isBlank()) {
            campoPlacaVeh.setInvalid(true);
            campoPlacaVeh.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoPlacaVeh.setInvalid(false);
        }

        if (campoCajas.getValue() == null || campoCajas.getValue() < 1) {
            campoCajas.setInvalid(true);
            campoCajas.setErrorMessage("Minimo 1 caja");
            valido = false;
        } else {
            campoCajas.setInvalid(false);
        }

        return valido;
    }

    private void limpiarFormulario() {
        campoOrigen.clear();
        campoDestino.clear();
        campoCuiCliente.clear();
        campoCuiRep.clear();
        campoPlacaVeh.clear();
        campoCajas.setValue(1);
        campoOrigen.setInvalid(false);
        campoDestino.setInvalid(false);
        campoCuiCliente.setInvalid(false);
        campoCuiRep.setInvalid(false);
        campoPlacaVeh.setInvalid(false);
        campoCajas.setInvalid(false);
    }

    private void actualizarGrilla() {
        grilla.setItems(pedidoController.listarPedidos());
    }

    private void mostrarExito(String mensaje) {
        Notification notificacion = Notification.show(mensaje, 3000,
                Notification.Position.TOP_CENTER);
        notificacion.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void mostrarError(String mensaje) {
        Notification notificacion = Notification.show(mensaje, 5000,
                Notification.Position.TOP_CENTER);
        notificacion.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
