package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.RepartidorController;
import com.enlatadosmg.entity.Repartidor;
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

@Route(value = "repartidores", layout = MainLayout.class)
@PageTitle("Repartidores | Enlatados MG")
public class RepartidorView extends VerticalLayout {

    private final RepartidorController repartidorController;

    private final Grid<Repartidor> grilla = new Grid<>(Repartidor.class, false);

    private final TextField campoCui      = new TextField("CUI");
    private final TextField campoNombre   = new TextField("Nombre");
    private final TextField campoApellido = new TextField("Apellido");
    private final TextField campoLicencia = new TextField("No. Licencia");
    private final TextField campoTelefono = new TextField("Telefono");

    private final Button botonRegistrar = new Button("Registrar");
    private final Button botonLimpiar   = new Button("Limpiar");

    public RepartidorView(RepartidorController repartidorController) {
        this.repartidorController = repartidorController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarGrilla();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Repartidores");
        Span subtitulo = new Span(
                "Estructura interna: Cola FIFO — primer registrado, primer asignado");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Nuevo Repartidor");

        campoCui.setPlaceholder("Ej: 2000000000101");
        campoCui.setRequired(true);
        campoCui.setWidth("200px");

        campoNombre.setPlaceholder("Ej: Carlos");
        campoNombre.setRequired(true);
        campoNombre.setWidth("160px");

        campoApellido.setPlaceholder("Ej: Ruiz");
        campoApellido.setRequired(true);
        campoApellido.setWidth("160px");

        campoLicencia.setLabel("Tipo Licencia");
        campoLicencia.setPlaceholder("Ej: A, B o C");
        campoLicencia.setMaxLength(1);
        campoLicencia.setPattern("^[a-cA-C]$");
        campoLicencia.setErrorMessage("Solo se acepta A, B o C");
        campoLicencia.setRequired(true);
        campoLicencia.setWidth("120px");

        campoTelefono.setPlaceholder("Ej: 55552222");
        campoTelefono.setWidth("130px");

        botonRegistrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonRegistrar.addClickListener(evento -> ejecutarRegistrar());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(
                campoCui, campoNombre, campoApellido,
                campoLicencia, campoTelefono);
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
        H3 tituloGrilla = new H3("Repartidores Disponibles (Cola FIFO — frente a la derecha)");

        grilla.addColumn(Repartidor::getCui)
                .setHeader("CUI")
                .setWidth("160px")
                .setFlexGrow(0);

        grilla.addColumn(Repartidor::getNombre)
                .setHeader("Nombre")
                .setFlexGrow(1);

        grilla.addColumn(Repartidor::getApellido)
                .setHeader("Apellido")
                .setFlexGrow(1);

        grilla.addColumn(Repartidor::getLicencia)
                .setHeader("Licencia")
                .setWidth("120px")
                .setFlexGrow(0);

        grilla.addColumn(Repartidor::getTelefono)
                .setHeader("Telefono")
                .setWidth("130px")
                .setFlexGrow(0);

        grilla.addComponentColumn(repartidor -> {
            Button botonEliminar = new Button("Eliminar");
            botonEliminar.addThemeVariants(
                    ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            botonEliminar.addClickListener(e -> ejecutarEliminar(repartidor));
            return botonEliminar;
        }).setHeader("Accion").setWidth("110px").setFlexGrow(0);

        grilla.setHeight("360px");

        VerticalLayout seccion = new VerticalLayout(tituloGrilla, grilla);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private void ejecutarRegistrar() {
        if (campoLicencia.isInvalid() || campoLicencia.isEmpty()) {
            Notification.show("Ingrese una licencia válida (A, B o C)");
            return;
        }
        if (!validarFormulario()) {
            return;
        }
        try {
            repartidorController.registrarRepartidor(
                    campoCui.getValue().trim(),
                    campoNombre.getValue().trim(),
                    campoApellido.getValue().trim(),
                    campoLicencia.getValue().trim(),
                    campoTelefono.getValue().trim());

            mostrarExito("Repartidor \"" + campoCui.getValue().trim()
                    + "\" encolado exitosamente.");
            limpiarFormulario();
            actualizarGrilla();

        } catch (IllegalArgumentException excepcion) {
            mostrarError("Error al registrar: " + excepcion.getMessage());
        }
    }

    private void ejecutarEliminar(Repartidor repartidor) {
        boolean eliminado = repartidorController.eliminarRepartidor(repartidor.getCui());
        if (eliminado) {
            mostrarExito("Repartidor \"" + repartidor.getCui() + "\" eliminado de la cola.");
            actualizarGrilla();
        } else {
            mostrarError("No se pudo eliminar al repartidor: " + repartidor.getCui());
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

        if (campoLicencia.getValue() == null || campoLicencia.getValue().isBlank()) {
            campoLicencia.setInvalid(true);
            campoLicencia.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoLicencia.setInvalid(false);
        }

        return valido;
    }

    private void limpiarFormulario() {
        campoCui.clear();
        campoNombre.clear();
        campoApellido.clear();
        campoLicencia.clear();
        campoTelefono.clear();
        campoCui.setInvalid(false);
        campoNombre.setInvalid(false);
        campoApellido.setInvalid(false);
        campoLicencia.setInvalid(false);
    }

    private void actualizarGrilla() {
        grilla.setItems(repartidorController.listarRepartidores());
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
