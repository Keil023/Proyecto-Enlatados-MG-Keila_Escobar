package com.enlatadosmg.view.vistas;

import com.enlatadosmg.controller.SesionUsuario;
import com.enlatadosmg.controller.UsuarioController;
import com.enlatadosmg.entity.Usuario;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Iniciar Sesion | Enlatados MG")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final UsuarioController usuarioController;

    private final TextField     campoId          = new TextField("ID de Usuario");
    private final PasswordField campoContrasenia = new PasswordField("Contrasenia");
    private final Button        botonIngresar    = new Button("Ingresar");

    public LoginView(UsuarioController usuarioController) {
        this.usuarioController = usuarioController;

        configurarContenedor();
        add(construirTarjetaLogin());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent evento) {
        if (SesionUsuario.estaAutenticado()) {
            evento.forwardTo(PedidoView.class);
        }
    }

    private void configurarContenedor() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");
    }

    private VerticalLayout construirTarjetaLogin() {
        VerticalLayout tarjeta = new VerticalLayout();
        tarjeta.setWidth("360px");
        tarjeta.setAlignItems(Alignment.STRETCH);
        tarjeta.getStyle()
                .set("border",            "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius",     "var(--lumo-border-radius-l)")
                .set("padding",           "2rem")
                .set("box-shadow",        "var(--lumo-box-shadow-s)")
                .set("background-color",  "var(--lumo-base-color)");

        tarjeta.add(
                construirEncabezadoTarjeta(),
                construirSeparador(),
                construirCampoId(),
                construirCampoContrasenia(),
                construirBotonIngresar());
        return tarjeta;
    }

    private VerticalLayout construirEncabezadoTarjeta() {
        H1 titulo = new H1("Enlatados MG");
        titulo.getStyle()
                .set("text-align",   "center")
                .set("font-size",    "1.6rem")
                .set("margin",       "0");

        Span subtitulo = new Span("Sistema Logistico — Inicio de Sesion");
        subtitulo.getStyle()
                .set("display",    "block")
                .set("text-align", "center")
                .set("color",      "var(--lumo-secondary-text-color)")
                .set("font-size",  "0.875rem")
                .set("margin-top", "0.4rem");

        VerticalLayout encabezado = new VerticalLayout(titulo, subtitulo);
        encabezado.setSpacing(false);
        encabezado.setPadding(false);
        encabezado.setAlignItems(Alignment.CENTER);
        return encabezado;
    }

    private Hr construirSeparador() {
        Hr separador = new Hr();
        separador.getStyle().set("margin", "0.5rem 0");
        return separador;
    }

    private TextField construirCampoId() {
        campoId.setWidthFull();
        campoId.setPlaceholder("Ej: admin");
        campoId.setRequired(true);
        campoId.setClearButtonVisible(true);
        return campoId;
    }

    private PasswordField construirCampoContrasenia() {
        campoContrasenia.setWidthFull();
        campoContrasenia.setRequired(true);
        // enter en contrasenia tambien hace login
        campoContrasenia.addKeyDownListener(Key.ENTER, evento -> ejecutarLogin());
        return campoContrasenia;
    }

    private Button construirBotonIngresar() {
        botonIngresar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        botonIngresar.setWidthFull();
        botonIngresar.addClickListener(evento -> ejecutarLogin());
        return botonIngresar;
    }

    private void ejecutarLogin() {
        String id          = campoId.getValue().trim();
        String contrasenia = campoContrasenia.getValue();

        if (id.isBlank() || contrasenia.isBlank()) {
            mostrarError("Complete todos los campos antes de continuar.");
            return;
        }

        Usuario usuario = usuarioController.autenticarUsuario(id, contrasenia);

        if (usuario != null) {
            SesionUsuario.iniciar(usuario);
            UI.getCurrent().navigate(PedidoView.class);
        } else {
            mostrarError("Credenciales incorrectas. Verifique su ID y contrasenia.");
            campoContrasenia.clear();
            campoContrasenia.focus();
        }
    }

    private void mostrarError(String mensaje) {
        Notification notificacion = Notification.show(
                mensaje, 4000, Notification.Position.TOP_CENTER);
        notificacion.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
