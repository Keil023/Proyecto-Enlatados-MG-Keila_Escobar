package com.enlatadosmg.view.componentes;

import com.enlatadosmg.controller.SesionUsuario;
import com.enlatadosmg.entity.Usuario;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.enlatadosmg.view.vistas.*;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent evento) {
        if (!SesionUsuario.estaAutenticado()) {
            evento.rerouteTo(LoginView.class);
        }
    }

    // configuracion del layout principal
    public MainLayout() {
        construirEncabezado();
        construirNavegacionLateral();
        setPrimarySection(Section.DRAWER);
    }

    private void construirEncabezado() {
        DrawerToggle botonToggle = new DrawerToggle();
        botonToggle.setAriaLabel("Abrir / cerrar menu lateral");

        // el span vacio empuja el resto a la derecha
        Span espaciador = new Span();
        espaciador.getStyle().set("flex-grow", "1");

        Span etiquetaUsuario = construirEtiquetaUsuario();
        Button botonSalir    = construirBotonSalir();

        HorizontalLayout encabezado = new HorizontalLayout(
                botonToggle, espaciador, etiquetaUsuario, botonSalir);
        encabezado.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        encabezado.setWidthFull();
        encabezado.addClassNames(
                LumoUtility.Padding.Vertical.NONE,
                LumoUtility.Padding.Horizontal.MEDIUM);
        encabezado.getStyle().set("gap", "0.5rem");

        addToNavbar(true, encabezado);
    }

    private Span construirEtiquetaUsuario() {
        Usuario usuario = SesionUsuario.obtenerActual();
        String texto = (usuario != null)
                ? usuario.getNombre() + " " + usuario.getApellido()
                : "";

        Span etiqueta = new Span(texto);
        etiqueta.addClassNames(
                LumoUtility.FontSize.SMALL,
                LumoUtility.TextColor.SECONDARY);
        return etiqueta;
    }

    private Button construirBotonSalir() {
        Button boton = new Button("Salir", VaadinIcon.SIGN_OUT.create());
        boton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        boton.setAriaLabel("Cerrar sesion");
        boton.addClickListener(evento -> ejecutarCerrarSesion());
        return boton;
    }

    private void ejecutarCerrarSesion() {
        SesionUsuario.cerrar();
        UI.getCurrent().navigate(LoginView.class);
    }

    private void construirNavegacionLateral() {
        H1 nombreApp = new H1("Enlatados MG");
        nombreApp.addClassNames(
                LumoUtility.FontSize.LARGE,
                LumoUtility.Margin.NONE,
                LumoUtility.Padding.MEDIUM);

        SideNav navegacion  = construirMenuNavegacion();
        Scroller contenedor = new Scroller(navegacion);
        contenedor.setClassName(LumoUtility.Padding.SMALL);

        addToDrawer(nombreApp, contenedor);
    }

    private SideNav construirMenuNavegacion() {
        SideNav menu = new SideNav();

        SideNavItem itemPedidos = new SideNavItem(
                "Pedidos", PedidoView.class,
                VaadinIcon.PACKAGE.create());

        SideNavItem itemClientes = new SideNavItem(
                "Clientes", ClienteView.class,
                VaadinIcon.USERS.create());

        SideNavItem itemUsuarios = new SideNavItem(
                "Usuarios", UsuarioView.class,
                VaadinIcon.USER.create());

        SideNavItem itemRepartidores = new SideNavItem(
                "Repartidores", RepartidorView.class,
                VaadinIcon.CAR.create());

        SideNavItem itemVehiculos = new SideNavItem(
                "Vehiculos", VehiculoView.class,
                VaadinIcon.TRUCK.create());

        SideNavItem itemAlmacen = new SideNavItem(
                "Almacen", AlmacenView.class,
                VaadinIcon.STORAGE.create());

        SideNavItem itemCarga = new SideNavItem(
                "Carga de Datos", CargaDatosView.class,
                VaadinIcon.UPLOAD.create());

        SideNavItem itemReportes = new SideNavItem(
                "Reportes", ReporteView.class,
                VaadinIcon.BAR_CHART.create());

        menu.addItem(itemPedidos, itemClientes, itemUsuarios,
                itemRepartidores, itemVehiculos, itemAlmacen, itemCarga,
                itemReportes);
        return menu;
    }
}
