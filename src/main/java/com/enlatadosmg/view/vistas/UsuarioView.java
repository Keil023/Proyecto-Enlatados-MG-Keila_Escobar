package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.UsuarioController;
import com.enlatadosmg.entity.Usuario;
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
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.enlatadosmg.view.componentes.MainLayout;

@Route(value = "usuarios", layout = MainLayout.class)
@PageTitle("Usuarios | Enlatados MG")
public class UsuarioView extends VerticalLayout {

    private final UsuarioController usuarioController;

    private final Grid<Usuario> grilla = new Grid<>(Usuario.class, false);

    private final TextField    campoId         = new TextField("ID / Usuario");
    private final TextField    campoNombre     = new TextField("Nombre");
    private final TextField    campoApellido   = new TextField("Apellido");
    private final PasswordField campoContrasenia = new PasswordField("Contrasenia");

    private final Button botonRegistrar = new Button("Registrar");
    private final Button botonLimpiar   = new Button("Limpiar");

    public UsuarioView(UsuarioController usuarioController) {
        this.usuarioController = usuarioController;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(construirEncabezado());
        add(construirFormulario());
        add(construirSeccionGrilla());

        actualizarGrilla();
    }

    private VerticalLayout construirEncabezado() {
        H2 titulo = new H2("Gestion de Usuarios");
        Span subtitulo = new Span(
                "Estructura interna: Lista Enlazada Simple — acceso secuencial O(n)");
        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        return encabezado;
    }

    private VerticalLayout construirFormulario() {
        H3 tituloFormulario = new H3("Nuevo Usuario");

        campoId.setPlaceholder("Ej: USR001");
        campoId.setRequired(true);
        campoId.setWidth("200px");

        campoNombre.setPlaceholder("Ej: Maria");
        campoNombre.setRequired(true);
        campoNombre.setWidth("200px");

        campoApellido.setPlaceholder("Ej: Garcia");
        campoApellido.setRequired(true);
        campoApellido.setWidth("200px");

        campoContrasenia.setRequired(true);
        campoContrasenia.setWidth("200px");

        botonRegistrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonRegistrar.addClickListener(evento -> ejecutarRegistrar());

        botonLimpiar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        botonLimpiar.addClickListener(evento -> limpiarFormulario());

        FormLayout formulario = new FormLayout(
                campoId, campoNombre, campoApellido, campoContrasenia);
        formulario.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2),
                new FormLayout.ResponsiveStep("800px", 4));

        HorizontalLayout botones = new HorizontalLayout(botonRegistrar, botonLimpiar);
        botones.setSpacing(true);

        VerticalLayout seccion = new VerticalLayout(tituloFormulario, formulario, botones);
        seccion.setPadding(false);
        seccion.setSpacing(true);
        return seccion;
    }

    private VerticalLayout construirSeccionGrilla() {
        H3 tituloGrilla = new H3("Usuarios Registrados");

        grilla.addColumn(Usuario::getId)
                .setHeader("ID")
                .setWidth("140px")
                .setFlexGrow(0);

        grilla.addColumn(Usuario::getNombre)
                .setHeader("Nombre")
                .setFlexGrow(1);

        grilla.addColumn(Usuario::getApellido)
                .setHeader("Apellido")
                .setFlexGrow(1);

        // la contrasenia no se muestra en la tabla
        grilla.addComponentColumn(usuario -> {
            Button botonEliminar = new Button("Eliminar");
            botonEliminar.addThemeVariants(
                    ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            botonEliminar.addClickListener(e -> ejecutarEliminar(usuario));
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
            usuarioController.registrarUsuario(
                    campoId.getValue().trim(),
                    campoNombre.getValue().trim(),
                    campoApellido.getValue().trim(),
                    campoContrasenia.getValue());

            mostrarExito("Usuario \"" + campoId.getValue().trim()
                    + "\" registrado exitosamente.");
            limpiarFormulario();
            actualizarGrilla();

        } catch (IllegalArgumentException excepcion) {
            mostrarError("Error al registrar: " + excepcion.getMessage());
        }
    }

    private void ejecutarEliminar(Usuario usuario) {
        boolean eliminado = usuarioController.eliminarUsuario(usuario.getId());
        if (eliminado) {
            mostrarExito("Usuario \"" + usuario.getId() + "\" eliminado.");
            actualizarGrilla();
        } else {
            mostrarError("No se pudo eliminar el usuario: " + usuario.getId());
        }
    }

    private boolean validarFormulario() {
        boolean valido = true;

        if (campoId.getValue() == null || campoId.getValue().isBlank()) {
            campoId.setInvalid(true);
            campoId.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoId.setInvalid(false);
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

        if (campoContrasenia.getValue() == null || campoContrasenia.getValue().isBlank()) {
            campoContrasenia.setInvalid(true);
            campoContrasenia.setErrorMessage("Campo obligatorio");
            valido = false;
        } else {
            campoContrasenia.setInvalid(false);
        }

        return valido;
    }

    private void limpiarFormulario() {
        campoId.clear();
        campoNombre.clear();
        campoApellido.clear();
        campoContrasenia.clear();
        campoId.setInvalid(false);
        campoNombre.setInvalid(false);
        campoApellido.setInvalid(false);
        campoContrasenia.setInvalid(false);
    }

    private void actualizarGrilla() {
        grilla.setItems(usuarioController.listarUsuarios());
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
