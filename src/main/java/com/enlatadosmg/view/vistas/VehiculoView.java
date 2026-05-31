package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.VehiculoController;
import com.enlatadosmg.entity.Vehiculo;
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
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "vehiculos", layout = MainLayout.class)
@PageTitle("Vehiculos | Enlatados MG")
public class VehiculoView extends VerticalLayout {

    private final VehiculoController vehiculoController;

    private final Grid<Vehiculo> grilla = new Grid<>(Vehiculo.class, false);

    private final TextField    campoPlaca      = new TextField("Placa");
    private final TextField    campoMarca      = new TextField("Marca");
    private final TextField    campoModelo     = new TextField("Modelo");
    private final TextField    campoColor      = new TextField("Color");
    private final IntegerField campoAnio       = new IntegerField("Anio");
    private final Select<String> selectorTransmision = new Select<>();

    private final Button botonRegistrar = new Button("Registrar");
    private final Button botonLimpiar   = new Button("Limpiar");

    public VehiculoView(VehiculoController vehiculoController) {
        this.vehiculoController = vehiculoController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarGrilla();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Vehiculos");
        Span subtitulo = new Span(
                "Estructura interna: Cola FIFO — primer registrado, primer asignado");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Nuevo Vehiculo");

        campoPlaca.setPlaceholder("Ej: ABC-001");
        campoPlaca.setRequired(true);
        campoPlaca.setWidth("120px");

        campoMarca.setPlaceholder("Ej: Toyota");
        campoMarca.setRequired(true);
        campoMarca.setWidth("140px");

        campoModelo.setPlaceholder("Ej: Hilux");
        campoModelo.setRequired(true);
        campoModelo.setWidth("140px");

        campoColor.setPlaceholder("Ej: Blanco");
        campoColor.setWidth("120px");

        campoAnio.setMin(1990);
        campoAnio.setMax(2030);
        campoAnio.setValue(2020);
        campoAnio.setWidth("100px");

        // TODO: revisar si conviene agregar mas tipos de transmision despues
        selectorTransmision.setLabel("Transmision");
        selectorTransmision.setItems("Manual", "Automatica");
        selectorTransmision.setValue("Manual");
        selectorTransmision.setWidth("150px");

        botonRegistrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonRegistrar.addClickListener(evento -> ejecutarRegistrar());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(
                campoPlaca, campoMarca, campoModelo,
                campoColor, campoAnio, selectorTransmision);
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
        H3 tituloGrilla = new H3("Vehiculos Disponibles (Cola FIFO)");

        grilla.addColumn(Vehiculo::getPlaca)
                .setHeader("Placa")
                .setWidth("110px")
                .setFlexGrow(0);

        grilla.addColumn(Vehiculo::getMarca)
                .setHeader("Marca")
                .setFlexGrow(1);

        grilla.addColumn(Vehiculo::getModelo)
                .setHeader("Modelo")
                .setFlexGrow(1);

        grilla.addColumn(Vehiculo::getColor)
                .setHeader("Color")
                .setWidth("110px")
                .setFlexGrow(0);

        grilla.addColumn(Vehiculo::getAnio)
                .setHeader("Anio")
                .setWidth("80px")
                .setFlexGrow(0);

        grilla.addColumn(Vehiculo::getTipoTransmision)
                .setHeader("Transmision")
                .setWidth("120px")
                .setFlexGrow(0);

        grilla.addComponentColumn(vehiculo -> {
            Button botonEliminar = new Button("Eliminar");
            botonEliminar.addThemeVariants(
                    ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            botonEliminar.addClickListener(e -> ejecutarEliminar(vehiculo));
            return botonEliminar;
        }).setHeader("Accion").setWidth("110px").setFlexGrow(0);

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
            vehiculoController.registrarVehiculo(
                    campoPlaca.getValue().trim(),
                    campoMarca.getValue().trim(),
                    campoModelo.getValue().trim(),
                    campoColor.getValue().trim(),
                    campoAnio.getValue(),
                    selectorTransmision.getValue());

            mostrarExito("Vehiculo \"" + campoPlaca.getValue().trim()
                    + "\" encolado exitosamente.");
            limpiarFormulario();
            actualizarGrilla();

        } catch (IllegalArgumentException excepcion) {
            mostrarError("Error al registrar: " + excepcion.getMessage());
        }
    }

    private void ejecutarEliminar(Vehiculo vehiculo) {
        boolean eliminado = vehiculoController.eliminarVehiculo(vehiculo.getPlaca());
        if (eliminado) {
            mostrarExito("Vehiculo \"" + vehiculo.getPlaca() + "\" eliminado de la cola.");
            actualizarGrilla();
        } else {
            mostrarError("No se pudo eliminar el vehiculo: " + vehiculo.getPlaca());
        }
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (campoPlaca.getValue() == null || campoPlaca.getValue().isBlank()) {
            campoPlaca.setInvalid(true);
            campoPlaca.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoPlaca.setInvalid(false);
        }

        if (campoMarca.getValue() == null || campoMarca.getValue().isBlank()) {
            campoMarca.setInvalid(true);
            campoMarca.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoMarca.setInvalid(false);
        }

        if (campoModelo.getValue() == null || campoModelo.getValue().isBlank()) {
            campoModelo.setInvalid(true);
            campoModelo.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoModelo.setInvalid(false);
        }

        if (campoAnio.getValue() == null) {
            campoAnio.setInvalid(true);
            campoAnio.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoAnio.setInvalid(false);
        }

        return valido;
    }

    private void limpiarFormulario() {
        campoPlaca.clear();
        campoMarca.clear();
        campoModelo.clear();
        campoColor.clear();
        campoAnio.setValue(2020);
        selectorTransmision.setValue("Manual");
        campoPlaca.setInvalid(false);
        campoMarca.setInvalid(false);
        campoModelo.setInvalid(false);
        campoAnio.setInvalid(false);
    }

    private void actualizarGrilla() {
        grilla.setItems(vehiculoController.listarVehiculos());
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
