package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.AlmacenController;
import com.enlatadosmg.entity.Caja;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "almacen", layout = MainLayout.class)
@PageTitle("Almacen | Enlatados MG")
public class AlmacenView extends VerticalLayout {

    private final AlmacenController almacenController;

    private final Grid<Caja> grilla = new Grid<>(Caja.class, false);

    private final IntegerField campoCantidad = new IntegerField("Cajas a agregar");
    private final Button       botonAgregar  = new Button("Agregar al Almacen");
    private final Button       botonLimpiar  = new Button("Limpiar");

    private final Span etiquetaStock = new Span();

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AlmacenView(AlmacenController almacenController) {
        this.almacenController = almacenController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirIndicadorStock());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarVista();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Almacen");
        Span subtitulo = new Span(
                "Estructura interna: Pila LIFO — ultima caja ingresada, primera en despacharse");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private HorizontalLayout construirIndicadorStock() {
        Span etiqueta = new Span("Stock disponible: ");
        etiquetaStock.getStyle()
                .set("font-weight", "bold")
                .set("font-size", "1.2em")
                .set("color", "var(--lumo-primary-color)");

        HorizontalLayout indicador = new HorizontalLayout(etiqueta, etiquetaStock);
        indicador.setDefaultVerticalComponentAlignment(
                com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        indicador.setPadding(false);
        return indicador;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Ingresar Cajas al Almacen");

        campoCantidad.setMin(1);
        campoCantidad.setMax(1000);
        campoCantidad.setValue(10);
        campoCantidad.setWidth("180px");
        campoCantidad.setHelperText("Maximo 1000 por operacion");

        botonAgregar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonAgregar.addClickListener(evento -> ejecutarAgregarCajas());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(campoCantidad);
        formulario.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1));

        HorizontalLayout botones = new HorizontalLayout(botonAgregar, botonLimpiar);
        botones.setSpacing(true);

        VerticalLayout seccion = new VerticalLayout(tituloFormulario, formulario, botones);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private VerticalLayout construirSeccionGrilla() {
        H3 tituloGrilla = new H3(
                "Cajas en Almacen (Pila LIFO — tope primero)");

        grilla.addColumn(Caja::getCorrelativo)
                .setHeader("Correlativo")
                .setWidth("140px")
                .setFlexGrow(0);

        grilla.addColumn(caja -> caja.getFechaIngreso() != null
                        ? caja.getFechaIngreso().format(FORMATO_FECHA) : "—")
                .setHeader("Fecha de Ingreso")
                .setFlexGrow(1);

        // TODO: ajustar el tamaño de esta tabla despues
        grilla.setHeight("400px");

        VerticalLayout seccion = new VerticalLayout(tituloGrilla, grilla);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private void ejecutarAgregarCajas() {
        if (!validarFormulario()) {
            return;
        }
        try {
            int cantidad = campoCantidad.getValue();
            almacenController.agregarCajas(cantidad);

            mostrarExito(cantidad + " cajas apiladas exitosamente en el almacen.");
            limpiarFormulario();
            actualizarVista();

        } catch (IllegalArgumentException excepcion) {
            mostrarError("Error: " + excepcion.getMessage());
        }
    }

    private boolean validarFormulario() {
        if (campoCantidad.getValue() == null || campoCantidad.getValue() < 1) {
            campoCantidad.setInvalid(true);
            campoCantidad.setErrorMessage("Ingrese al menos 1 caja");
            return false;
        }
        campoCantidad.setInvalid(false);
        return true;
    }

    private void limpiarFormulario() {
        campoCantidad.setValue(10);
        campoCantidad.setInvalid(false);
    }

    private void actualizarVista() {
        int stock = almacenController.contarCajas();
        etiquetaStock.setText(String.valueOf(stock) + " cajas");
        grilla.setItems(almacenController.listarCajas());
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
