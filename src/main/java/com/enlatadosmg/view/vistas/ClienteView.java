package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.ClienteController;
import com.enlatadosmg.entity.Cliente;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "clientes", layout = MainLayout.class)
@PageTitle("Clientes | Enlatados MG")
public class ClienteView extends VerticalLayout {

    private final ClienteController clienteController;

    private final Grid<Cliente> grilla = new Grid<>(Cliente.class, false);

    private final TextField campoCui       = new TextField("CUI");
    private final TextField campoNombre    = new TextField("Nombre");
    private final TextField campoApellido  = new TextField("Apellido");
    private final TextField campoTelefono  = new TextField("Telefono");
    private final TextField campoDireccion = new TextField("Direccion");

    private final Button botonRegistrar = new Button("Registrar");
    private final Button botonLimpiar   = new Button("Limpiar");

    public ClienteView(ClienteController clienteController) {
        this.clienteController = clienteController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarGrilla();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Clientes");
        Span subtitulo = new Span(
                "Estructura interna: Arbol AVL (llave = CUI) — busqueda O(log n)");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Nuevo Cliente");

        campoCui.setPlaceholder("Ej: 1234567890101");
        campoCui.setRequired(true);
        campoCui.setWidth("200px");

        campoNombre.setPlaceholder("Ej: Ana");
        campoNombre.setRequired(true);
        campoNombre.setWidth("160px");

        campoApellido.setPlaceholder("Ej: Lopez");
        campoApellido.setRequired(true);
        campoApellido.setWidth("160px");

        campoTelefono.setPlaceholder("Ej: 55551234");
        campoTelefono.setWidth("140px");

        campoDireccion.setPlaceholder("Ej: Zona 1, Ciudad");
        campoDireccion.setWidth("260px");

        botonRegistrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonRegistrar.addClickListener(evento -> ejecutarRegistrar());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(
                campoCui, campoNombre, campoApellido,
                campoTelefono, campoDireccion);
        formulario.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2),
                new FormLayout.ResponsiveStep("800px", 3));

        HorizontalLayout botones = new HorizontalLayout(botonRegistrar, botonLimpiar);
        botones.setSpacing(true);

        VerticalLayout seccion = new VerticalLayout(tituloFormulario, formulario, botones);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private VerticalLayout construirSeccionGrilla() {
        H3 tituloGrilla = new H3("Clientes Registrados (ordenados por CUI)");

        grilla.addColumn(Cliente::getCui)
                .setHeader("CUI")
                .setWidth("160px")
                .setFlexGrow(0);

        grilla.addColumn(Cliente::getNombre)
                .setHeader("Nombre")
                .setFlexGrow(1);

        grilla.addColumn(Cliente::getApellido)
                .setHeader("Apellido")
                .setFlexGrow(1);

        grilla.addColumn(Cliente::getTelefono)
                .setHeader("Telefono")
                .setWidth("130px")
                .setFlexGrow(0);

        grilla.addColumn(Cliente::getDireccion)
                .setHeader("Direccion")
                .setFlexGrow(2);

        grilla.addComponentColumn(cliente -> {
            Button botonEliminar = new Button("Eliminar");
            botonEliminar.addThemeVariants(
                    ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            botonEliminar.addClickListener(e -> ejecutarEliminar(cliente));
            return botonEliminar;
        }).setHeader("Accion").setWidth("110px").setFlexGrow(0);

        // TODO: ver si conviene agregar paginacion cuando haya muchos clientes
        grilla.setHeight("360px");

        VerticalLayout seccion = new VerticalLayout(tituloGrilla, grilla);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private void ejecutarRegistrar() {
        if (!validarFormulario()) {
            return;
        }
        try {
            clienteController.registrarCliente(
                    campoCui.getValue().trim(),
                    campoNombre.getValue().trim(),
                    campoApellido.getValue().trim(),
                    campoTelefono.getValue().trim(),
                    campoDireccion.getValue().trim());

            mostrarExito("Cliente \"" + campoCui.getValue().trim()
                    + "\" registrado exitosamente.");
            limpiarFormulario();
            actualizarGrilla();

        } catch (IllegalArgumentException excepcion) {
            mostrarError("Error al registrar: " + excepcion.getMessage());
        }
    }

    private void ejecutarEliminar(Cliente cliente) {
        boolean eliminado = clienteController.eliminarCliente(cliente.getCui());
        if (eliminado) {
            mostrarExito("Cliente \"" + cliente.getCui() + "\" eliminado.");
            actualizarGrilla();
        } else {
            mostrarError("No se pudo eliminar el cliente: " + cliente.getCui());
        }
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (campoCui.getValue() == null || campoCui.getValue().isBlank()) {
            campoCui.setInvalid(true);
            campoCui.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoCui.setInvalid(false);
        }

        if (campoNombre.getValue() == null || campoNombre.getValue().isBlank()) {
            campoNombre.setInvalid(true);
            campoNombre.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoNombre.setInvalid(false);
        }

        if (campoApellido.getValue() == null || campoApellido.getValue().isBlank()) {
            campoApellido.setInvalid(true);
            campoApellido.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoApellido.setInvalid(false);
        }

        return valido;
    }

    private void limpiarFormulario() {
        campoCui.clear();
        campoNombre.clear();
        campoApellido.clear();
        campoTelefono.clear();
        campoDireccion.clear();
        campoCui.setInvalid(false);
        campoNombre.setInvalid(false);
        campoApellido.setInvalid(false);
    }

    private void actualizarGrilla() {
        grilla.setItems(clienteController.listarClientes());
    }

    private void mostrarExito(String mensaje) {
        Notification notificacion = Notification.show(
                mensaje, 3000, Notification.Position.TOP_CENTER);
        notificacion.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void mostrarError(String mensaje) {
        Notification notificacion = Notification.show(
                mensaje, 5000, Notification.Position.TOP_CENTER);
        notificacion.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
